# Android Build Guide

## Requirements

- Android SDK Platform 35
- Android Build Tools 35.0.0
- JDK 17
- Gradle Wrapper included in this repository

## Debug build

```bash
cd android
./gradlew :app:assembleDevelopmentDebug
```

Development uses the emulator API URL and is not suitable for production.

## Release build

The production release requires a real API URL and signing values. The URL is passed to both the app and network modules. Do not commit a keystore or passwords.

```bash
cd android
./gradlew :app:assembleProductionRelease \
  -PversionCode=1 \
  -PversionName=1.0.0 \
  -PproductionApiBaseUrl=https://api.your-domain.example/api/v1/ \
  -PdownloadAllowedHosts=media.your-domain.example \
  -PreleaseStoreFile=/secure/path/release.jks \
  -PreleaseStorePassword="$RELEASE_STORE_PASSWORD" \
  -PreleaseKeyAlias="$RELEASE_KEY_ALIAS" \
  -PreleaseKeyPassword="$RELEASE_KEY_PASSWORD"
```

Output:

```text
app/build/outputs/apk/release/app-production-release.apk
```

The release build enables R8 and resource shrinking. Retrofit/Gson, Room, and the Hilt worker have explicit keep rules in `app/proguard-rules.pro`.
