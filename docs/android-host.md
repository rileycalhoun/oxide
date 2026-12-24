---
title: Android host
layout: default
---

# Android host (Kotlin + narrow JNI/C bridge)

Oxide uses a thin Kotlin Android host for platform glue, paired with Blood's vendored C23
NativeActivity host and a small JNI bridge. Kotlin is never used for terminal/app logic.

## Files

- hosts/android/kotlin/.../MainActivity.kt — NativeActivity subclass: lifecycle/config callbacks,
  WindowInsets listener, IME/InputConnection view, clipboard helpers, Back/key dispatch, a11y
  announcement, and the horizontally scrollable terminal accessory-key bar above the IME
  (Esc/Tab/Ctrl/Alt/arrows/navigation/symbols, latch/lock modifiers, repeat keys, 48dp targets).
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
- Kotlin converts WindowInsets dp values and IME commits/preedit; C bridge validates active host
  slot and calls the Blood Android event ABI on the UI thread. Inset events update ui.android
  Surface insets and TerminalApp safe-area layout (top/bottom/left/right spacing).
- android_event requests the keyboard through the Blood protocol editor budget: 1024 bytes
  while the palette is open, 4096 for terminal input, and 0 for settings/overflow so the IME hides.
  Manual dismissal remains sticky in the host until a terminal tap/focus request.
- IME EV_PREEDIT/EV_COMMIT payloads become ui.Input.Preedit/ui.Input.Commit via
  HostEvent.ime_input before routing, so terminal and palette receive text without leaking
  between destinations. nativeInjectKey maps Android key codes to Blood host keys for IME
  deletion/Enter and the accessory bar (physical key encoding and modified keys stay in Blood).
- The accessory bar is shown above the IME, translated by the IME inset, and reserves its 48dp
  height in the bottom inset sent to Blood; it collapses to a small Keys chip and remembers that
  preference. Kotlin never writes terminal bytes itself.
- Cell metrics are refreshed through TerminalApp.sync_metrics_handle on Android frames so font
  size, density and grid geometry stay consistent with the active Android font.
- Back is delivered by the C host input queue (Escape/Quit policy); Kotlin hides the IME on Back
  when the soft keyboard is accepting text. Manifest disables predictive back callback so Back
  still reaches native.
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
  ui.Input.Commit/Preedit; the latest Android wiring compiles and is packaged but still needs
  physical-device verification.

## Build

The APK bundles classes.dex (Kotlin host + kotlin-stdlib) and lib/arm64-v8a/liboxide_terminal.so
(Blood cdylib + vendored host + pty.c). See [Building](building.html) for exact env variables and
the Blood CLI command.
