'use strict';

/**
 * Google Play command line client for the release pipeline.
 *
 * The release pipeline (release-distribution.yml) uploads the signed
 * release bundle to the association's Google Play application. The
 * runners carry no service account key file; the upload runs in two
 * token steps (decision D-35, D-36): the GitHub Actions OIDC token is
 * exchanged through Workload Identity Federation for a short-lived
 * token of the federation principal, and that token generates the
 * upload token of the service account registered as a user in the
 * Google Play Console. The federation target is selected by the
 * environment variables `PLAY_GCP_PROJECT`, `PLAY_WIF_POOL`,
 * `PLAY_WIF_PROVIDER` and `PLAY_SERVICE_ACCOUNT` (set by the pipeline);
 * `PLAY_OIDC_TOKEN` carries the token the pipeline fetched from the
 * runner's OIDC endpoint.
 *
 * Subcommand:
 * - `upload-release` uploads the .aab with a resumable upload, attaches
 *   it to the given track as a release with German release notes and
 *   commits the edit.
 *
 * The script is written without third-party dependencies on purpose
 * (AGENTS.md section 10), mirroring `ios/ci/asc-client.js`.
 */

const crypto = require('node:crypto');
const fs = require('node:fs');

const androidPublisherBaseUrl = 'https://androidpublisher.googleapis.com/androidpublisher/v3';
const securityTokenServiceUrl = 'https://sts.googleapis.com/v1/token';
const iamCredentialsBaseUrl = 'https://iamcredentials.googleapis.com/v1';
const androidPublisherScope = 'https://www.googleapis.com/auth/androidpublisher';
const cloudPlatformScope = 'https://www.googleapis.com/auth/cloud-platform';
const serviceAccountTokenLifetimeSeconds = 3600;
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
 * Exchanges the GitHub Actions OIDC token for a short-lived access
 * token of the Workload Identity Federation principal. The token
 * carries the cloud-platform scope because it is used to generate the
 * service account token in the next step, not to call the Play API.
 *
 * @param {string} oidcToken The OIDC token fetched by the pipeline.
 * @returns {Promise<string>} The federation principal access token.
 */
async function exchangeOidcTokenForFederationToken(oidcToken) {
  const tokenForm = new URLSearchParams({
    audience: workloadIdentityAudience(),
    grant_type: 'urn:ietf:params:oauth:grant-type:token-exchange',
    requested_token_type: 'urn:ietf:params:oauth:token-type:access_token',
    scope: cloudPlatformScope,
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
 * Reads the e-mail address of the service account the pipeline uploads
 * with from the pipeline environment.
 *
 * @returns {string} The service account e-mail address.
 */
function serviceAccountEmail() {
  const email = process.env.PLAY_SERVICE_ACCOUNT;
  if (typeof email !== 'string' || email.length === 0) {
    throw new Error('PLAY_SERVICE_ACCOUNT must be set');
  }
  return email;
}

/**
 * Generates an access token that acts as the Play service account,
 * scoped to the Android Publisher API. The federation principal may
 * generate these tokens because the workload identity pool is bound to
 * the service account with the Workload Identity User role.
 *
 * @param {string} federationToken The federation principal access token.
 * @param {string} email The service account e-mail address.
 * @returns {Promise<string>} The service account access token.
 */
async function exchangeFederationTokenForServiceAccountToken(federationToken, email) {
  const tokenBody = {
    scope: [androidPublisherScope],
    lifetime: `${serviceAccountTokenLifetimeSeconds}s`,
  };
  const response = await fetch(
    `${iamCredentialsBaseUrl}/projects/-/serviceAccounts/${email}:generateAccessToken`,
    {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${federationToken}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(tokenBody),
    },
  );
  await failOnHttpError(response, 'service account token generation');
  const body = parseJsonOrRaw(await response.text());
  if (typeof body !== 'object' || body === null || typeof body.accessToken !== 'string') {
    throw new Error('the token generation response does not contain an access token');
  }
  return body.accessToken;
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
 * Starts a resumable bundle upload and returns its upload URL. The
 * Play JSON API expects the bundle metadata (SHA-256 hash) with the
 * start request, before the bundle bytes are sent to the upload URL.
 *
 * @param {string} accessToken The access token from the token exchange.
 * @param {string} packageName The Play package name of the application.
 * @param {string} editId The active edit identifier.
 * @param {string} bundleSha256Base64 Base64-encoded SHA-256 hash of the bundle.
 * @param {number} bundleByteSize The bundle size in bytes.
 * @returns {Promise<string>} The resumable upload URL.
 */
async function startResumableBundleUpload(
  accessToken,
  packageName,
  editId,
  bundleSha256Base64,
  bundleByteSize,
) {
  const response = await fetch(
    `${androidPublisherBaseUrl}/applications/${packageName}/edits/${editId}/bundles?uploadType=resumable`,
    {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${accessToken}`,
        'Content-Type': 'application/json',
        'X-Goog-Upload-Protocol': 'resumable',
        'X-Goog-Upload-Header-Content-Length': String(bundleByteSize),
      },
      body: JSON.stringify({ sha256: bundleSha256Base64 }),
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
  const versionCode = Number.parseInt(parsedOptions['version-code'] ?? '', 10);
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
  const email = serviceAccountEmail();

  const federationToken = await exchangeOidcTokenForFederationToken(oidcToken);
  const accessToken = await exchangeFederationTokenForServiceAccountToken(
    federationToken,
    email,
  );
  const bundleBytes = fs.readFileSync(bundlePath);

  const edit = await playRequest(accessToken, 'POST', `/applications/${packageName}/edits`, {});
  const editId = typeof edit === 'object' && edit !== null ? edit.id : undefined;
  if (typeof editId !== 'string') {
    throw new Error('the edit response does not contain an edit id');
  }

  const bundleSha256Base64 = crypto.createHash('sha256').update(bundleBytes).digest('base64');
  const uploadUrl = await startResumableBundleUpload(
    accessToken,
    packageName,
    editId,
    bundleSha256Base64,
    bundleBytes.length,
  );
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
