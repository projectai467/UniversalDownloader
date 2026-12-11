# Architecture

## Scope

Phase 1 establishes boundaries and operational foundations for Universal Downloader. There is no download workflow, provider integration, persistence feature, or transfer engine in this phase.

## Android architecture

The Android application follows MVVM within a Clean Architecture module layout:

```text
Presentation (feature modules / ViewModel / Compose)
        ↓
Domain (models / repository contracts / use cases)
        ↓
Data (repository implementations / remote and local sources)
        ↓
Infrastructure (network / database / platform)
```

- **Presentation** owns Compose screens, navigation, UI state, and ViewModels.
- **Domain** contains framework-independent business contracts and use cases. It does not depend on Android, Retrofit, Room, or Hilt.
- **Data** will coordinate sources and implement domain contracts as features are introduced.
- **Core modules** provide shared error handling, HTTP client configuration, Room setup, and common infrastructure.
- **Hilt** owns dependency graphs. The application component is configured in `app` and infrastructure bindings live in their relevant modules.
- **Coroutines and Flow** are the asynchronous primitives. ViewModels expose state using `StateFlow`.
- **Room** is configured as the local database boundary. No feature tables are created until a persistence requirement exists.

## Backend architecture

The backend uses a layered Express + TypeScript structure:

```text
HTTP routes → validation middleware → handlers/services → infrastructure
                    ↓
             centralized error handler
```

The server bootstrap is separate from the Express application so tests can import the app without opening a port. Environment values are validated once at startup with Zod. Helmet, CORS, JSON body limits, and rate limiting are applied centrally.

API routes are versioned under `/api/v1`. The inspection path is `route → validator → controller → InspectService → UrlService/MetadataAdapter → repository`. The default metadata repository is a disabled, explicit boundary: it returns no provider data rather than scraping or bypassing protected access. If a future adapter performs outbound requests, it must preserve the URL validation policy and use the configured timeout with no redirect to unvalidated hosts.

## Platform adapter architecture

`URLNormalizer` parses and canonicalizes input once. `PlatformDetector` delegates matching to registered `PlatformAdapter` instances in `PlatformRegistry`; adding a platform means adding an adapter and capability declaration rather than branching through every service. `CapabilityResolver` separates inspection, metadata, and download availability. `MetadataProvider` is a provider boundary; the current public oEmbed implementation is limited to providers that expose that public endpoint, while unsupported platforms return an explicit unavailable state.

## UI architecture

The `core:designsystem` module owns the visual language: Material 3 color roles, light/dark palettes, typography, shapes, status pills, action buttons, cards, thumbnails, loading placeholders, and empty/error states. Feature modules own screen composition and state transitions; they do not define duplicate visual tokens.

The app shell selects a bottom navigation bar on compact widths and a Material navigation rail on expanded widths. Each destination is independently composable and receives state through its ViewModel or local screen state. Home uses a single immutable `HomeUiState` and explicitly models idle, loading, preview, and error states. The preview is a link-detection shell only; it does not claim metadata or download execution.

## Environments

- Android build variants: `development` and `production`.
- Backend environment: `development`, `test`, and `production` through `NODE_ENV`.
- Secrets and machine-specific values are loaded from ignored `.env` files or Gradle properties; examples are committed.

## Error handling

Android exposes a small `AppError` model and maps unknown failures to a safe message. Backend errors use typed `AppError` instances and one final middleware that returns a stable JSON envelope. Internal stack traces are logged only in development.

## Security baseline

- No credentials are committed.
- Release Android builds disable cleartext traffic and enable shrinking configuration hooks.
- Backend uses Helmet, restrictive configurable CORS, bounded JSON payloads, and rate limiting.
- Request validation occurs at route boundaries.
