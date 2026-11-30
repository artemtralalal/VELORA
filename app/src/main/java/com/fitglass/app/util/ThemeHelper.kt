package com.fitglass.app.util

import android.app.Activity
import com.fitglass.app.R

object ThemeHelper {
    fun apply(activity: Activity, theme: String) {
        val res = when (theme) {
            "dark_orange" -> R.style.Theme_FitGlass_DarkOrange
            "light" -> R.style.Theme_FitGlass_Light
            "dark" -> R.style.Theme_FitGlass_Dark
            else -> R.style.Theme_FitGlass_Orange
        }
        activity.setTheme(res)
    }

    fun isLight(theme: String) = theme == "light"
}
