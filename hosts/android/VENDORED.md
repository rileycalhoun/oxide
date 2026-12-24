# Vendored Blood Android host (platform glue only)

The following files are copied from Blood v0.0.22
(https://github.com/anomalyco/blood, commit 0d07ddcf89721ce27cff19f8a346029fc0f28937,
MIT licensed; see NOTICE), as directed by pkg/ui/android/README.md:

- android/AndroidApp.h and android/host/* except oxide_jni_bridge.c, entry_shim.c, and pty.c
  (including v0.0.22's font_assets.h, image_store.h, view_jni.inc, updated shaders/tests)
- ui_host_abi.h, ui_host_abi_gen.h, ui_clips.h, ui_icons.h, mac/ui_types.h

Local platform-glue additions:

- android/host/native_activity.c appends exported C helpers used by the Kotlin JNI bridge:
  oxide_android_active_handle, oxide_android_now_ns, oxide_android_inject_event, and
  oxide_android_clipboard_write/read. They look up the active Android host slot, forward events
  into the existing Blood Android event ABI, and call the Kotlin host's clipboard helper methods
  over JNI; no app/terminal logic is added.
- android/host/oxide_jni_bridge.c is Oxide's minimal JNI array/string lifting for IME preedit and
  commit (Apache-2.0).
- android/host/entry_shim.c is copied from the Blood Android starter app as a thin forwarder so
  the vendored host can compile under the renamed symbol and Blood's exported
  ANativeActivity_onCreate entry point invokes it.
- android/host/pty.c is copied from Blood's pkg/pty package because Blood 0.0.22 does not link
  dependency C sources for --target android-arm64; the local package manifest lists it explicitly.
