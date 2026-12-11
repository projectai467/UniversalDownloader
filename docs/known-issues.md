# Known Issues — Phase 7

## Environment blocker

Android SDK tidak tersedia pada environment audit. Gradle berhenti sebelum compile dengan:

```text
SDK location not found
```

Akibatnya belum ada hasil device/emulator untuk migration runtime, UI screenshot, ExoPlayer, MediaStore, permission dialog, atau performance profiler.

## Product limitations

- Pause/resume belum diimplementasikan dan tidak diklaim.
- Download hanya tersedia untuk direct media host yang dikonfigurasi eksplisit.
- Platform sosial tidak dikonversi menjadi media URL.
- Metadata provider resmi/berizin belum tersedia untuk semua platform.
- Thumbnail fallback hanya menggunakan MediaStore thumbnail API; caching khusus belum ditambahkan.

## Recommended follow-up after SDK setup

1. Jalankan `./gradlew test` dan instrumented tests.
2. Uji migration v1→v2→v3 pada database fixture.
3. Uji API 26, 29, 33, dan 35.
4. Uji process death selama transfer.
5. Jalankan LeakCanary/Android Studio profiler.
6. Jalankan screenshot/UI tests pada compact dan expanded window.

