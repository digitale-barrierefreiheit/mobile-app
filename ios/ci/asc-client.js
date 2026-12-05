'use strict';

/**
 * App Store Connect command line client for the CI pipelines.
 *
 * The GitHub Actions runners cannot log in to an Apple ID in Xcode, so
 * automatic code signing and `xcodebuild` uploads are not possible. This
 * script performs the equivalent work exclusively through the App Store
 * Connect REST API (see decision D-32):
 *
 * - `prepare-signing` resolves the app, finds or creates the App Store
 *   provisioning profile and installs it into the Xcode provisioning
 *   profiles directory, so `xcodebuild archive` can sign manually.
 * - `upload-build` uploads the exported IPA to App Store Connect through
 *   the build uploads API (`buildUploads` + `buildUploadFiles`) and waits
 *   until the build has finished processing. The build number defaults to
 *   `CURRENT_PROJECT_VERSION` from the project file; the optional
 *   `--build-number` overrides it, so a pipeline can stamp a unique build
 *   number per run (App Store Connect rejects a build whose number does
 *   not exceed the previously uploaded one).
 * - `next-build-number` reports the highest build number that App Store
 *   Connect already knows for the app plus one, so pipelines that share
 *   one app (for example the `dev` and `main` pipelines) cannot stamp
 *   colliding build numbers (see decision D-38).
 *
 * Authentication uses a signed JWT (ES256) from the App Store Connect
 * admin API key. The required environment variables are `ASC_API_KEY`
 * (path to the .p8 file), `ASC_KEY_ID` and `ASC_ISSUER_ID`; the dev- and
 *   main-environment workflow steps export them before invoking this
 *   script.
 *
 * The script is written without third-party dependencies on purpose: the
 * GitHub runners provide Node.js, and a zero-dependency script removes a
 * whole class of supply-chain risk (AGENTS.md section 10).
 */

const crypto = require('node:crypto');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');

const appStoreConnectBaseUrl = 'https://api.appstoreconnect.apple.com/v1';
const provisioningProfileName = 'digitale-barrierefreiheit.app-store';
const tokenLifetimeSeconds = 900;
const buildPollIntervalMilliseconds = 20000;
const buildPollTimeoutMilliseconds = 45 * 60 * 1000;
const profileListPageLimit = 200;
const buildUploadPlatform = 'IOS';
const buildUploadFileAssetType = 'ASSET';
const ipaUniformTypeIdentifier = 'com.apple.ipa';
const buildListPageSize = 20;
const completedBuildProcessingStates = new Set(['PROCESSING_COMPLETE', 'VALID']);
const failedBuildProcessingStates = new Set(['INVALID', 'PROCESSING_FAILED']);

/**
 * Converts a base64 signature component to the URL-safe base64 encoding
 * used by JSON Web Tokens.
 *
 * @param {Buffer} data The raw bytes to encode.
 * @returns {string} The URL-safe base64 string without padding.
 */
