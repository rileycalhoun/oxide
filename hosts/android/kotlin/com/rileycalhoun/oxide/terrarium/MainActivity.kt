// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Riley Calhoun
package com.rileycalhoun.oxide.terrarium

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsetsController
import android.view.WindowManager
import org.bloodlang.ui.BloodView

/**
 * Thin Kotlin Android host for the Terrarium app.
 *
 * Blood's vendored [BloodView] (org.bloodlang.ui) owns the surface, input,
 * insets, IME/native-editor and accessibility glue; this Activity only
 * loads the app's Blood library, hosts one edge-to-edge BloodView with a
 * stable id (so Android restores its snapshot across recreation), sets
 * the window soft-input behaviour, and settles the system bars'
 * appearance (light icons on the app's near-black background). No app
 * state, layout or logic lives here: the Blood entry in
 * hosts/android/terrarium owns all of it.
 */
class MainActivity : Activity() {
    companion object {
        init {
            System.loadLibrary("oxide_terrarium")
        }

        /** Stable view id for snapshot restore; the hex reads "BLOOD". */
        private const val BLOOD_VIEW_ID = 0xB100D
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        }
        val view = BloodView(this)
        view.id = BLOOD_VIEW_ID
        // The app paints a near-black background, so both system bars
        // present light icons: dark glyphs would be nearly invisible.
        // BloodView's setter owns the status-bar appearance (it
        // reapplies it on window focus changes) and its mask covers
        // only the status bar, so the navigation bar's appearance is
        // settled here on the window alongside it.
        view.setDarkStatusBarIcons(false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.setSystemBarsAppearance(
                0,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
            )
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                window.decorView.systemUiVisibility and
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv() and
                    View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
        }
        setContentView(view)
    }
}
