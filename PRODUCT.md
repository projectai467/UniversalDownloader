# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Stack

delegated: static HTML/CSS/JS served by the existing Express backend (zero new dependencies, same-origin API calls).

## Users

The project owner testing Universal Downloader before an APK exists, from a phone or desktop browser on the local network.

## Product Purpose

Provide a browser version of the Universal Downloader app so the owner can try inspecting media URLs against the local backend without installing an APK. Success means every main screen (Home, Downloads, Library, Settings) is reachable and URL inspection works end to end.

## Positioning

A thin web client over the same REST API the Android app uses; it proves the backend contract without duplicating the native transfer engine.

## Operating Context

- Backend runs locally at `http://192.168.1.4:8080` (development, no TLS).
- Web client is served from the same origin, so no CORS configuration is required.
- Copy and structure mirror the Android app screens in `android/feature/*`.

## Capabilities and Constraints

- Confirmed backend endpoints: `GET /api/v1/health`, `GET /api/v1/platforms`, `GET /api/v1/capabilities`, `POST /api/v1/inspect`.
- No backend download, library, or history endpoints exist yet; web Downloads and Library persist only in browser `localStorage` and are labeled as browser-local.
- Direct-media downloads can be initiated from the browser; platform downloads remain app-side.
- CSP from helmet restricts scripts and images to same-origin; external thumbnails degrade to a placeholder.

## Evidence on Hand

- Android screens and design palette in `android/` (source of structure and color roles).
- Live backend health response at `http://192.168.1.4:8080/api/v1/health`.
- No testimonials, analytics, or production claims; none may be invented.

## Product Principles

1. Mirror the Android app's information architecture before inventing new screens.
2. Never claim download capability the backend does not expose.
3. Browser-local state must be labeled so it is not mistaken for synced data.
4. Every failure state explains the actual cause (network, validation, unsupported URL).

## Accessibility & Inclusion

Standard keyboard navigation and visible focus states; status is conveyed with text, not color alone.
