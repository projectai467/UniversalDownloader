# Design

<!-- impeccable:design-schema 1 -->

## World

A calm, high-contrast utility surface that reads as a native Android app translated to the browser. It inherits the palette and component roles from `android/core/designsystem`, so the web client and the APK look like the same product. No illustration, no marketing chrome: the media inspection mechanism is the content.

## Color

Restrained strategy. Neutral blue-gray fields carry the page; one blue accent does the work of action and selection.

| Role | Light | Dark |
| --- | --- | --- |
| Background | `#f7f9fc` | `#0f1724` |
| Surface | `#ffffff` | `#182332` |
| Surface 2 (inputs, table head) | `#eff3f8` | `#273447` |
| Outline | `#dce4ef` | `#3a485b` |
| Text | `#182332` | `#e3e9f2` |
| Text secondary | `#526176` | `#b8c5d6` |
| Primary | `#2149c0` | `#a9c7ff` |
| Primary container | `#dde9ff` | `#16347d` |
| Success | `#1e7a46` | `#7ee0a8` |
| Error | `#ba1a1a` | `#ffb4ab` |

Primary was darkened from `#356ae6` to `#2149c0` because the original failed WCAG AA (3.9:1) on the primary container.

## Typography

System UI stack only — the same register a native utility screen uses. Display `clamp(26px, 5vw, 34px)` at `-0.02em`; body 16–17px; section labels 14px uppercase at `0.08em` tracking; mono only for URLs and endpoint values.

## Shape and Elevation

- Cards: 16px radius, 1px outline, two-layer soft shadow.
- Controls: 12px radius; buttons and pills fully rounded.
- Inputs use surface-2 fill with a 1px strong outline; focus adds a 3px primary halo.

## Components

- **Nav** — persistent rail at ≥700px, fixed bottom bar below. Active item = primary text on primary-container fill.
- **URL card** — label, inline icon input, clear button, Paste + Inspect actions.
- **Preview card** — thumbnail, title, platform, validity pill, key/value list, capability pills, formats table, Download + Save actions, scope note.
- **List item** — icon tile, title/sub, trailing mini actions.
- **Empty state** — dashed border, centered icon and copy.
- **Skeleton** — shimmering blocks for the loading state.
- **Switch** — 52×30 pill with a translating knob.
- **Pills** — valid/success, error, and muted variants.

## States

Idle, loading (skeleton), error (red container card plus retry), preview, and empty lists are all first-class. Capabilities the backend reports as unavailable are shown as muted pills rather than hidden, so the boundary is visible.

## Motion

One shimmer for loading and 60–180ms transitions on hover, active, and switch. Everything collapses under `prefers-reduced-motion`.

## Accessibility

Visible focus rings on every control, `aria-current` on the active nav item, `aria-checked` on the switch, `role="status"` with `aria-live="polite"` on the status line, and status conveyed by text plus color.

## Constraints

Served same-origin from the Express backend. Helmet's `upgrade-insecure-requests` is disabled outside production, because development runs over plain HTTP on the LAN and the directive would silently break every stylesheet and script.
