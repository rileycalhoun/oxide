// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Riley Calhoun
/* Minimal JNI helpers for the Kotlin Android host.
 * Kotlin InputConnection/IME and accessibility glue call exported Blood wrappers in main.blood,
 * which forward here for JNI array/string lifting and Java framework calls. No app/terminal logic.
 */
#include <jni.h>
#include <stdint.h>
#include <stddef.h>
#include "AndroidApp.h"

uint64_t oxide_android_active_handle(void);
uint64_t oxide_android_now_ns(void);
uint32_t oxide_android_inject_event(
    uint64_t handle, uint32_t kind, uint32_t mods, int32_t a, int32_t b, uint64_t now_ns,
    const uint8_t *text, size_t text_len);


void oxide_jni_ime_commit(uint64_t env_raw, uint64_t thiz_raw, uint64_t arr_raw, uint8_t composed) {
    (void)thiz_raw;
    JNIEnv *env = (JNIEnv *)(uintptr_t)env_raw;
    jbyteArray arr = (jbyteArray)(uintptr_t)arr_raw;
    if (env == NULL || arr == NULL) return;
    uint64_t h = oxide_android_active_handle();
    if (h == 0uLL) return;
    jsize len = (*env)->GetArrayLength(env, arr);
    jbyte *bytes = (*env)->GetByteArrayElements(env, arr, NULL);
    if (bytes == NULL) return;
    uint64_t now = oxide_android_now_ns();
    (void)oxide_android_inject_event(
        h, BLOOD_ANDROID_EV_COMMIT, composed ? 1u : 0u, 1, 0, now,
        (const uint8_t *)bytes, (size_t)len);
    (*env)->ReleaseByteArrayElements(env, arr, bytes, JNI_ABORT);
}

void oxide_jni_ime_preedit(uint64_t env_raw, uint64_t thiz_raw, uint64_t arr_raw, int32_t start, int32_t end) {
    (void)thiz_raw;
    JNIEnv *env = (JNIEnv *)(uintptr_t)env_raw;
    jbyteArray arr = (jbyteArray)(uintptr_t)arr_raw;
    if (env == NULL) return;
    uint64_t h = oxide_android_active_handle();
    if (h == 0uLL) return;
    uint64_t now = oxide_android_now_ns();
    if (arr == NULL) {
        (void)oxide_android_inject_event(h, BLOOD_ANDROID_EV_PREEDIT, 0u, start, end, now, NULL, 0u);
        return;
    }
    jsize len = (*env)->GetArrayLength(env, arr);
    jbyte *bytes = (*env)->GetByteArrayElements(env, arr, NULL);
    if (bytes == NULL) return;
    (void)oxide_android_inject_event(
        h, BLOOD_ANDROID_EV_PREEDIT, len > 0 ? 9u : 0u, start, end, now,
        (const uint8_t *)bytes, (size_t)len);
    (*env)->ReleaseByteArrayElements(env, arr, bytes, JNI_ABORT);
}

void oxide_jni_a11y_announce(uint64_t env_raw, uint64_t thiz_raw, uint64_t text_raw) {
    JNIEnv *env = (JNIEnv *)(uintptr_t)env_raw;
    jobject thiz = (jobject)(uintptr_t)thiz_raw;
    jstring text = (jstring)(uintptr_t)text_raw;
    if (env == NULL || thiz == NULL || text == NULL) return;
    jclass cls = (*env)->GetObjectClass(env, thiz);
    if (cls == NULL) return;
    jmethodID mid = (*env)->GetMethodID(env, cls, "hostAnnounceText", "(Ljava/lang/String;)V");
    if (mid != NULL) {
        (*env)->CallVoidMethod(env, thiz, mid, text);
    }
    if ((*env)->ExceptionCheck(env)) {
        (*env)->ExceptionClear(env);
    }
    (*env)->DeleteLocalRef(env, cls);
}
