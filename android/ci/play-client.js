'use strict';

/**
 * Google Play command line client for the release pipeline.
 *
 * The release pipeline (release-distribution.yml) uploads the signed
 * release bundle to the association's Google Play application. The
 * runners carry no service account key file; they exchange the GitHub
 * Actions OIDC token for a short-lived Google access token through
 * Workload Identity Federation and upload through the Play Developer
 * API v3 (decision D-35). The federation target is selected by the
 * environment variables `PLAY_GCP_PROJECT`, `PLAY_WIF_POOL` and
 * `PLAY_WIF_PROVIDER` (set by the pipeline); `PLAY_OIDC_TOKEN` carries
 * the token the pipeline fetched from the `/_auth/oidc_token` endpoint.
 *
 * Subcommand:
 * - `upload-release` uploads the .aab with a resumable upload, attaches
 *   it to the given track as a release with German release notes and
 *   commits the edit.
 *
 * The script is written without third-party dependencies on purpose
 * (AGENTS.md section 10), mirroring `ios/ci/asc-client.js`.
 */

const fs = require('node:fs');

const androidPublisherBaseUrl = 'https://androidpublisher.googleapis.com/androidpublisher/v3';
const securityTokenServiceUrl = 'https://sts.googleapis.com/v1/token';
const androidPublisherScope = 'https://www.googleapis.com/auth/androidpublisher';
const defaultPackageName = 'org.digitale_barrierefreiheit.mobile.app';
const releaseNoteLanguageCode = 'de-DE';
const defaultTrack = 'internal';
const defaultReleaseStatus = 'inProgress';

/**
 * Parses command line arguments of the form `--name value`.
 *
 * @param {string[]} argumentList The argument list behind the subcommand.
 * @returns {Record<string, string>} A map of argument names to values.
 */
function parseArguments(argumentList) {
  const parsedArguments = {};
  let index = 0;
  while (index < argumentList.length) {
    const argument = argumentList[index];
    if (typeof argument !== 'string' || !argument.startsWith('--')) {
      throw new Error(`unexpected argument: ${argument}`);
    }
    const value = argumentList[index + 1];
    if (value === undefined || value.startsWith('--')) {
      throw new Error(`missing value for ${argument}`);
    }
    parsedArguments[argument.slice(2)] = value;
    index += 2;
  }
  return parsedArguments;
}

/**
 * Builds the Workload Identity Federation audience for the token
 * exchange from the pipeline environment.
 *
 * @returns {string} The provider resource name, for example
 * `//iam.googleapis.com/projects/123/.../providers/github-actions-dbf-app`.
 */
function workloadIdentityAudience() {
  const project = process.env.PLAY_GCP_PROJECT;
  const pool = process.env.PLAY_WIF_POOL;
  const provider = process.env.PLAY_WIF_PROVIDER;
  if (typeof project !== 'string' || typeof pool !== 'string' || typeof provider !== 'string') {
    throw new Error('PLAY_GCP_PROJECT, PLAY_WIF_POOL and PLAY_WIF_PROVIDER must be set');
  }
  return `//iam.googleapis.com/projects/${project}/locations/global/workloadIdentityPools/${pool}/providers/${provider}`;
}

/**
 * Parses a JSON response body, returning the raw text when the body is
 * not JSON so API error messages stay readable.
 *
 * @param {string} text The response body.
 * @returns {*} The parsed value, or the raw text.
 */
function parseJsonOrRaw(text) {
  try {
    return JSON.parse(text);
  } catch (error) {
    return text;
  }
}

/**
 * Fails the run with the HTTP status and body when a request was not
 * successful.
 *
 * @param {Response} response The finished fetch response.
 * @param {string} operation A human-readable operation name for the error.
 * @returns {Promise<void>}
 */
async function failOnHttpError(response, operation) {
  if (response.ok) {
    return;
  }
  const body = await response.text();
  throw new Error(`${operation} failed with HTTP ${response.status}: ${body}`);
}

/**
 * Exchanges the GitHub Actions OIDC token for a short-lived Google
 * access token with the Android Publisher scope.
 *
 * @param {string} oidcToken The OIDC token fetched by the pipeline.
 * @returns {Promise<string>} The Google access token.
 */
async function exchangeOidcTokenForAccessToken(oidcToken) {
  const tokenForm = new URLSearchParams({
    audience: workloadIdentityAudience(),
    grant_type: 'urn:ietf:params:oauth:grant-type:token-exchange',
    requested_token_type: 'urn:ietf:params:oauth:token-type:access_token',
    scope: androidPublisherScope,
    subject_token: oidcToken,
    subject_token_type: 'urn:ietf:params:oauth:token-type:jwt',
  });
  const response = await fetch(securityTokenServiceUrl, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: tokenForm.toString(),
  });
  await failOnHttpError(response, 'Workload Identity Federation token exchange');
  const body = parseJsonOrRaw(await response.text());
  if (typeof body !== 'object' || body === null || typeof body.access_token !== 'string') {
    throw new Error('the token exchange response does not contain an access token');
  }
  return body.access_token;
}

/**
 * Performs a JSON request against the Play Developer API v3.
 *
 * @param {string} accessToken The access token from the token exchange.
 * @param {string} method The HTTP method.
 * @param {string} apiPath The API path, for example `/applications/<id>/edits`.
 * @param {object | undefined} jsonBody The request body, or undefined.
 * @returns {Promise<*>} The parsed response body, or undefined when empty.
 */
