# Phase 8 Build Report

## Status: RELEASE BUILD NOT EXECUTED IN THIS ENVIRONMENT

No APK is claimed or attached from this environment.

The repository does not have an Android SDK installed. A Gradle invocation stops during SDK discovery with:

```text
SDK location not found. Define a valid SDK location with an ANDROID_HOME environment variable or by setting the sdk.dir path...
```

Therefore the following cannot honestly be marked passed here:

- Signed release APK generation
- APK installation
- Application launch on a device/emulator
- Navigation runtime test
- API connectivity from APK
- Legal download runtime test
- MediaStore runtime test
- Library runtime test
- Media3 playback runtime test

The expected output file is not present in this workspace and is intentionally not fabricated:

```text
UniversalDownloader-release.apk: NOT GENERATED
```

## Release pipeline prepared

GitHub Actions workflow:

```text
.github/workflows/android-release.yml
```

It performs:

1. Repository checkout
2. JDK 17 setup
3. Android SDK setup
4. SDK platform/build-tools installation
5. Backend tests/build/audit
6. Android tests
7. Base64 keystore decoding from GitHub Secret
8. Signed production release build
9. APK rename to `UniversalDownloader-release.apk`
10. APK artifact upload
11. Build log artifact upload

## Required release secrets

- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`
- `PRODUCTION_API_BASE_URL`

Optional repository variable:

- `DOWNLOAD_ALLOWED_HOSTS`

## Expected artifact

```text
UniversalDownloader-release.apk
```

The artifact only exists after the GitHub Actions job succeeds. The workflow uses `if-no-files-found: error`, so a missing APK fails the release job instead of producing a false success.
