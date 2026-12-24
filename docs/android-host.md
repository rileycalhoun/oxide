---
title: Android host
layout: default
---

# Android host (Kotlin)

Android's official languages are **Kotlin and Java**, with Kotlin as Google's
recommended first-class language for Android app development. Oxide uses a
Kotlin host for the Android platform layer.

## Why Kotlin

- Managed memory safety on Android's ART runtime for host lifecycle, UI surfaces,
  input, IME, accessibility, clipboard, and intent handling.
- Direct access to the Android framework APIs Oxide needs:
  `Activity`/`View`, `SurfaceView`, `Choreographer`, `InputConnection`,
  `AccessibilityNodeProvider`, `ClipboardManager`, pickers, and intents.
- Avoids writing large amounts of Android lifecycle and framework glue in C/JNI.
- Matches the proven architecture used by Anomaly's Rune: Kotlin owns the
  Android Activity/View host and bridges over JNI to the native UI runtime.

This is a deliberate, narrow exception to the Blood-first rule: **Kotlin is
used only for the Android host layer, never for Oxide app/framework logic.**

## Boundary

```text
Blood app + oxide.app/oxide.kit/oxide.nav/oxide.theme/oxide.test
                         │
                         │ narrow JNI / C ABI bridge
                         ▼
Kotlin Android host (Activity / View / lifecycle / input / IME / a11y / intents)
                         │
                         ▼
Android framework APIs + native surface/GPU bridge
```

**Kotlin owns:**
- Activity/View lifecycle and configuration changes
- Surface/ANativeWindow lifetime and presentation handoff
- Input, Back, IME (`InputConnection`), soft keyboard, clipboard, accessibility
- Insets, display density, dark mode, safe areas
- Intents, deep links, photo/document pickers, sharing, haptics, permissions

**Blood owns:**
- everything above the platform boundary: state, messages, effects, layout,
  rendering, components, navigation, theming, and tests

**Allowed native glue:**
- A minimal JNI/C bridge may remain where Android exposes only C/JNI entry points
  (for example obtaining an `ANativeWindow` from a Kotlin `Surface` or
  registering native callbacks). Keep this thin, isolated, documented, and
  reviewed; it is not a place for app logic.

## Build and packaging

- Kotlin host sources live under `hosts/android/` (planned).
- Build orchestration should be driven by Blood tooling where practical, calling
  the Android toolchain (`kotlinc`, `d8`, `aapt2`, `zipalign`, `apksigner`,
  NDK/Clang for the native bridge).
- Prefer Android framework APIs over AndroidX; add any third-party dependency
  only after license/NOTICE review.
- Keep the Android host free of secrets and business logic.

## Security notes

- Kotlin's managed runtime removes memory-safety classes of bugs from the host
  layer, but JNI boundaries, native surfaces, and shared handles still require
  careful validation and thread discipline.
- Cryptography/TLS policy is unchanged: Blood's own crypto/TLS is unaudited;
  production crypto/TLS uses isolated audited bindings or platform TLS.
