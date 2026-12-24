// Compatibility shim: exposes the C host entry through a Blood @export so
// compilers predating Android cdylib entrypoint export (#840) still publish
// ANativeActivity_onCreate in .dynsym. native_activity.c is compiled with
// -DANativeActivity_onCreate=blood_android_host_on_create.
#include <android/native_activity.h>
#include <stddef.h>
#include <stdint.h>

void blood_android_host_on_create(
    ANativeActivity *activity, void *saved_state, size_t saved_state_size);

void blood_android_entry_on_create(
    uint64_t activity,
    uint64_t saved_state,
    uint64_t saved_state_size) {
    blood_android_host_on_create(
        (ANativeActivity *)(uintptr_t)activity,
        (void *)(uintptr_t)saved_state,
        (size_t)saved_state_size);
}
