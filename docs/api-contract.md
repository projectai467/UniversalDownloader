# API contract — Phase 6

Base path: `/api/v1`

## `GET /health`

Returns service readiness, environment, and timestamp.

## `GET /platforms`

Returns configured public platform descriptors and whether inspection is enabled for each platform.

## `GET /capabilities`

Returns capability declarations. In this phase inspection is available for allowlisted platforms; metadata, formats, and quality selection remain disabled until an approved provider adapter exists.

## `POST /inspect`

Request:

```json
{ "url": "https://www.youtube.com/watch?v=example" }
```

Successful response:

```json
{
  "normalizedUrl": "https://www.youtube.com/watch?v=example",
  "platform": "youtube",
  "platformName": "YouTube",
  "valid": true,
  "downloadAvailable": false,
  "metadata": {
    "status": "not_available",
    "title": null,
    "thumbnailUrl": null,
    "durationSeconds": null
  },
  "formats": [],
  "capabilities": {
    "inspection": true,
    "metadata": false,
    "download": false,
    "formats": false,
    "qualitySelection": false
  },
  "note": "..."
}
```

The endpoint validates HTTPS, rejects URL credentials and explicit ports, checks the configured domain allowlist, resolves hostnames, and blocks private/local addresses. It does not bypass DRM, login, paywalls, or access controls.

Platform detection is adapter-based and currently recognizes TikTok, Instagram, YouTube, Facebook, X/Twitter, Telegram, Vimeo, Dailymotion, Twitch, and explicitly allowlisted direct video hosts. A recognized platform does not imply download support. The response exposes `metadata.status` and `downloadAvailable` independently; only configured direct-media hosts can report download availability.

Public oEmbed metadata is supported only for configured YouTube, Vimeo, and Dailymotion adapters when `METADATA_FETCH_ENABLED=true`. TikTok, Instagram, Facebook, X/Twitter, Telegram, Twitch, and direct video URLs return `metadata.status=not_available` unless a separately approved official provider adapter is added. Direct video URLs can expose one source format and download availability only when their host is explicitly configured in `DIRECT_VIDEO_DOMAINS`. No authentication, DRM, paywall, or access-control bypass is attempted.

The Android client persists download history and local media separately. Clearing history only deletes rows in `download_history`; it does not delete files from MediaStore. Library availability is reconciled against each stored content URI on startup. Media3 stores playback position in the `media` table.

Error responses use this envelope:

```json
{ "error": { "code": "DOMAIN_NOT_ALLOWED", "message": "This platform is not supported" } }
```
