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
  announcement.
- hosts/android/kotlin/.../TerminalInputView.kt — tiny non-drawing View hosting InputConnection,
  forwarding composing/commit/delete/key operations to native via JNI.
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
- Surface.requests ORs REQ_WANTS_KEYBOARD so the soft keyboard can appear for terminal input; the
  Kotlin focus View provides InputConnection commit/preedit/delete/key routing.
- Kotlin InputConnection sends IME commit/preedit to the Blood runtime; deletion/key events are
  forwarded as key events so the terminal handles terminal semantics.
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
  operations through the JNI bridge; soft keyboard is requested with REQ_WANTS_KEYBOARD. These
  paths compile and are packaged in the APK but remain unverified on a physical arm64 device.

## Build

The APK bundles classes.dex (Kotlin host + kotlin-stdlib) and lib/arm64-v8a/liboxide_terminal.so
(Blood cdylib + vendored host + pty.c). See [Building](building.html) for exact env variables and
the Blood CLI command.