function toUrlSafeBase64(data) {
  return Buffer.from(data)
    .toString('base64')
    .replace(/\+/g, '-')
    .replace(/\//g, '_')
    .replace(/=+$/, '');
}

/**
 * Converts the DER-encoded ECDSA signature returned by the Node crypto
 * module into the raw 64-byte R||S form required by ES256 JWTs.
 *
 * @param {Buffer} derSignature The DER-encoded signature sequence.
 * @returns {Buffer} The concatenated R and S values, 32 bytes each.
 */
function convertDerSignatureToRaw(derSignature) {
  let offset = 2;
  const readDerInteger = () => {
    if (derSignature[offset] !== 0x02) {
      throw new Error('expected a DER integer in the ECDSA signature');
    }
    const length = derSignature[offset + 1];
    const value = derSignature.subarray(offset + 2, offset + 2 + length);
    offset += 2 + length;
    return value;
  };
  const normalizeToThirtyTwoBytes = (part) => {
    const withoutLeadingZero = part[0] === 0 ? part.subarray(1) : part;
    if (withoutLeadingZero.length > 32) {
      throw new Error('the ECDSA signature part is too long');
    }
    const normalized = Buffer.alloc(32);
    withoutLeadingZero.copy(normalized, 32 - withoutLeadingZero.length);
    return normalized;
  };
  const firstValue = readDerInteger();
  const secondValue = readDerInteger();
  return Buffer.concat([
    normalizeToThirtyTwoBytes(firstValue),
    normalizeToThirtyTwoBytes(secondValue)
  ]);
}

/**
 * Creates a signed App Store Connect JWT for one API request.
 *
 * @param {string} privateKeyPath Absolute path to the .p8 admin key file.
 * @param {string} keyIdentifier The App Store Connect API key identifier.
 * @param {string} issuerIdentifier The App Store Connect issuer identifier.
 * @returns {string} The complete JWT ready to be sent as a Bearer token.
 */
function createAppStoreConnectToken(privateKeyPath, keyIdentifier, issuerIdentifier) {
  const privateKey = crypto.createPrivateKey(fs.readFileSync(privateKeyPath, 'utf8'));
  const issueTimeSeconds = Math.floor(Date.now() / 1000);
  const header = toUrlSafeBase64(
    JSON.stringify({ alg: 'ES256', kid: keyIdentifier, typ: 'JWT' })
  );
  const payload = toUrlSafeBase64(
    JSON.stringify({
      aud: 'appstoreconnect-v1',
      exp: issueTimeSeconds + tokenLifetimeSeconds,
      iat: issueTimeSeconds,
      iss: issuerIdentifier
    })
  );
  const signingInput = `${header}.${payload}`;
  const derSignature = crypto.sign('sha256', Buffer.from(signingInput), privateKey);
  return `${signingInput}.${toUrlSafeBase64(convertDerSignatureToRaw(derSignature))}`;
}

/**
 * Performs one authenticated request against the App Store Connect API.
 *
 * @param {string} method The HTTP method (`GET`, `POST`, `PUT`).
 * @param {string} requestPath The API path including the `/v1` prefix.
 * @param {object | null} body The JSON request body, or null for none.
 * @returns {Promise<object>} The decoded JSON response document.
 */
async function callAppStoreConnect(method, requestPath, body) {
  const privateKeyPath = process.env.ASC_API_KEY;
  const keyIdentifier = process.env.ASC_KEY_ID;
  const issuerIdentifier = process.env.ASC_ISSUER_ID;
  const token = createAppStoreConnectToken(privateKeyPath, keyIdentifier, issuerIdentifier);
  const response = await fetch(`${appStoreConnectBaseUrl}${requestPath}`, {
    body: body === null ? undefined : JSON.stringify(body),
    headers: {
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    },
    method
  });
  const responseBody = await response.text();
  if (!response.ok) {
    let errorDetail = responseBody;
    try {
      const errors = JSON.parse(responseBody).errors;
      if (errors && errors.length > 0) {
        errorDetail = errors
          .map((error) => `${error.code}: ${error.title} – ${error.detail}`)
          .join('; ');
      }
    } catch (decodeFailure) {
      errorDetail = `unparsable API error response: ${responseBody}`;
    }
    throw new Error(
      `App Store Connect API request ${method} ${requestPath} failed with ` +
        `HTTP ${response.status}: ${errorDetail}`
    );
  }
  return JSON.parse(responseBody);
}

/**
 * Looks up the App Store Connect app for a bundle identifier.
 *
 * @param {string} bundleIdentifier The iOS bundle identifier.
 * @returns {Promise<object | null>} The app resource, or null if not found.
 */
async function findAppByBundleId(bundleIdentifier) {
  const response = await callAppStoreConnect(
    'GET',
    `/apps?filter[bundleId]=${encodeURIComponent(bundleIdentifier)}`
  );
  return response.data.length > 0 ? response.data[0] : null;
}

/**
 * Looks up the App Store Connect bundle ID resource for a bundle
 * identifier. The profile creation endpoint references this resource,
 * not the app.
 *
 * @param {string} bundleIdentifier The iOS bundle identifier.
 * @returns {Promise<string>} The numeric bundle ID resource identifier.
 */
async function findBundleIdResourceId(bundleIdentifier) {
  const response = await callAppStoreConnect(
    'GET',
    `/bundleIds?filter[identifier]=${encodeURIComponent(bundleIdentifier)}`
  );
  if (response.data.length === 0) {
    throw new Error(
      `the bundle identifier ${bundleIdentifier} is not registered in the ` +
        'Apple Developer account'
    );
  }
  return response.data[0].id;
}

/**
 * Finds the App Store distribution certificate of the team, preferring
 * the certificate with the latest expiration date.
 *
 * @returns {Promise<object>} The certificate resource.
 */
async function findActiveAppStoreCertificate() {
  const response = await callAppStoreConnect(
    'GET',
    '/certificates?filter[certificateType]=DISTRIBUTION'
  );
  if (response.data.length === 0) {
    throw new Error(
      'no distribution certificate found in App Store Connect; ' +
        'register the distribution certificate in App Store Connect first'
    );
  }
  return [...response.data].sort(
    (firstCertificate, secondCertificate) =>
      secondCertificate.attributes.expirationDate.localeCompare(
        firstCertificate.attributes.expirationDate
      )
  )[0];
}

/**
 * Lists the active iOS App Store profiles and returns the one that covers
 * the given bundle identifier.
 *
 * @param {string} bundleIdentifier The iOS bundle identifier.
 * @returns {Promise<object | null>} The matching profile resource or null.
 */
async function findActiveAppStoreProfile(bundleIdentifier) {
  const response = await callAppStoreConnect(
    'GET',
    `/profiles?filter[profileState]=ACTIVE&include=bundleId&limit=${profileListPageLimit}`
  );
  const bundleIdToResourceId = new Map();
  for (const includedResource of response.included || []) {
    if (includedResource.type === 'bundleIds') {
      bundleIdToResourceId.set(
        includedResource.attributes.identifier,
        includedResource.id
      );
    }
  }
  const targetBundleIdResource = bundleIdToResourceId.get(bundleIdentifier);
  if (targetBundleIdResource === undefined) {
    return null;
  }
  for (const profile of response.data) {
    const bundleIdResource =
      profile.relationships &&
      profile.relationships.bundleId &&
      profile.relationships.bundleId.data &&
      profile.relationships.bundleId.data.id;
    if (bundleIdResource === targetBundleIdResource) {
      return profile;
    }
  }
  return null;
}

/**
 * Creates an App Store provisioning profile for the given bundle ID and
 * certificate.
 *
 * @param {string} bundleIdResourceId The bundle ID resource identifier.
 * @param {string} certificateId The certificate resource identifier.
 * @returns {Promise<object>} The created profile resource.
 */
async function createAppStoreProfile(bundleIdResourceId, certificateId) {
  const response = await callAppStoreConnect('POST', '/profiles', {
    data: {
      attributes: {
        name: provisioningProfileName,
        profileType: 'IOS_APP_STORE'
      },
      relationships: {
        bundleId: { data: { id: bundleIdResourceId, type: 'bundleIds' } },
        certificates: {
          data: [{ id: certificateId, type: 'certificates' }]
        }
      },
      type: 'profiles'
    }
  });
  return response.data;
}

/**
 * Reads the profile content and metadata of one profile from the
 * `/v1/profiles` endpoint, which (unlike `/v1/provisioningProfiles`)
 * includes the base64-encoded profile data.
 *
 * @param {string} profileId The numeric profile identifier.
 * @returns {Promise<{uuid: string, name: string, content: Buffer}>}
 *   The profile metadata and raw content.
 */
async function readProfileContent(profileId) {
  const response = await callAppStoreConnect('GET', `/profiles/${profileId}`);
  const attributes = response.data.attributes;
  if (attributes.profileState !== 'ACTIVE') {
    throw new Error(
      `the provisioning profile is not active (state: ${attributes.profileState})`
    );
  }
  return {
    content: Buffer.from(attributes.profileContent, 'base64'),
    name: attributes.name,
    uuid: attributes.uuid
  };
}

/**
 * Writes the profile into the Xcode provisioning profiles directory using
 * the canonical `<uuid>.mobileprovision` file name, so `xcodebuild` can
 * find it by name or UUID.
 *
 * @param {{uuid: string, content: Buffer}} profile The profile data.
 */
function installProfileIntoXcodeDirectory(profile) {
  const profileDirectory = path.join(
    os.homedir(),
    'Library',
    'Developer',
    'Xcode',
    'UserData',
    'Provisioning Profiles'
  );
  fs.mkdirSync(profileDirectory, { recursive: true });
  const profileFilePath = path.join(profileDirectory, `${profile.uuid}.mobileprovision`);
  fs.writeFileSync(profileFilePath, profile.content);
}

/**
 * Appends one `name=value` line to the GitHub Actions step output file so
 * the workflow can read the values in later steps.
 *
 * @param {string} name The output name.
 * @param {string} value The output value.
 */
function writeStepOutput(name, value) {
  const stepOutputPath = process.env.GITHUB_OUTPUT;
  if (stepOutputPath) {
    fs.appendFileSync(stepOutputPath, `${name}=${value}\n`);
  }
}

/**
 * Resolves the app, makes sure an active App Store profile exists for the
 * bundle identifier and installs the profile for manual code signing.
 *
 * @param {string} bundleIdentifier The iOS bundle identifier.
 * @returns {Promise<void>}
 */
async function prepareSigning(bundleIdentifier) {
  const app = await findAppByBundleId(bundleIdentifier);
  if (app === null) {
    throw new Error(
      `the app for ${bundleIdentifier} does not exist in App Store Connect; ` +
        'create it in the App Store Connect web interface (the CI API key ' +
        'is not allowed to create apps)'
    );
  }
  const certificate = await findActiveAppStoreCertificate();
  let profile = await findActiveAppStoreProfile(bundleIdentifier);
  if (profile === null) {
    const bundleIdResourceId = await findBundleIdResourceId(bundleIdentifier);
    profile = await createAppStoreProfile(bundleIdResourceId, certificate.id);
    console.log(`created App Store provisioning profile ${provisioningProfileName}`);
  }
  const profileData = await readProfileContent(profile.id);
  installProfileIntoXcodeDirectory(profileData);
  console.log(`installed provisioning profile ${profileData.uuid} into Xcode`);
  writeStepOutput('provisioningProfileName', profileData.name);
  writeStepOutput('provisioningProfileUuid', profileData.uuid);
}

/**
 * Reads the marketing version and the build number from the Xcode
 * project file.
 *
 * @param {string} projectFilePath Absolute path to the project.pbxproj file.
 * @returns {{shortVersion: string, buildNumber: string}} The version strings.
 */
function readProjectVersionNumbers(projectFilePath) {
  const projectFileContent = fs.readFileSync(projectFilePath, 'utf8');
  const shortVersionMatch = projectFileContent.match(
    /MARKETING_VERSION\s*=\s*"?([^";]+)"?\s*;/
  );
  if (shortVersionMatch === null) {
    throw new Error('MARKETING_VERSION not found in the Xcode project file');
  }
  const buildNumberMatch = projectFileContent.match(
    /CURRENT_PROJECT_VERSION\s*=\s*"?([^";]+)"?\s*;/
  );
  if (buildNumberMatch === null) {
    throw new Error('CURRENT_PROJECT_VERSION not found in the Xcode project file');
  }
  return {
    buildNumber: buildNumberMatch[1].trim(),
    shortVersion: shortVersionMatch[1].trim()
  };
}

