---
title: Roadmap
layout: default
---

# Roadmap

Oxide is private pre-alpha. Slice 1 delivers a working terminal path over Blood's terminal stack
for Android and macOS.

| Phase | Scope | State |
| --- | --- | --- |
| 0 — Foundations | Workspace/package layout, pinned Blood revision, docs, facade, headless test skeleton | Complete |
| 1 — Terminal slice 1 | oxide.app runtime, oxide.test harness, terminal app, Kotlin Android host, Blood build/package CLI | Implemented; device/emulator runtime verification remains |
| 2 — Platform hosts | Android device/emulator CI and full IME/a11y/surface polish; macOS signing/notarization; iOS/Windows/Linux/Web hosts | Planned |
| 3 — Services & kit | oxide.kit, oxide.theme, oxide.nav, oxide.platform contracts and component breadth | Planned (out of scope for slice 1) |
| 4 — Dev tools | Expanded oxide CLI (new/dev/snap), release packaging automation | Planned |
| 5 — Public release | Stable contracts, release process, license/NOTICE review | Planned |

## Slice 1 verified on this host

- blood check on packages, terminal app, Android Blood entry, and Blood tool
- blood test apps/terminal: 18 deterministic tests passing headlessly
- Android APK built and signed at build/android/oxide-terminal-debug.apk (arm64-v8a, API 28+)
- Android cdylib exports ANativeActivity_onCreate, Blood android ABI entries, and Kotlin JNI hooks

## Remaining verification / gaps

- Earlier builds were launched on a physical Android 16 device (startup, tab bar, shell prompt,
  basic terminal typing). The round-2 status-bar/cutout inset handling, accessory-key bar overlay,
  cursor/cell-width measurement, session selector and bottom-anchored sheets are compiled and
  covered by Blood headless tests but still need physical-device verification.
- Android emulator boot under software TCG in this environment is not available for interactive
  verification; emulator/device CI remains planned.
- Pinch-to-zoom, draggable selection handles, long-press contextual menus and recently-used
  palette ordering are not implemented yet.
- macOS .app packaging cannot run on Linux (needs macOS/AppKit/Metal host toolchain); the Blood CLI
  command and Info.plist bundle layout are implemented for execution on macOS.
- Pinned Blood v0.0.22 package blockers and upstream notes are listed in
  [Terminal slice 1](terminal.html) and [Building](building.html).

## Not planned for slice 1

- oxide.kit/theme/navigation systems, SSH/remote transport, Windows/Linux/iOS/Web hosts.
- Rebuilding Blood's renderer, text, layout, terminal core, or native hosts.
