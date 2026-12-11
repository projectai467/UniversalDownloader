# Universal Downloader 1.0.0

## Phase 8 production preparation

- Added production release build configuration.
- Added R8 and resource shrinking.
- Added secure CI signing through GitHub Actions secrets.
- Added release APK artifact upload.
- Added build log artifact upload.
- Added backend production TLS and CORS fail-closed validation.
- Added Android and backend CI workflows.
- Added deployment and release documentation.

## Included product capabilities

- Adapter-based URL detection.
- Platform and capability inspection.
- Public metadata boundary.
- Explicit direct-media allowlist.
- Native WorkManager download queue.
- MIME, size, signature, host, and DNS validation.
- Room download state and history.
- MediaStore local storage.
- Searchable/sortable library.
- Media3 playback with saved position.
- Retry and cancellation.

## Deliberate limitations

- Protected-platform extraction is not implemented.
- DRM, authentication, paywall, and access-control bypass are not implemented.
- Pause/resume is not claimed.
- A production APK is only considered available after the release workflow produces and uploads it.

