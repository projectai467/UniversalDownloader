# Security Audit — Phase 7

## Status

Tidak ditemukan bug kritis atau mayor pada backend yang tervalidasi. Android runtime audit dibatasi oleh tidak tersedianya Android SDK.

## API communication

- API production menggunakan HTTPS base URL.
- HTTP logging disabled pada release build.
- Tidak ada API key atau secret yang ditambahkan ke APK.
- Environment secret tetap berada di konfigurasi backend.
- Body request dibatasi 16KB.
- Rate limiting, request timeout, Helmet, CORS, request ID, dan centralized error handler aktif.

## URL dan SSRF

- Hanya HTTPS.
- Credentials dan explicit port ditolak.
- Hostname dinormalisasi dan dibatasi panjangnya.
- Domain allowlist diterapkan.
- DNS resolution diperiksa.
- Private/local IPv4 dan IPv6 ditolak.
- Direct media host wajib masuk allowlist eksplisit.
- Android OkHttp memakai public-address DNS policy.
- Redirect download dinonaktifkan.

## File storage

- MIME dibatasi ke tipe video yang disetujui.
- Ukuran maksimum 512 MiB.
- Content signature diverifikasi.
- Filename disanitasi.
- File ditulis melalui MediaStore.
- File incomplete dihapus.
- Menghapus history atau record library tidak menghapus file MediaStore.

## Android permissions

- `INTERNET` digunakan untuk inspeksi dan transfer.
- `POST_NOTIFICATIONS` diminta pada Android 13+.
- `FOREGROUND_SERVICE` dan `FOREGROUND_SERVICE_DATA_SYNC` digunakan untuk transfer foreground.
- `WRITE_EXTERNAL_STORAGE` hanya dideklarasikan sampai API 28.
- Android 10+ menggunakan scoped MediaStore storage.

## Remaining verification

Static source audit tidak menggantikan runtime permission test, APK secret scanning setelah packaging, network security test pada device, dan MediaStore behavior test pada API 26, 29, 33, serta 35.
