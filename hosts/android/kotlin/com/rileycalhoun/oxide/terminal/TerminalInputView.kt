// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Riley Calhoun
package com.rileycalhoun.oxide.terminal

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputConnectionWrapper
import java.nio.charset.StandardCharsets

/** Tiny non-drawing View whose only job is hosting an InputConnection for soft keyboards/IMEs. */
class TerminalInputView(context: Context) : View(context) {
    init {
        isFocusable = true
        isFocusableInTouchMode = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onCheckIsTextEditor(): Boolean = true

    // The native host requests the IME on the DecorView; treat that request as coming from
    // our focused editor View so InputMethodManager accepts it as served.
    override fun checkInputConnectionProxy(view: View?): Boolean = true

    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection {
        val activity = context as? MainActivity
        outAttrs.inputType = EditorInfo.TYPE_CLASS_TEXT or
            EditorInfo.TYPE_TEXT_FLAG_NO_SUGGESTIONS or EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE
        outAttrs.imeOptions = EditorInfo.IME_ACTION_NONE or EditorInfo.IME_FLAG_NO_ENTER_ACTION
        val base = super.onCreateInputConnection(outAttrs) ?: BaseInputConnection(this, false)
        return TerminalInputConnection(activity, base)
    }

    private class TerminalInputConnection(
        private val activity: MainActivity?,
        base: InputConnection?,
    ) : InputConnectionWrapper(base, true) {
        private var lastComposing: String = ""

        override fun getHandler(): Handler = Handler(Looper.getMainLooper())

        override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean {
            val a = activity ?: return false
            val s = (text ?: "").toString()
            // Multi-line IMEs may commit the Enter key as a newline; route it through the
            // keyboard encoder so palette activation and terminal Enter handling both match.
            if (s == "\n" || s == "\r") {
                lastComposing = ""
                a.injectImeKeyTap(KeyEvent.KEYCODE_ENTER)
                return true
            }
            val bytes = s.toByteArray(StandardCharsets.UTF_8)
            val wasComposing = lastComposing.isNotEmpty()
            lastComposing = ""
            a.imeCommit(bytes, wasComposing)
            return true
        }

        override fun setComposingText(text: CharSequence?, newCursorPosition: Int): Boolean {
            val a = activity ?: return false
            val s = (text ?: "").toString()
            lastComposing = s
            val bytes = s.toByteArray(StandardCharsets.UTF_8)
            a.imePreedit(bytes, bytes.size, bytes.size)
            return true
        }

        override fun finishComposingText(): Boolean {
            val a = activity ?: return false
            val composing = lastComposing
            if (composing.isNotEmpty()) {
                a.imeCommit(composing.toByteArray(StandardCharsets.UTF_8), true)
            }
            lastComposing = ""
            a.imePreedit(null, 0, 0)
            return true
        }

        override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean {
            val a = activity ?: return false
            if (beforeLength > 0) {
                for (i in 0 until beforeLength) a.injectImeKeyTap(KeyEvent.KEYCODE_DEL)
                return true
            }
            if (afterLength > 0) {
                for (i in 0 until afterLength) a.injectImeKeyTap(KeyEvent.KEYCODE_FORWARD_DEL)
                return true
            }
            return super.deleteSurroundingText(beforeLength, afterLength)
        }

        override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean {
            return deleteSurroundingText(beforeLength, afterLength)
        }

        override fun performEditorAction(editorAction: Int): Boolean {
            val a = activity ?: return false
            a.injectImeKeyTap(KeyEvent.KEYCODE_ENTER)
            return true
        }

        override fun sendKeyEvent(event: KeyEvent?): Boolean {
            val a = activity
            if (event != null && a != null) {
                a.injectImeKeyEvent(event)
                return true
            }
            return super.sendKeyEvent(event)
        }
    }
}