/**
 * Creates a build upload record in App Store Connect for one app version.
 *
 * @param {string} appId The numeric App Store Connect app identifier.
 * @param {string} shortVersion The marketing version (CFBundleShortVersionString).
 * @param {string} buildNumber The build number (CFBundleVersion).
 * @returns {Promise<string>} The build upload resource identifier.
 */
async function createBuildUpload(appId, shortVersion, buildNumber) {
  const response = await callAppStoreConnect('POST', '/buildUploads', {
    data: {
      attributes: {
        cfBundleShortVersionString: shortVersion,
        cfBundleVersion: buildNumber,
        platform: buildUploadPlatform
      },
      relationships: {
        app: { data: { id: appId, type: 'apps' } }
      },
      type: 'buildUploads'
    }
  });
  return response.data.id;
}

/**
 * Reserves an upload file slot on a build upload and returns the
 * presigned upload operations for the IPA.
 *
 * @param {string} buildUploadId The build upload resource identifier.
 * @param {string} fileName The IPA file name.
 * @param {number} fileSize The IPA size in bytes.
 * @returns {Promise<{fileId: string, uploadOperations: object[]}>} The file slot and its upload operations.
 */
async function reserveBuildUploadFile(buildUploadId, fileName, fileSize) {
  const response = await callAppStoreConnect('POST', '/buildUploadFiles', {
    data: {
      attributes: {
        assetType: buildUploadFileAssetType,
        fileName,
        fileSize,
        uti: ipaUniformTypeIdentifier
      },
      relationships: {
        buildUpload: { data: { id: buildUploadId, type: 'buildUploads' } }
      },
      type: 'buildUploadFiles'
    }
  });
  return {
    fileId: response.data.id,
    uploadOperations: response.data.attributes.uploadOperations
  };
}

