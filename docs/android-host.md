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
  announcement, and a non-focusable attached panel window hosting the horizontally scrollable
  terminal accessory-key bar above the IME (Esc/Tab/Ctrl/Alt/arrows/navigation/symbols,
  latch/lock modifiers, repeat keys, 48dp targets).
- hosts/android/kotlin/.../TerminalInputView.kt — tiny non-drawing View hosting InputConnection,
  forwarding composing/commit/delete/key operations to native via JNI; supplies a non-null
  BaseInputConnection and accepts the host's DecorView IME request through
  checkInputConnectionProxy so InputMethodManager treats it as the served editor.
- hosts/android/android/host/oxide_jni_bridge.c — JNI array/string lifting and event injection into
  Blood's Android host ABI; no app logic.
- hosts/android/android/host/native_activity.c + siblings — vendored Blood v0.0.28 C23 Android
  host (surface/ANativeWindow lifetime, AInputQueue, Choreographer, Vulkan renderer/text atlas,
  fonts/images host hooks), with appended C helpers for the Kotlin JNI bridge. See
  hosts/android/VENDORED.md.
- hosts/android/ui_icons.h + other ui host ABI headers — vendored Blood v0.0.28 headers used by
  the C host.
- hosts/android/java/org/bloodlang/ui/ — vendored Blood v0.0.28 Java host classes (BloodView,
  BloodEditor, BloodAccessibility) for the BloodView embedding path; the Terrarium app builds
  on these, the terminal's NativeActivity host does not use them.
- hosts/android/terrarium/ — the Terrarium app's Android package (package terrarium.android):
  main.blood is the BloodView-mode entry (exports blood_android_open/close/event/snapshot plus
  blood_android_editor and JNI_OnLoad, pre-routes the native editor events to one entry-owned
  ui.android.Editor per editable value — the composer plus the sign-in and hire form fields,
  matched to the focused field by the app's published field ids; a composer edit becomes
  Msg.DraftChanged and a form edit becomes that field's own change message built by
  terrarium.editor_field_change — the editors carry the fields' keyboard actions (the
  email editor's Next tabs to the password field, the password and hire editors' Done
  hides the keyboard, and the host answers both itself), the hire editor carries the
  "Atlas" placeholder, and the password editor's flavour follows the app's
  password-visibility state so a shown password is served a plain-text editor —
  presents on tick via
  step/overlay/show, and reports REQ_BACK while the nav stack can pop), with its own
  byte-identical copy of the vendored C host (see VENDORED.md for why it cannot be shared).
  Its thin Kotlin host is hosts/android/kotlin/com/rileycalhoun/oxide/terrarium/MainActivity.kt
  (loads the library, hosts one BloodView edge-to-edge, and settles the system bars'
  appearance — light status-bar and navigation-bar icons on the app's near-black
  background, the status bar through BloodView's setter and the navigation bar on the
  window, since BloodView's appearance mask covers the status bar only; no app logic),
  and its manifest is
  hosts/android/AndroidManifestTerrarium.xml (package com.rileycalhoun.terrarium; predictive
  back stays enabled, unlike the terminal manifest).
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
  reserve only while the bar is expanded, and refreshes from
  onResume/onWindowFocusChanged/global layout as well as the inset listener so initial delivery
  and IME hide transitions are not missed.
  Inset events update ui.android Surface insets and TerminalApp safe-area layout
  (top/bottom/left/right spacing), keeping the entire top toolbar and terminal below the safe
  drawing area in every orientation/cutout density.
- android_event requests the keyboard through the Blood protocol editor budget: 1024 bytes
  while the palette is open, 4096 for terminal input, and 0 for settings/overflow so the IME hides.
  Manual dismissal remains sticky in the host until a terminal tap/focus request.
- IME EV_PREEDIT/EV_COMMIT payloads become ui.Input.Preedit/ui.Input.Commit via
  HostEvent.ime_input before routing, so terminal and palette receive text without leaking
  between destinations. IME finishComposingText commits any composing text through the same
  commit path. nativeInjectKey maps Android key codes to Blood host keys for IME deletion/Enter,
  comma/period/star keys, and the accessory bar (physical key encoding and modified keys stay in
  Blood).
- NativeActivity takes over the Activity window surface for native rendering, so views added to
  its decor never composite above the terminal. The accessory bar therefore lives in its own
  non-focusable TYPE_APPLICATION_PANEL window attached to the Activity token, positioned with
  bottom gravity at y = IME inset (and safe-side padding), and reserves its 48dp height in the
  bottom inset sent to Blood while expanded. It is added when the IME inset becomes non-zero,
  moved with IME transitions, keeps IME focus on every key tap, is removed on IME hide/stop/destroy,
  and collapses to a small Keys chip (the panel width shrinks to its content and the 48dp bottom
  reserve applies only while expanded); it remembers that preference. Kotlin never writes
  terminal bytes itself.
- Inset and tick events invalidate the scene and present immediately in hosts/android/main.blood;
  host-requested ticks clear before dispatch and redraw after PTY polling, so IME/cutout inset
  changes reposition bottom-anchored sheets and asynchronous shell output renders without
  waiting for another input event.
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
  runtime Host and Android ClipboardManager via the C/Kotlin JNI bridge. The clipboard bridge
  length-queries the Kotlin clipboard bytes and reads the full clipboard (no 16 KiB truncation),
  and the C bridge validates UI-thread affinity for the clipboard helpers. Host-side tests verify
  the runtime Host write/paste handoff, and APK verification confirms the exported JNI symbols and
  dex methods exist.
- Config snapshots: blood_android_snapshot produces a 21-byte snapshot (magic, dark/light theme,
  font size, scrollback, toggles). On open the snapshot is validated and the ui.android.Surface
  theme is derived from the validated config rather than raw snapshot bytes; Android does not read
  the OXIDE_CONFIG/terminal.conf config file yet.
- Accessibility basics: window decor content description and JNI-bridged announcements to the
  Kotlin decor view; full Android accessibility node projection is a known gap in the
  NativeActivity C host stub. Blood v0.0.28's Java BloodView/accessibility path (with the
  native editor overlay) is vendored under hosts/android/java/, and the Terrarium app
  adopts it: its APK (build-android-terrarium) compiles those classes in and its entry
  forwards runtime announcements to the host queue; the terminal slice still does not
  adopt it.
- IME: the focus View supplies an InputConnection that forwards composing/preedit/commit/delete/key
  operations through the JNI bridge. The pipeline is covered by Blood headless tests through
  ui.Input.Commit/Preedit; prior physical-device tests confirmed basic terminal typing. The
  round-2 status-bar/cutout inset, panel-hosted accessory bar, cursor/cell alignment, session
  selector, Back ordering and bottom-anchored sheet behavior were additionally verified at
  Android runtime on an x86_64 Android 15 ATD emulator using a temporary x86_64 test build from
  the same sources (the arm64 debug APK still needs a physical-device smoke test; ATD omits
  SystemUI, so its status bar was exercised through WindowInsets/display-cutout emulation).

## Build

The APK bundles classes.dex (Kotlin host + kotlin-stdlib) and lib/arm64-v8a/liboxide_terminal.so
(Blood cdylib + vendored host + pty.c). See [Building](building.html) for exact env variables and
the Blood CLI command. The vendored C host and headers are the Blood v0.0.28 copies
documented in hosts/android/VENDORED.md.
