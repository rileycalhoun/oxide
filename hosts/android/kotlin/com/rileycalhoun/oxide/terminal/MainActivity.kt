// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Riley Calhoun
package com.rileycalhoun.oxide.terminal

import android.app.NativeActivity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputConnectionWrapper
import java.nio.charset.StandardCharsets

/**
 * Thin Kotlin Android host for Oxide Terminal.
 *
 * Blood's vendored C23 NativeActivity host owns the ANativeWindow surface, GPU rendering, and
 * hardware input queue. Kotlin owns the Android framework glue that is easiest and safest through
 * managed APIs: Activity lifecycle/config, WindowInsets, a tiny transparent focus View supplying
 * InputConnection/IME composition, clipboard, Back/key dispatch, and accessibility announcements.
 * No app state or terminal logic lives here; every event crosses the narrow JNI bridge into Blood.
 */
class MainActivity : NativeActivity() {
    private var inputView: TerminalInputView? = null

    companion object {
        init {
            System.loadLibrary("oxide_terminal")
        }
    }

    private external fun nativeInsets(left: Int, top: Int, right: Int, bottom: Int)
    private external fun nativeImeCommit(text: ByteArray, composed: Boolean)
    private external fun nativeImePreedit(text: ByteArray?, cursorStart: Int, cursorEnd: Int)
    private external fun nativeA11yAnnounce(text: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        val decor = window.decorView
        decor.contentDescription = "Oxide terminal"
        decor.setOnApplyWindowInsetsListener { _, insets ->
            forwardInsets(insets)
            insets
        }
        if (decor is ViewGroup) {
            val iv = TerminalInputView(this)
            val lp = ViewGroup.LayoutParams(1, 1)
            decor.addView(iv, lp)
            inputView = iv
        }
        decor.requestApplyInsets()
    }

    private fun requestKeyboard() {
        val view = inputView ?: return
        view.requestFocus()
        view.post {
            val target = inputView ?: return@post
            if (!target.isFocused || !window.decorView.hasWindowFocus()) return@post
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.showSoftInput(target, 0)
        }
    }

    override fun onResume() {
        super.onResume()
        requestKeyboard()
        window.decorView.requestApplyInsets()
        nativeA11yAnnounce("Oxide Terminal ready")
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) requestKeyboard()
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        window.decorView.requestApplyInsets()
    }

    internal fun imeCommit(text: ByteArray, composed: Boolean) = nativeImeCommit(text, composed)
    internal fun imePreedit(text: ByteArray?, start: Int, end: Int) = nativeImePreedit(text, start, end)

    private fun forwardInsets(insets: WindowInsets) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
            val d = resources.displayMetrics.density
            nativeInsets(
                (bars.left / d).toInt(),
                (bars.top / d).toInt(),
                (bars.right / d).toInt(),
                (bars.bottom / d).toInt(),
            )
        } else {
            @Suppress("DEPRECATION")
            val d = resources.displayMetrics.density
            nativeInsets(
                (insets.systemWindowInsetLeft / d).toInt(),
                (insets.systemWindowInsetTop / d).toInt(),
                (insets.systemWindowInsetRight / d).toInt(),
                (insets.systemWindowInsetBottom / d).toInt(),
            )
        }
    }

    internal fun sendKey(event: KeyEvent): Boolean = super.dispatchKeyEvent(event)

    /** Called from the JNI/C bridge to surface an accessibility announcement through the decor view. */
    fun hostAnnounceText(text: String) {
        window.decorView.announceForAccessibility(text)
    }

    /** Called from Blood's C bridge over JNI to place UTF-8 terminal selection text on Android clipboard. */
    fun hostWriteClipboardBytes(bytes: ByteArray) {
        val text = String(bytes, StandardCharsets.UTF_8)
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Oxide Terminal", text))
    }

    /** Called from Blood's C bridge over JNI when the terminal requests a paste. */
    fun hostReadClipboardBytes(): ByteArray {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = cm.primaryClip ?: return ByteArray(0)
        if (clip.itemCount == 0) return ByteArray(0)
        return clip.getItemAt(0).coerceToText(this).toString().toByteArray(StandardCharsets.UTF_8)
    }

    /** Kotlin-side clipboard helpers for platform integrations/tests; delegate to the same host methods. */
    fun copyToClipboard(text: String) = hostWriteClipboardBytes(text.toByteArray(StandardCharsets.UTF_8))

    fun readClipboard(): String = String(hostReadClipboardBytes(), StandardCharsets.UTF_8)

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_DOWN) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            // Native C host receives Back as Escape first; it hides the keyboard through requests.
            if (imm.isAcceptingText) {
                imm.hideSoftInputFromWindow(window.decorView.windowToken, 0)
            }
        }
        return super.dispatchKeyEvent(event)
    }
}
