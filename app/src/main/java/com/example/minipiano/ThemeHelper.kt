package com.example.minipiano

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.Button

object ThemeHelper {

    private val PRIMARY = intArrayOf(
        Color.parseColor("#7F77DD"), Color.parseColor("#378ADD"),
        Color.parseColor("#1D9E75"), Color.parseColor("#D85A30")
    )
    private val DARK = intArrayOf(
        Color.parseColor("#534AB7"), Color.parseColor("#185FA5"),
        Color.parseColor("#0F6E56"), Color.parseColor("#993C1D")
    )
    private val LIGHT_DAY = intArrayOf(
        Color.parseColor("#EEEDFE"), Color.parseColor("#E6F1FB"),
        Color.parseColor("#E1F5EE"), Color.parseColor("#FAECE7")
    )
    private val LIGHT_NIGHT = intArrayOf(
        Color.parseColor("#3C3489"), Color.parseColor("#0C447C"),
        Color.parseColor("#085041"), Color.parseColor("#712B13")
    )

    fun primaryOf(index: Int): Int = PRIMARY[index]
    fun primary(c: Context): Int = PRIMARY[AppPrefs.getTheme(c)]
    fun dark(c: Context): Int = DARK[AppPrefs.getTheme(c)]

    fun light(c: Context): Int {
        val i = AppPrefs.getTheme(c)
        return if (isNight(c)) LIGHT_NIGHT[i] else LIGHT_DAY[i]
    }

    fun accent(c: Context): Int = if (isNight(c)) primary(c) else dark(c)

    fun isNight(c: Context): Boolean =
        (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES

    fun dp(c: Context, value: Int): Int =
        (value * c.resources.displayMetrics.density).toInt()

    // цвет статус-бара и шапки (у шапки должен быть id header)
    fun applyBars(activity: Activity) {
        activity.window.statusBarColor = dark(activity)
        activity.findViewById<View>(R.id.header)?.setBackgroundColor(primary(activity))
    }

    fun styleFilled(button: View) {
        (button.background?.mutate() as? GradientDrawable)?.setColor(dark(button.context))
    }

    fun styleOutline(button: Button) {
        val c = button.context
        (button.background?.mutate() as? GradientDrawable)?.setStroke(dp(c, 1), primary(c))
        button.setTextColor(accent(c))
    }
}