# Universal Downloader

Universal Downloader is a native Android application with a separately deployable Node.js REST API. This repository currently contains **Phase 6: persistent download history, local media library, and Media3 playback on top of the Phase 5 transfer engine**. Protected-platform media extraction remains intentionally out of scope.

## Repository layout

- `android/` — Kotlin Android application and reusable Clean Architecture modules.
- `backend/` — Node.js + TypeScript REST API foundation.
- `docs/` — architecture, structure, development, and implementation status documentation.

## Quick start

### Android

Requirements: JDK 17, Android SDK Platform 35, Android SDK Build Tools 35, and Android Studio Ladybug or newer.

```bash
cd android
./gradlew assembleDevelopmentDebug
```

Open `android/` in Android Studio to run the app. The application uses the development API base URL by default. Configure a device/emulator URL in `android/gradle.properties` or a local Gradle property when backend integration is added.

### Backend

Requirements: Node.js 20+ and npm 10+.

```bash
cd backend
cp .env.example .env
npm install
npm run check
npm run dev
```

The versioned health endpoint is available at `http://localhost:3000/api/v1/health`.

## Documentation

- [Architecture](docs/architecture.md)
- [Project structure](docs/project-structure.md)
- [Development guide](docs/development-guide.md)
- [Implementation status](docs/implementation-status.md)
- [API contract](docs/api-contract.md)
- [Android build guide](android/BUILD.md)
- [Deployment guide](DEPLOYMENT.md)
- [Release notes](RELEASE_NOTES.md)
