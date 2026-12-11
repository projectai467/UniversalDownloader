# Deployment Guide

## Local development backend

The installable APK points at a backend URL you choose. To serve one from the
phone or a computer on the same Wi-Fi network:

```bash
cd backend
cp .env.example .env          # then set DIRECT_VIDEO_DOMAINS
nohup npm run dev > backend.log 2>&1 &
```

`DIRECT_VIDEO_DOMAINS` must list the same HTTPS hosts you pass as
`download_allowed_hosts` when building the APK, otherwise inspection reports the
link as not downloadable. The web client is served from the same origin at `/`.

## Backend production

1. Provision a server with Node.js 22 or later.
2. Install dependencies with `npm ci --omit=dev`.
3. Configure environment variables outside source control.
4. Provide readable TLS certificate and private key paths.
5. Configure a production CORS origin.
6. Configure `DIRECT_VIDEO_DOMAINS` only for hosts that are legally authorized and intentionally supported.
7. Start with `npm start` behind a process supervisor.

The backend refuses to start in production without both TLS paths. It also refuses development/placeholder CORS origins in production.

Required production values:

```env
NODE_ENV=production
PORT=3000
HOST=127.0.0.1
CORS_ORIGINS=https://app.your-domain.example
TLS_CERT_PATH=/etc/ssl/universal-downloader/fullchain.pem
TLS_KEY_PATH=/etc/ssl/universal-downloader/privkey.pem
ALLOWED_DOMAINS=...
DIRECT_VIDEO_DOMAINS=...
```

Production startup fails closed when TLS paths are missing or CORS contains development/placeholder origins.

Health check:

```text
GET https://api.your-domain.example/api/v1/health
```

Monitor HTTP 5xx rate, 408/429 rate, latency, process restarts, disk usage, TLS expiry, and health endpoint availability. Logs are structured JSON through Pino.

## Android release

Two workflows produce APKs:

### `Android APK` (installable builds)

Run it from Actions → **Android APK** → Run workflow. Inputs:

| Input | Meaning |
| --- | --- |
| `api_base_url` | Backend base URL baked into the APK; must end with `/api/v1/` |
| `download_allowed_hosts` | Comma-separated HTTPS hosts the download engine accepts |
| `build_type` | `debug` for a throwaway test build, `release` for a signed build that can be upgraded in place |

The `development` flavor allows cleartext HTTP so it can reach a backend on the
local network. The `production` flavor keeps HTTPS-only networking and rejects
non-HTTPS URLs at build time.

Every APK is signed and verified in CI with `apksigner`, and the SHA-256 digest
is printed in the log and written next to the artifact.

### `Android release` (production)

The production workflow needs a real HTTPS backend plus these repository
secrets:

- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`
- `PRODUCTION_API_BASE_URL`

Optional repository variable:

- `DOWNLOAD_ALLOWED_HOSTS`

Push a version tag such as `v1.0.0` or run the workflow manually. When any of the
secrets above is missing, the preflight job reports it as a notice and skips the
release job instead of failing the run.

## Signing policy

- Never commit `.jks`, `.keystore`, passwords, or signing properties.
- Back up the release keystore securely.
- Keep the same signing key for future updates.
- Restrict GitHub secret access to release workflows.