/**
 * Uploads one part of the IPA to its presigned Apple storage URL.
 *
 * @param {object} uploadOperation One entry from the file reservation response.
 * @param {Buffer} fileContent The full IPA content.
 */
async function uploadFilePart(uploadOperation, fileContent) {
  const partContent = fileContent.subarray(
    uploadOperation.offset,
    uploadOperation.offset + uploadOperation.length
  );
  const partHeaders = {};
  for (const requestHeader of uploadOperation.requestHeaders) {
    partHeaders[requestHeader.name] = requestHeader.value;
  }
  const response = await fetch(uploadOperation.url, {
    body: partContent,
    headers: partHeaders,
    method: 'PUT'
  });
  if (!response.ok) {
    throw new Error(
      `uploading build file part ${uploadOperation.partNumber} failed with ` +
        `HTTP ${response.status}: ${await response.text()}`
    );
  }
}

/**
 * Marks the upload file as fully uploaded so that App Store Connect
 * starts processing the build.
 *
 * @param {string} fileId The build upload file resource identifier.
 */
async function commitBuildUploadFile(fileId) {
  await callAppStoreConnect('PATCH', `/buildUploadFiles/${fileId}`, {
    data: {
      attributes: { uploaded: true },
      id: fileId,
      type: 'buildUploadFiles'
    }
  });
}

