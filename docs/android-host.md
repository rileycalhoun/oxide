---
title: Android host
layout: default
---

# Android host (Kotlin + narrow JNI/C bridge)

Oxide uses a thin Kotlin Android host for platform glue, paired with Blood's vendored C23
NativeActivity host and a small JNI bridge. Kotlin is never used for terminal/app logic.

## Files

- hosts/android/kotlin/.../MainActivity.kt — NativeActivity subclass: lifecycle/config callbacks,
  window theme/status-bar setup, WindowInsets listener (system bars, navigation bars, display
  cutout, IME), IME/InputConnection view, clipboard helpers, Back/key dispatch, a11y
  announcement, and a full-window overlay hosting the horizontally scrollable terminal
  accessory-key bar above the IME (Esc/Tab/Ctrl/Alt/arrows/navigation/symbols, latch/lock
  modifiers, repeat keys, 48dp targets).
- hosts/android/kotlin/.../TerminalInputView.kt — tiny non-drawing View hosting InputConnection,
  forwarding composing/commit/delete/key operations to native via JNI; supplies a non-null
  BaseInputConnection and accepts the host's DecorView IME request through
  checkInputConnectionProxy so InputMethodManager treats it as the served editor.
- hosts/android/android/host/oxide_jni_bridge.c — JNI array/string lifting and event injection into
  Blood's Android host ABI; no app logic.
- hosts/android/android/host/native_activity.c + siblings — vendored Blood v0.0.22 C23 Android
  host (surface/ANativeWindow lifetime, AInputQueue, Choreographer, Vulkan renderer/text atlas,
  fonts/images host hooks), with appended C helpers for the Kotlin JNI bridge. See
  hosts/android/VENDORED.md.
- hosts/android/ui_icons.h + other ui host ABI headers — vendored Blood v0.0.22 headers used by
  the C host.
- hosts/android/AndroidManifest.xml — uses Theme.Material.NoActionBar (never Fullscreen) so
  Android draws the native status bar; enables edge-to-edge layout explicitly in MainActivity.
- hosts/android/main.blood — Blood Android entry: exports blood_android_open/close/event/snapshot,
  routes into ui.android.Surface with oxide.app Runtime, pumps local PTY I/O, syncs config
  snapshots, exports ANativeActivity_onCreate shim and JNI wrapper symbols.

## Boundary

~~~text
Kotlin MainActivity / TerminalInputView
  │ lifecycle, insets, InputConnection, clipboard, a11y
  ▼ JNI bridge (oxide_jni_bridge.c -> oxide_android_inject_event)
Blood terminal.android entry (hosts/android/main.blood)
  │ oxide.app Runtime<TerminalApp, Msg>, ui.android.Surface
  ▼
Blood C23 NativeActivity host (vendored) -> Vulkan/ANativeWindow
~~~

- Surface/ANativeWindow ownership remains with Blood's NativeActivity host callbacks; Kotlin never
  touches raw surface pointers.
- Kotlin converts WindowInsets px values to dp and IME commits/preedit; C bridge validates active
  host slot and calls the Blood Android event ABI on the UI thread. The inset listener combines
  systemBars(), navigationBars/displayCutout() and IME insets (plus legacy displayCutout /
  systemWindowInsets on API 28-29), takes the per-side maximum, adds the 48dp accessory-bar
  reserve while the bar is visible, and refreshes from onResume/onWindowFocusChanged/global layout
  as well as the inset listener so initial delivery and IME hide transitions are not missed.
  Inset events update ui.android Surface insets and TerminalApp safe-area layout
  (top/bottom/left/right spacing), keeping the entire top toolbar and terminal below the safe
  drawing area in every orientation/cutout density.
- android_event requests the keyboard through the Blood protocol editor budget: 1024 bytes
  while the palette is open, 4096 for terminal input, and 0 for settings/overflow so the IME hides.
  Manual dismissal remains sticky in the host until a terminal tap/focus request.
- IME EV_PREEDIT/EV_COMMIT payloads become ui.Input.Preedit/ui.Input.Commit via
  HostEvent.ime_input before routing, so terminal and palette receive text without leaking
  between destinations. nativeInjectKey maps Android key codes to Blood host keys for IME
  deletion/Enter and the accessory bar (physical key encoding and modified keys stay in Blood).
- The accessory bar lives in a full-window FrameLayout overlay above the NativeActivity surface
  (and above other siblings), anchored with a bottom margin equal to the IME inset rather than a
  translation, and reserves its 48dp height in the bottom inset sent to Blood. It becomes visible
  as soon as the IME inset is non-zero, keeps IME focus on every key tap, collapses to a small
  Keys chip and remembers that preference. Kotlin never writes terminal bytes itself.
- Cell metrics are refreshed through TerminalApp.sync_metrics_handle on Android events. The
  monospace sample is measured at the same device-pixel size the Android text atlas rasterizes at
  and divided by display density, so cell width matches rendered glyph advance; new panes are
  seeded with current metrics and stale panes are resynced. This keeps cursor, text, selection,
  hit testing, wrapping and PTY dimensions on one grid.
- Back is intercepted by the Activity dispatch first: when the soft keyboard is visible (or IME
  accepts text), Kotlin hides it and consumes the Back down/up so one Back only dismisses the
  keyboard. Once the keyboard is hidden, the next Back goes to the C host input queue
  (Escape/overlay close policy). Manifest disables predictive back callback so Back still reaches
  Kotlin/native dispatch.
- Clipboard: terminal copy/selection effects and paste requests are synchronized between the
  runtime Host and Android ClipboardManager via the C/Kotlin JNI bridge; host-side tests verify the
  runtime Host write/paste handoff, and APK verification confirms the exported JNI symbols and dex
  methods exist.
- Accessibility basics: window decor content description and JNI-bridged announcements to the
  Kotlin decor view; full Android accessibility node projection is a known gap in the
  NativeActivity C host stub. Blood v0.0.22 also adds an optional Java BloodView/accessibility
  path, which this slice does not yet adopt.
- IME: the focus View supplies an InputConnection that forwards composing/preedit/commit/delete/key
  operations through the JNI bridge. The pipeline is covered by Blood headless tests through
  ui.Input.Commit/Preedit and prior physical-device tests confirmed basic terminal typing; the
  round-2 status-bar/cutout/accessory-bar/cursor-alignment changes compile and are headless-tested
  but still need physical-device verification.

## Build

The APK bundles classes.dex (Kotlin host + kotlin-stdlib) and lib/arm64-v8a/liboxide_terminal.so
(Blood cdylib + vendored host + pty.c). See [Building](building.html) for exact env variables and
the Blood CLI command.
