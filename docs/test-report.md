# Laporan Testing — Phase 7

Tanggal audit: 11 Desember 2026

## Ringkasan hasil

| Area | Hasil | Catatan |
|---|---|---|
| Backend unit test | Lulus | URL normalizer, platform adapter, SSRF address helper, dan policy terkait tervalidasi |
| Backend integration/API | Lulus | Health, platforms, capabilities, inspect, validation, 404, body limit |
| TypeScript typecheck | Lulus | `npm run typecheck` |
| Backend build | Lulus | `npm run build` |
| Dependency audit | Lulus | `npm audit --audit-level=high`: 0 vulnerability |
| Room migration | Source review | Migration v1→v2→v3 tersedia; runtime Android belum dapat dijalankan tanpa SDK |
| Download worker | Source review | Worker, queue, MediaStore, MIME/size/signature checks tersedia |
| Network failure | Source review | WorkManager retry dan explicit failed state tersedia |
| Android UI/device | Terblokir environment | Android SDK tidak tersedia, sehingga emulator/device test belum dapat dijalankan |

## Perintah yang dijalankan

```text
npm run check
npm run build
npm audit --audit-level=high
```

Hasil backend terakhir:

```text
Test files: 5 passed
Tests: 29 passed
Build: passed
Security audit: 0 vulnerabilities
```

## Cakupan test

- URL invalid dan hostname invalid
- HTTPS enforcement
- Credentials dan explicit port rejection
- Domain allowlist
- Private IPv4/IPv6 handling
- Platform detection
- Direct media adapter
- API success/error envelopes
- Request size limit
- Download MIME validation
- File size limit
- Container signature validation
- Safe filename handling
- Room-backed state flow by source inspection
- MediaStore and Media3 integration by source inspection

## Test yang tertunda

Android runtime test memerlukan Android SDK, emulator/device, serta URL media legal yang dapat dikonfigurasi. Test ini harus mencakup migration execution, WorkManager retry, MediaStore output, thumbnail, ExoPlayer seek, rotation, process death, dan permission behavior.
