# Development guide

## Prerequisites

- Android Studio Ladybug (or newer), JDK 17, Android SDK 35.
- Node.js 20 or newer and npm 10 or newer.
- Git.

## Android setup

1. Open `android/` in Android Studio.
2. Allow Gradle to download dependencies.
3. Select the `developmentDebug` variant for local work.
4. Run `assembleDevelopmentDebug` or launch the app on an emulator.

The Phase 2 UI should be checked in both light and dark themes, on a compact phone width and an expanded/tablet width. The app switches from a bottom navigation bar to a Material navigation rail at 600dp.

The development variant uses `http://10.0.2.2:3000/` for the Android emulator. A physical device should use the host machine's LAN address through a local Gradle property. Production uses `https://api.example.invalid/` as an explicit placeholder until deployment configuration is approved.

## Backend setup

```bash
cd backend
cp .env.example .env
npm install
npm run check
npm run dev
```

Commands:

- `npm run dev` — watch-mode development server.
- `npm run build` — compile TypeScript to `dist/`.
- `npm run start` — run compiled production server.
- `npm run check` — typecheck, lint, and test.

The API is versioned under `/api/v1`. Production startup requires `TLS_CERT_PATH` and `TLS_KEY_PATH`; the server then creates an HTTPS listener directly. Development may use HTTP locally, while the Android production flavor is configured for an HTTPS API base URL.

Security defaults include a 16KB JSON body limit, request timeout, structured request IDs, rate limiting, HTTPS-only inspected URLs, configured platform allowlisting, credential/port rejection, DNS resolution checks, and private-address blocking. The metadata repository is intentionally disabled until an approved provider adapter is available.

## Phase 5 direct downloads

The Android transfer engine accepts only HTTPS media URLs whose exact host is configured at build time with `-PdownloadAllowedHosts=media.example.com`. The backend must also have that host in `DIRECT_VIDEO_DOMAINS`; a recognized social/platform URL is never converted into a media URL. The worker validates the response MIME (`video/mp4`, `video/webm`, or `video/quicktime`), a 512 MiB maximum, container signature, exact host/DNS public address, and a sanitized filename before committing the file to `MediaStore/Movies/Universal Downloader`. WorkManager retries transient I/O failures, while user retry starts a fresh transfer. Pause/resume is intentionally not exposed.

## Phase 6 persistence and playback

Room schema version 3 separates transfer state, durable history, local media, and app settings. The library indexes completed MediaStore URIs, checks availability on startup, and never deletes a file when history or a library row is removed. Search and recent/name/size sorting are database-backed. Media3 restores each video's saved playback position and writes the latest position when leaving the player. Files that no longer exist remain visible as unavailable records instead of being silently recreated or treated as playable.

## Adding a feature

1. Define domain models and repository contracts.
2. Add data/network/database implementations behind those contracts.
3. Bind implementations with Hilt.
4. Add a ViewModel exposing immutable `StateFlow`.
5. Add a Compose screen and a typed navigation destination.
6. Add the corresponding backend route only when its API contract is defined.
7. Update `implementation-status.md` and relevant architecture documentation.

## UI development rules

- Reuse components and tokens from `core:designsystem`.
- Keep screen state in a ViewModel or a small, local state holder; do not place business logic in composables.
- Use Material 3 navigation and minimum 48dp touch targets.
- Provide loading, empty, and error states for every data-driven screen.
- Keep placeholder actions disabled or clearly labeled until their domain operation exists.

## Configuration

Never commit `.env`, signing files, API keys, or production endpoints containing secrets. Use `.env.example` and Gradle properties to document required values.