/**
 * Registers a new build upload, streams the IPA to the presigned upload
 * URLs and commits the file.
 *
 * @param {string} appId The numeric App Store Connect app identifier.
 * @param {string} ipaFilePath Absolute path to the exported IPA.
 * @param {string} shortVersion The marketing version of the build.
 * @param {string} buildNumber The build number of the build.
 */
async function uploadBuild(appId, ipaFilePath, shortVersion, buildNumber) {
  const buildUploadId = await createBuildUpload(appId, shortVersion, buildNumber);
  const fileName = path.basename(ipaFilePath);
  const fileSize = fs.statSync(ipaFilePath).size;
  const { fileId, uploadOperations } = await reserveBuildUploadFile(
    buildUploadId,
    fileName,
    fileSize
  );
  const fileContent = fs.readFileSync(ipaFilePath);
  for (const uploadOperation of uploadOperations) {
    await uploadFilePart(uploadOperation, fileContent);
  }
  await commitBuildUploadFile(fileId);
}

/**
 * Looks up the build with the given build number and returns its
 * attributes.
 *
 * The build resource exposes the build number in the `version`
 * attribute; `cfBundleVersion` is only the request field of the
 * `buildUploads` creation endpoint.
 *
 * @param {string} appId The numeric App Store Connect app identifier.
 * @param {string} buildNumber The build number (CFBundleVersion).
 * @returns {Promise<object | null>} The build attributes, or null when the build does not exist yet.
 */
async function findBuildByNumber(appId, buildNumber) {
  const response = await callAppStoreConnect(
    'GET',
    `/builds?filter[app]=${appId}&limit=${buildListPageSize}&sort=-uploadedDate`
  );
  const build = response.data.find(
    (candidate) => candidate.attributes.version === buildNumber
  );
  return build === undefined ? null : build.attributes;
}

/**
 * Extracts the relative path of the next result page from an API
 * response, or null when the list is complete.
 *
 * @param {object} response The decoded API response document.
 * @returns {string | null} The next page path relative to the API base URL.
 */
function nextBuildsPagePath(response) {
  const nextPageUrl =
    response.pagination && response.pagination.next;
  if (typeof nextPageUrl !== 'string') {
    return null;
  }
  if (!nextPageUrl.startsWith(appStoreConnectBaseUrl)) {
    return null;
  }
  return nextPageUrl.slice(appStoreConnectBaseUrl.length);
}

/**
 * Lists all builds of the app and returns the highest build number
 * among them.
 *
 * @param {string} appId The numeric App Store Connect app identifier.
 * @returns {Promise<number>} The highest build number, or 0 when the app has no builds.
 */
