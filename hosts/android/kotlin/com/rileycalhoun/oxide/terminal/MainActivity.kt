// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Riley Calhoun
package com.rileycalhoun.oxide.terminal

import android.app.NativeActivity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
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
    private var accessoryBar: LinearLayout? = null
    private var accessoryScroll: HorizontalScrollView? = null
    private var accessoryToggle: TextView? = null
    private var ctrlKey: TextView? = null
    private var altKey: TextView? = null
    private var ctrlLatch = false
    private var ctrlLocked = false
    private var altLatch = false
    private var altLocked = false
    private var accessoryCollapsed = false
    private var accessoryVisible = false
    private var swallowBackUp = false

    companion object {
        init {
            System.loadLibrary("oxide_terminal")
        }
    }

    private external fun nativeInsets(left: Int, top: Int, right: Int, bottom: Int)
    private external fun nativeImeCommit(text: ByteArray, composed: Boolean)
    private external fun nativeImePreedit(text: ByteArray?, cursorStart: Int, cursorEnd: Int)
    private external fun nativeA11yAnnounce(text: String)
    private external fun nativeInjectKey(keyCode: Int, mods: Int, down: Boolean)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        @Suppress("DEPRECATION")
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        }
        val decor = window.decorView
        decor.contentDescription = "Oxide terminal"
        decor.setOnApplyWindowInsetsListener { _, insets ->
            applySystemInsets(insets)
            insets
        }
        if (decor is ViewGroup) {
            val iv = TerminalInputView(this)
            val lp = ViewGroup.LayoutParams(1, 1)
            decor.addView(iv, lp)
            inputView = iv
            buildAccessoryBar()
        }
        decor.viewTreeObserver.addOnGlobalLayoutListener { refreshInsets() }
        decor.requestApplyInsets()
        decor.post { refreshInsets() }
    }

    private fun refreshInsets() {
        val root = window?.decorView ?: return
        val insets = root.rootWindowInsets ?: return
        applySystemInsets(insets)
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
        window.decorView.post { refreshInsets() }
        nativeA11yAnnounce("Oxide Terminal ready")
    }

    override fun onStop() {
        removeAccessoryWindow()
        super.onStop()
    }

    override fun onDestroy() {
        removeAccessoryWindow()
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            requestKeyboard()
            refreshInsets()
        }
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        window.decorView.requestApplyInsets()
        refreshInsets()
    }

    internal fun imeCommit(text: ByteArray, composed: Boolean) = nativeImeCommit(text, composed)
    internal fun imePreedit(text: ByteArray?, start: Int, end: Int) = nativeImePreedit(text, start, end)

    internal fun uiModsFromMeta(metaState: Int): Int {
        var mods = 0
        if ((metaState and KeyEvent.META_CTRL_ON) != 0) mods = mods or 1
        if ((metaState and KeyEvent.META_SHIFT_ON) != 0) mods = mods or 2
        if ((metaState and KeyEvent.META_ALT_ON) != 0) mods = mods or 4
        if ((metaState and KeyEvent.META_META_ON) != 0) mods = mods or 8
        return mods
    }

    internal fun injectImeKeyEvent(event: KeyEvent) {
        nativeInjectKey(event.keyCode, uiModsFromMeta(event.metaState), event.action == KeyEvent.ACTION_DOWN)
    }

    internal fun injectImeKeyTap(keyCode: Int, metaState: Int = 0) {
        val mods = uiModsFromMeta(metaState)
        nativeInjectKey(keyCode, mods, true)
        nativeInjectKey(keyCode, mods, false)
    }

    internal fun injectAccessoryKeyTap(keyCode: Int, mods: Int) {
        nativeInjectKey(keyCode, mods, true)
        nativeInjectKey(keyCode, mods, false)
    }

    internal fun injectAccessoryText(text: String) {
        imeCommit(text.toByteArray(StandardCharsets.UTF_8), false)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun windowManager(): WindowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

    // NativeActivity takes the Activity window surface for native rendering, so views added to
    // its decor never composite over the terminal. Host the key bar in an attached panel window.
    private fun addAccessoryWindow(imeBottomPx: Int) {
        val bar = accessoryBar ?: return
        val token = window?.decorView?.windowToken ?: return
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            dp(48),
            WindowManager.LayoutParams.TYPE_APPLICATION_PANEL,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            this.token = token
            gravity = Gravity.BOTTOM or Gravity.START
            x = 0
            y = imeBottomPx
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING or
                WindowManager.LayoutParams.SOFT_INPUT_STATE_UNCHANGED
            layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        try {
            windowManager().addView(bar, lp)
            accessoryVisible = true
        } catch (_: RuntimeException) {
            accessoryVisible = false
        }
    }

    private fun removeAccessoryWindow() {
        if (!accessoryVisible) return
        val bar = accessoryBar ?: return
        accessoryVisible = false
        try {
            windowManager().removeViewImmediate(bar)
        } catch (_: RuntimeException) {
        }
    }

    private fun updateAccessoryBar(imeBottomPx: Int, safeLeftPx: Int, safeRightPx: Int) {
        val bar = accessoryBar ?: return
        val show = imeBottomPx > 0
        if (show && !accessoryVisible) {
            addAccessoryWindow(imeBottomPx)
        } else if (!show && accessoryVisible) {
            removeAccessoryWindow()
        }
        if (!accessoryVisible) return
        val lp = bar.layoutParams as? WindowManager.LayoutParams
        if (lp != null) {
            // Collapsed chip: toggle button (54dp + 4dp margins) plus bar padding and safe side insets.
            val wantWidth = if (accessoryCollapsed) dp(66) + safeLeftPx + safeRightPx else WindowManager.LayoutParams.MATCH_PARENT
            var changed = false
            if (lp.y != imeBottomPx) {
                lp.y = imeBottomPx
                changed = true
            }
            if (lp.width != wantWidth) {
                lp.width = wantWidth
                changed = true
            }
            if (changed) {
                try {
                    windowManager().updateViewLayout(bar, lp)
                } catch (_: RuntimeException) {
                }
            }
        }
        val padL = dp(4) + safeLeftPx
        val padR = dp(4) + safeRightPx
        if (bar.paddingLeft != padL || bar.paddingRight != padR) {
            bar.setPadding(padL, bar.paddingTop, padR, bar.paddingBottom)
        }
    }

    private fun applySystemInsets(insets: WindowInsets) {
        val d = resources.displayMetrics.density.takeIf { it > 0.01f } ?: 1.0f
        val cutL: Int
        val cutT: Int
        val cutR: Int
        val cutB: Int
        val leftPx: Int
        val topPx: Int
        val rightPx: Int
        val baseBottomPx: Int
        val imePx: Int
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cut = insets.getInsets(WindowInsets.Type.displayCutout())
            cutL = cut.left
            cutT = cut.top
            cutR = cut.right
            cutB = cut.bottom
            val bars = insets.getInsets(WindowInsets.Type.systemBars())
            val ime = insets.getInsets(WindowInsets.Type.ime())
            imePx = ime.bottom
            leftPx = maxOf(bars.left, cutL, ime.left)
            topPx = maxOf(bars.top, cutT, ime.top)
            rightPx = maxOf(bars.right, cutR, ime.right)
            baseBottomPx = maxOf(bars.bottom, cutB, imePx)
        } else {
            @Suppress("DEPRECATION")
            val cut = insets.displayCutout
            cutL = cut?.safeInsetLeft ?: 0
            cutT = cut?.safeInsetTop ?: 0
            cutR = cut?.safeInsetRight ?: 0
            cutB = cut?.safeInsetBottom ?: 0
            @Suppress("DEPRECATION")
            val rawBottom = insets.systemWindowInsetBottom
            @Suppress("DEPRECATION")
            val stableBottom = maxOf(insets.stableInsetBottom, cutB)
            imePx = if (rawBottom > stableBottom) rawBottom else 0
            @Suppress("DEPRECATION")
            leftPx = maxOf(insets.systemWindowInsetLeft, cutL)
            @Suppress("DEPRECATION")
            topPx = maxOf(insets.systemWindowInsetTop, cutT)
            @Suppress("DEPRECATION")
            rightPx = maxOf(insets.systemWindowInsetRight, cutR)
            baseBottomPx = maxOf(rawBottom, cutB)
        }
        updateAccessoryBar(imePx, leftPx, rightPx)
        val reserve = if (accessoryVisible && !accessoryCollapsed) dp(48) else 0
        fun toDp(px: Int): Int = Math.round(px / d)
        nativeInsets(
            toDp(leftPx),
            toDp(topPx),
            toDp(rightPx),
            toDp(baseBottomPx + reserve),
        )
    }

    private fun keyBackground(active: Boolean): GradientDrawable {
        val bg = GradientDrawable()
        bg.setColor(if (active) Color.rgb(47, 129, 247) else Color.rgb(35, 43, 54))
        bg.cornerRadius = dp(8).toFloat()
        bg.setStroke(dp(1), if (active) Color.rgb(130, 177, 255) else Color.rgb(67, 79, 92))
        return bg
    }

    private fun makeKey(label: String, description: String): TextView {
        val v = TextView(this)
        v.text = label
        v.contentDescription = description
        v.textSize = 13f
        v.typeface = Typeface.MONOSPACE
        v.setTextColor(Color.rgb(230, 237, 243))
        v.gravity = Gravity.CENTER
        v.includeFontPadding = false
        v.setSingleLine(true)
        v.minWidth = dp(48)
        v.minHeight = dp(48)
        v.setPadding(dp(8), 0, dp(8), 0)
        v.isFocusable = false
        v.isFocusableInTouchMode = false
        v.isClickable = true
        v.background = keyBackground(false)
        return v
    }

    private fun bindKey(view: TextView, repeat: Boolean, action: () -> Unit) {
        if (!repeat) {
            view.setOnClickListener {
                action()
                inputView?.requestFocus()
            }
            return
        }
        var pending: Runnable? = null
        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.isPressed = true
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    action()
                    if (repeat) {
                        val runnable = object : Runnable {
                            override fun run() {
                                action()
                                v.postDelayed(this, 60)
                            }
                        }
                        pending = runnable
                        v.postDelayed(runnable, 360)
                    }
                    inputView?.requestFocus()
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    pending?.let { v.removeCallbacks(it) }
                    pending = null
                    if (event.actionMasked == MotionEvent.ACTION_UP) inputView?.requestFocus()
                    true
                }
                else -> false
            }
        }
    }

    private fun currentMods(): Int {
        var mods = 0
        if (ctrlLatch || ctrlLocked) mods = mods or 1
        if (altLatch || altLocked) mods = mods or 4
        return mods
    }

    private fun refreshModifiers() {
        val ctrlActive = ctrlLatch || ctrlLocked
        val altActive = altLatch || altLocked
        ctrlKey?.apply {
            text = if (ctrlLocked) "Ctrl*" else "Ctrl"
            background = keyBackground(ctrlActive)
        }
        altKey?.apply {
            text = if (altLocked) "Alt*" else "Alt"
            background = keyBackground(altActive)
        }
    }

    private fun consumeMods() {
        if (!ctrlLocked) ctrlLatch = false
        if (!altLocked) altLatch = false
        refreshModifiers()
    }

    private fun performKey(code: Int) {
        injectAccessoryKeyTap(code, currentMods())
        consumeMods()
    }

    private fun performSymbol(text: String, baseCode: Int) {
        val mods = currentMods()
        if ((mods and 5) == 0) injectAccessoryText(text) else injectAccessoryKeyTap(baseCode, mods)
        consumeMods()
    }

    private fun addKey(keys: LinearLayout, label: String, desc: String, code: Int, repeat: Boolean = false): TextView {
        val b = makeKey(label, desc)
        bindKey(b, repeat) { performKey(code) }
        keys.addView(b, LinearLayout.LayoutParams(dp(48), LinearLayout.LayoutParams.MATCH_PARENT).apply {
            setMargins(dp(2), 0, dp(2), 0)
        })
        return b
    }

    private fun addSymbol(keys: LinearLayout, label: String, desc: String, baseCode: Int) {
        val b = makeKey(label, desc)
        bindKey(b, false) { performSymbol(label, baseCode) }
        keys.addView(b, LinearLayout.LayoutParams(dp(48), LinearLayout.LayoutParams.MATCH_PARENT).apply {
            setMargins(dp(2), 0, dp(2), 0)
        })
    }

    private fun addModifier(keys: LinearLayout, ctrl: Boolean) {
        val b = makeKey(if (ctrl) "Ctrl" else "Alt", if (ctrl) "Control modifier" else "Alt modifier")
        b.setOnClickListener {
            if (ctrl) {
                if (ctrlLocked) { ctrlLocked = false; ctrlLatch = false } else { ctrlLatch = !ctrlLatch }
            } else {
                if (altLocked) { altLocked = false; altLatch = false } else { altLatch = !altLatch }
            }
            refreshModifiers()
            inputView?.requestFocus()
        }
        b.setOnLongClickListener {
            if (ctrl) { ctrlLocked = !ctrlLocked; ctrlLatch = ctrlLocked }
            else { altLocked = !altLocked; altLatch = altLocked }
            refreshModifiers()
            inputView?.requestFocus()
            true
        }
        if (ctrl) ctrlKey = b else altKey = b
        keys.addView(b, LinearLayout.LayoutParams(dp(54), LinearLayout.LayoutParams.MATCH_PARENT).apply {
            setMargins(dp(2), 0, dp(2), 0)
        })
    }

    private fun applyAccessoryCollapsed() {
        accessoryScroll?.visibility = if (accessoryCollapsed) View.GONE else View.VISIBLE
        accessoryToggle?.text = if (accessoryCollapsed) "Keys" else "Hide"
    }

    private fun buildAccessoryBar() {
        val prefs = getSharedPreferences("oxide_host", Context.MODE_PRIVATE)
        accessoryCollapsed = prefs.getBoolean("keys_collapsed", false)
        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.gravity = Gravity.CENTER_VERTICAL
        bar.setBackgroundColor(Color.rgb(22, 27, 34))
        bar.elevation = dp(6).toFloat()
        bar.setPadding(dp(4), 0, dp(4), 0)
        bar.isFocusable = false
        bar.isFocusableInTouchMode = false
        bar.descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
        bar.isClickable = true
        bar.setOnClickListener { inputView?.requestFocus() }

        val toggle = makeKey("Hide", "Toggle terminal accessory keys")
        toggle.textSize = 12f
        toggle.setOnClickListener {
            accessoryCollapsed = !accessoryCollapsed
            applyAccessoryCollapsed()
            prefs.edit().putBoolean("keys_collapsed", accessoryCollapsed).apply()
            refreshInsets()
            inputView?.requestFocus()
        }
        bar.addView(toggle, LinearLayout.LayoutParams(dp(54), LinearLayout.LayoutParams.MATCH_PARENT).apply {
            setMargins(dp(2), 0, dp(2), 0)
        })
        accessoryToggle = toggle

        val scroll = HorizontalScrollView(this)
        scroll.isHorizontalScrollBarEnabled = false
        scroll.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
        val keys = LinearLayout(this)
        keys.orientation = LinearLayout.HORIZONTAL
        keys.gravity = Gravity.CENTER_VERTICAL
        scroll.addView(keys, ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT))
        bar.addView(scroll)
        accessoryScroll = scroll

        addKey(keys, "Esc", "Escape", KeyEvent.KEYCODE_ESCAPE)
        addKey(keys, "Tab", "Tab", KeyEvent.KEYCODE_TAB)
        addModifier(keys, true)
        addModifier(keys, false)
        addKey(keys, "←", "Left", KeyEvent.KEYCODE_DPAD_LEFT, true)
        addKey(keys, "↓", "Down", KeyEvent.KEYCODE_DPAD_DOWN, true)
        addKey(keys, "↑", "Up", KeyEvent.KEYCODE_DPAD_UP, true)
        addKey(keys, "→", "Right", KeyEvent.KEYCODE_DPAD_RIGHT, true)
        val cKey = addKey(keys, "C", "Control C", KeyEvent.KEYCODE_C)
        bindKey(cKey, false) {
            injectAccessoryKeyTap(KeyEvent.KEYCODE_C, currentMods() or 1)
            consumeMods()
        }
        val dKey = addKey(keys, "D", "Control D", KeyEvent.KEYCODE_D)
        bindKey(dKey, false) {
            injectAccessoryKeyTap(KeyEvent.KEYCODE_D, currentMods() or 1)
            consumeMods()
        }
        addKey(keys, "Home", "Home", KeyEvent.KEYCODE_MOVE_HOME)
        addKey(keys, "End", "End", KeyEvent.KEYCODE_MOVE_END)
        addKey(keys, "PgUp", "Page up", KeyEvent.KEYCODE_PAGE_UP)
        addKey(keys, "PgDn", "Page down", KeyEvent.KEYCODE_PAGE_DOWN)
        addKey(keys, "Ins", "Insert", KeyEvent.KEYCODE_INSERT)
        addKey(keys, "Del", "Delete", KeyEvent.KEYCODE_FORWARD_DEL, true)
        addSymbol(keys, "/", "Slash", KeyEvent.KEYCODE_SLASH)
        addSymbol(keys, "\\", "Backslash", KeyEvent.KEYCODE_BACKSLASH)
        addSymbol(keys, "|", "Pipe", KeyEvent.KEYCODE_BACKSLASH)
        addSymbol(keys, "-", "Hyphen", KeyEvent.KEYCODE_MINUS)
        addSymbol(keys, "_", "Underscore", KeyEvent.KEYCODE_MINUS)
        addSymbol(keys, "~", "Tilde", KeyEvent.KEYCODE_GRAVE)
        addSymbol(keys, "$", "Dollar", KeyEvent.KEYCODE_5)
        addSymbol(keys, "&", "Ampersand", KeyEvent.KEYCODE_7)
        addSymbol(keys, "`", "Backtick", KeyEvent.KEYCODE_GRAVE)

        accessoryBar = bar
        applyAccessoryCollapsed()
        refreshModifiers()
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
        if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
                // Back dismisses the soft keyboard before it becomes an Escape/Back to Blood.
                if (accessoryVisible || imm.isAcceptingText) {
                    imm.hideSoftInputFromWindow(window.decorView.windowToken, 0)
                    swallowBackUp = true
                    return true
                }
            } else if (event.action == KeyEvent.ACTION_UP && swallowBackUp) {
                swallowBackUp = false
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }
}
