// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Riley Calhoun
package com.rileycalhoun.oxide.terrarium

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import org.bloodlang.ui.BloodView

/**
 * Thin Kotlin Android host for the Terrarium app.
 *
 * Blood's vendored [BloodView] (org.bloodlang.ui) owns the surface, input,
 * insets, IME/native-editor and accessibility glue; this Activity only
 * loads the app's Blood library, hosts one edge-to-edge BloodView with a
 * stable id (so Android restores its snapshot across recreation), and sets
 * the window soft-input behaviour. No app state, layout or logic lives
 * here: the Blood entry in hosts/android/terrarium owns all of it.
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
        view.setDarkStatusBarIcons(true)
        setContentView(view)
    }
}
