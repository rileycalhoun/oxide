# Vendored Blood Android host (platform glue only)

The following files are copied from Blood v0.0.28
(https://github.com/anomalyco/blood, commit c3b7430d145ebedb7248e0b92a86780d14c8c211,
MIT licensed; see NOTICE), as directed by pkg/ui/android/README.md:

- android/AndroidApp.h and android/host/* except oxide_jni_bridge.c, entry_shim.c, and pty.c
  (including v0.0.28's a11y_announce.h, font_assets.h, image_store.h, view_jni.inc,
  card shaders and shaders_card_spv.h, the full test_stubs/ set, and updated shaders/tests)
- ui_host_abi.h, ui_host_abi_gen.h, ui_clips.h, ui_icons.h, ui_ime.h, mac/ui_types.h
- java/org/bloodlang/ui/BloodView.java, BloodEditor.java, and BloodAccessibility.java
  (upstream's BloodView host classes; the Terrarium app compiles them into its APK —
  see the terrarium package note below — and the terminal's NativeActivity host does
  not use them)

Upstream's pkg/ui/android/tests/EditorPosition.java is not vendored; it is a fixture for
Blood's own Java tests, not part of the host.

The Terrarium app package (hosts/android/terrarium/) carries a second copy of the
vendored C host — android/ plus ui_host_abi.h, ui_host_abi_gen.h, ui_clips.h,
ui_icons.h, ui_ime.h, and mac/ui_types.h, byte-identical to the copy above — because
Blood compiles only a package's own regular files (c_sources may not leave the
package, enter a nested package's tree, or be symlinks), so two app packages cannot
share one vendored tree. The copy is byte-identical, including the appended
terminal-glue helpers in native_activity.c (inert in the Terrarium build: nothing
calls them there), and its package compiles the host in View mode
(-DBLOOD_ANDROID_VIEW, no bootstrap_android.c). A host update re-vendors both
copies and re-verifies both.

Local platform-glue additions:

- android/host/native_activity.c is the v0.0.28 upstream file with the appended exported
  C helpers below re-applied verbatim at the end of the file (the v0.0.28 ABI kept every
  symbol and signature they use: g_host_slots/g_slot_mu, blood_android_mono_ns,
  blood_android_pin/unpin, blood_android_dispatch_pinned, and the blood_android_jni_*
  helpers, so no adaptation was needed):
  oxide_android_active_handle, oxide_android_now_ns, oxide_android_inject_event, and
  oxide_android_clipboard_write/read. They look up the active Android host slot, forward events
  into the existing Blood Android event ABI, and call the Kotlin host's clipboard helper methods
  over JNI; no app/terminal logic is added.
- android/host/oxide_jni_bridge.c is Oxide's minimal JNI array/string lifting for IME preedit and
  commit (Apache-2.0).
- android/host/entry_shim.c is copied from the Blood Android starter app as a thin forwarder so
  the vendored host can compile under the renamed symbol and Blood's exported
  ANativeActivity_onCreate entry point invokes it.
- android/host/pty.c is copied from Blood v0.0.28's pkg/pty package because Blood does not link
  dependency C sources for --target android-arm64; the local package manifest lists it explicitly.
  (Refreshed with this update: v0.0.28's pty spawn entry takes an added env-unset list.)
