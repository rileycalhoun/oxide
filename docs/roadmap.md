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
| 1 — Terminal slice 1 | oxide.app runtime, oxide.test harness, terminal app, Kotlin Android host, Blood build/package CLI | Implemented; Android runtime verified on x86_64 emulator; physical-device/arm64 smoke remains |
| 2 — Platform hosts | Android device/emulator CI and full IME/a11y/surface polish; macOS signing/notarization; iOS/Windows/Linux/Web hosts | Planned |
| 3 — Services & kit | oxide.kit, oxide.theme, oxide.nav, oxide.platform contracts and component breadth | In progress: oxide.theme, oxide.button, oxide.field, oxide.dialog, oxide.appbar, oxide.badge, oxide.list, oxide.agentrow, oxide.msglist, oxide.streamtext, oxide.activity, oxide.statusline, oxide.voicebutton, and oxide.composer landed 2026-12-30, plus the oxide.app announce host effect; remaining kit components and oxide.nav are being built for the Terrarium app |
| 4 — Dev tools | Expanded oxide CLI (new/dev/snap), release packaging automation | Planned |
| 5 — Public release | Stable contracts, release process, license/NOTICE review | Planned |

## Slice 1 verified on this host

- blood check on packages, terminal app, Android Blood entry, and Blood tool
- blood test apps/terminal: full deterministic terminal test suite passing headlessly
- Android APK built and signed at build/android/oxide-terminal-debug.apk (arm64-v8a, API 28+)
- Android cdylib exports ANativeActivity_onCreate, Blood android ABI entries, and Kotlin JNI hooks
- Android 15 x86_64 ATD emulator runtime check of a temporary x86_64 test build from the same
  sources (software TCG): cutout/IME insets and toolbar safe area; attached-panel accessory bar
  above the IME with 48dp keys, collapse and horizontal scrolling; shell input, arrow insertion,
  deletion and cursor/cell alignment; two-tab session selector cycling; palette and More sheet
  bottom anchoring with keyboard shown/hidden; Back hides the keyboard first, repositions open
  sheets, then closes the overlay.

## Remaining verification / gaps

- The built APK is debug-signed and arm64-v8a; release signing/non-debuggable manifest and
  physical-device/arm64 smoke verification remain. Android
  runtime verification used a temporary x86_64 test build on an AOSP ATD image, which omits
  SystemUI, so native status-bar icons were not drawn; safe-area/status-bar inset handling was
  exercised through WindowInsets and display-cutout emulation instead.
- Android emulator CI on KVM-enabled runners and physical-device coverage remain planned; software
  TCG boot works here but is slow and not suitable as a CI performance gate.
- Pinch-to-zoom, draggable selection handles, long-press contextual menus and recently-used
  palette ordering are not implemented yet.
- macOS .app packaging cannot run on Linux (needs macOS/AppKit/Metal host toolchain); the Blood CLI
  command and Info.plist bundle layout are implemented for execution on macOS.
- Pinned Blood v0.0.23 package blockers/upstream notes (and the still-v0.0.22 vendored Android
  host files) are listed in [Terminal slice 1](terminal.html) and [Building](building.html).

## Not planned for slice 1

- oxide.kit/navigation systems beyond the Terrarium-driven build-out, SSH/remote transport, Windows/Linux/iOS/Web hosts.
- Rebuilding Blood's renderer, text, layout, terminal core, or native hosts.
