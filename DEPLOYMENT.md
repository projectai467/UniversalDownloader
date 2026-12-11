# Deployment Guide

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

The GitHub Actions release workflow requires these repository secrets:

- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`
- `PRODUCTION_API_BASE_URL`

Optional repository variable:

- `DOWNLOAD_ALLOWED_HOSTS`

Push a version tag such as `v1.0.0` or run the workflow manually. The workflow uploads `UniversalDownloader-release.apk` and the Gradle build log as artifacts.

## Signing policy

- Never commit `.jks`, `.keystore`, passwords, or signing properties.
- Back up the release keystore securely.
- Keep the same signing key for future updates.
- Restrict GitHub secret access to release workflows.