async function readHighestBuildNumber(appId) {
  let highestBuildNumber = 0;
  let requestPath = `/builds?filter[app]=${appId}&limit=${buildListPageSize}&sort=-uploadedDate`;
  while (requestPath !== null) {
    const response = await callAppStoreConnect('GET', requestPath);
    for (const build of response.data) {
      const buildNumber = Number.parseInt(build.attributes.version, 10);
      if (Number.isInteger(buildNumber) && buildNumber > highestBuildNumber) {
        highestBuildNumber = buildNumber;
      }
    }
    requestPath = nextBuildsPagePath(response);
  }
  return highestBuildNumber;
}

/**
 * Waits until the build matching the given build number appears and its
 * processing state reaches a terminal state.
 *
 * @param {string} appId The numeric App Store Connect app identifier.
 * @param {string} buildNumber The build number (CFBundleVersion).
 * @returns {Promise<string>} The final build processing state.
 */
async function waitForBuildCompletion(appId, buildNumber) {
  const deadline = Date.now() + buildPollTimeoutMilliseconds;
  let latestState = 'AWAITING_PROCESSING';
  while (Date.now() < deadline) {
    const buildAttributes = await findBuildByNumber(appId, buildNumber);
    if (buildAttributes !== null) {
      latestState = buildAttributes.processingState;
      if (completedBuildProcessingStates.has(latestState)) {
        return latestState;
      }
      if (failedBuildProcessingStates.has(latestState)) {
        throw new Error(
          `the build failed processing in App Store Connect (${latestState})`
        );
      }
    }
    await new Promise((resolve) => setTimeout(resolve, buildPollIntervalMilliseconds));
  }
  throw new Error(
    `timed out while waiting for the build to finish processing ` +
      `(last state: ${latestState})`
  );
}

/**
 * Parses the command line arguments into a subcommand and an option map.
 *
 * @param {string[]} argv The argument vector without the Node binary.
 * @returns {{subcommand: string, options: Map<string, string>}}
 */
function parseCommandLineArguments(argv) {
  const [subcommand, ...rest] = argv;
  const options = new Map();
  for (let index = 0; index < rest.length; index += 1) {
    const argument = rest[index];
    if (argument.startsWith('--')) {
      options.set(argument.slice(2), rest[index + 1]);
      index += 1;
    }
  }
  return { options, subcommand };
}

/**
 * Entry point: dispatches to the requested subcommand and reports
 * failures with a non-zero exit code.
 *
 * @returns {Promise<void>}
 */
async function main() {
  const { options, subcommand } = parseCommandLineArguments(process.argv.slice(2));
  if (subcommand === 'prepare-signing') {
    await prepareSigning(options.get('bundle-id'));
  } else if (subcommand === 'upload-build') {
    const app = await findAppByBundleId(options.get('bundle-id'));
    if (app === null) {
      throw new Error('the app was not found in App Store Connect');
    }
    const { buildNumber: projectBuildNumber, shortVersion } =
      readProjectVersionNumbers(options.get('project-path'));
    const buildNumber = options.get('build-number') ?? projectBuildNumber;
    await uploadBuild(app.id, options.get('ipa'), shortVersion, buildNumber);
    const finalState = await waitForBuildCompletion(app.id, buildNumber);
    console.log(
      `build ${buildNumber} (version ${shortVersion}) uploaded, ` +
        `final state: ${finalState}`
    );
  } else if (subcommand === 'next-build-number') {
    const app = await findAppByBundleId(options.get('bundle-id'));
    if (app === null) {
      throw new Error('the app was not found in App Store Connect');
    }
    const highestBuildNumber = await readHighestBuildNumber(app.id);
    const nextBuildNumber = String(highestBuildNumber + 1);
    console.log(
      `highest uploaded build number is ${highestBuildNumber}; ` +
        `the next build number is ${nextBuildNumber}`
    );
    writeStepOutput('buildNumber', nextBuildNumber);
  } else {
    throw new Error(
      `unknown subcommand "${subcommand}"; expected prepare-signing, ` +
        'upload-build or next-build-number'
    );
  }
}

main().catch((failure) => {
  console.error(`asc-client: ${failure.message}`);
  process.exitCode = 1;
});