async function playRequest(accessToken, method, apiPath, jsonBody) {
  const response = await fetch(`${androidPublisherBaseUrl}${apiPath}`, {
    method,
    headers: {
      Authorization: `Bearer ${accessToken}`,
      'Content-Type': 'application/json',
    },
    body: jsonBody === undefined ? undefined : JSON.stringify(jsonBody),
  });
  await failOnHttpError(response, `Play API ${method} ${apiPath}`);
  const text = await response.text();
  return text === '' ? undefined : parseJsonOrRaw(text);
}

/**
 * Starts a resumable bundle upload and returns its upload URL.
 *
 * @param {string} accessToken The access token from the token exchange.
 * @param {string} packageName The Play package name of the application.
 * @param {string} editId The active edit identifier.
 * @param {number} bundleByteSize The bundle size in bytes.
 * @returns {Promise<string>} The resumable upload URL.
 */
async function startResumableBundleUpload(accessToken, packageName, editId, bundleByteSize) {
  const response = await fetch(
    `${androidPublisherBaseUrl}/applications/${packageName}/edits/${editId}/bundles?uploadType=resumable`,
    {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${accessToken}`,
        'X-Goog-Upload-Protocol': 'resumable',
        'X-Goog-Upload-Header-Content-Length': String(bundleByteSize),
      },
    },
  );
  await failOnHttpError(response, 'resumable upload start');
  const uploadUrl = response.headers.get('x-goog-upload-url') ?? response.headers.get('location');
  if (typeof uploadUrl !== 'string') {
    throw new Error('the upload start response does not contain an upload URL');
  }
  return uploadUrl;
}

/**
 * Uploads the bundle in a single chunk and finalizes the upload.
 *
 * @param {string} uploadUrl The upload URL from the upload start.
 * @param {Buffer} bundleBytes The bundle file bytes.
 * @returns {Promise<*>} The bundle response of the Play API.
 */
async function uploadBundleChunk(uploadUrl, bundleBytes) {
  const byteCount = bundleBytes.length;
  const response = await fetch(uploadUrl, {
    method: 'PUT',
    headers: {
      'Content-Length': String(byteCount),
      'Content-Range': `bytes 0-${byteCount - 1}/${byteCount}`,
      'Content-Type': 'application/octet-stream',
      'X-Goog-Upload-Command': 'upload, finalize',
      'X-Goog-Upload-Offset': '0',
      'X-Goog-Upload-Protocol': 'resumable',
    },
    body: bundleBytes,
  });
  await failOnHttpError(response, 'bundle upload');
  const text = await response.text();
  return text === '' ? undefined : parseJsonOrRaw(text);
}

/**
 * Uploads the release bundle and attaches it to the given track as a
 * release.
 *
 * @param {Record<string, string>} parsedOptions The parsed command line options.
 * @returns {Promise<void>}
 */
async function uploadRelease(parsedOptions) {
  const bundlePath = parsedOptions.aab;
  if (typeof bundlePath !== 'string' || bundlePath.length === 0) {
    throw new Error('--aab is required');
  }
  if (!fs.existsSync(bundlePath)) {
    throw new Error(`the release bundle was not found at ${bundlePath}`);
  }
  const packageName = parsedOptions.package ?? defaultPackageName;
  const versionCode = Number.parseInt(parsedOptions.version_code ?? '', 10);
  if (!Number.isSafeInteger(versionCode) || versionCode <= 0) {
    throw new Error('--version-code must be a positive integer');
  }
  const track = parsedOptions.track ?? defaultTrack;
  const releaseStatus = parsedOptions.status ?? defaultReleaseStatus;
  const releaseNotes = parsedOptions['release-notes'];
  const oidcToken = process.env.PLAY_OIDC_TOKEN;
  if (typeof oidcToken !== 'string' || oidcToken.length === 0) {
    throw new Error('PLAY_OIDC_TOKEN must be set');
  }

  const accessToken = await exchangeOidcTokenForAccessToken(oidcToken);
  const bundleBytes = fs.readFileSync(bundlePath);

  const edit = await playRequest(accessToken, 'POST', `/applications/${packageName}/edits`, {});
  const editId = typeof edit === 'object' && edit !== null ? edit.editId : undefined;
  if (typeof editId !== 'string') {
    throw new Error('the edit response does not contain an edit id');
  }

  const uploadUrl = await startResumableBundleUpload(accessToken, packageName, editId, bundleBytes.length);
  await uploadBundleChunk(uploadUrl, bundleBytes);

  const release = {
    versionCodes: [versionCode],
    status: releaseStatus,
  };
  if (typeof releaseNotes === 'string' && releaseNotes.length > 0) {
    release.releaseNotes = [{ languageCode: releaseNoteLanguageCode, text: releaseNotes }];
  }
  await playRequest(accessToken, 'POST', `/applications/${packageName}/edits/${editId}/tracks`, {
    track,
    releases: [release],
  });

  await playRequest(accessToken, 'POST', `/applications/${packageName}/edits/${editId}/commit`, {});

  console.log(`uploaded version code ${versionCode} to track '${track}' (status '${releaseStatus}')`);
}

/**
 * Entry point; selects the subcommand.
 *
 * @returns {Promise<void>}
 */
async function main() {
  const [subcommand, ...remainingArguments] = process.argv.slice(2);
  if (subcommand !== 'upload-release') {
    console.error(
      'usage: node play-client.js upload-release ' +
        '--aab <path> --version-code <number> ' +
        '[--package <id>] [--track <track>] [--status <status>] [--release-notes <text>]',
    );
    process.exitCode = 2;
    return;
  }
  await uploadRelease(parseArguments(remainingArguments));
}

main().catch((error) => {
  console.error(`play-client: ${error.message}`);
  process.exitCode = 1;
});
