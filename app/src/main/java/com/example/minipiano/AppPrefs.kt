package com.example.minipiano

import android.content.Context

object AppPrefs {

    private const val NAME = "minipiano_prefs"
    private const val KEY_TIMBRE = "timbre"
    private const val KEY_THEME = "theme"
    private const val KEY_DARK = "dark"
    private const val KEY_LABELS = "labels"
    private const val KEY_VIBRATION = "vibration"
    private const val KEY_VOLUME = "volume"

    const val TIMBRE_PIANO = 0
    const val TIMBRE_ORGAN = 1
    const val TIMBRE_SYNTH = 2

    private fun prefs(context: Context) =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun getTimbre(context: Context): Int = prefs(context).getInt(KEY_TIMBRE, TIMBRE_PIANO)
    fun setTimbre(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_TIMBRE, value).apply()

    fun getSoundRes(context: Context): Int = when (getTimbre(context)) {
        TIMBRE_ORGAN -> R.raw.organ_c
        TIMBRE_SYNTH -> R.raw.synth_c
        else -> R.raw.piano_c
    }

    fun getTheme(context: Context): Int = prefs(context).getInt(KEY_THEME, 0)
    fun setTheme(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_THEME, value).apply()

    fun isDark(context: Context): Boolean = prefs(context).getBoolean(KEY_DARK, false)
    fun setDark(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_DARK, value).apply()

    fun isLabels(context: Context): Boolean = prefs(context).getBoolean(KEY_LABELS, true)
    fun setLabels(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_LABELS, value).apply()

    fun isVibration(context: Context): Boolean = prefs(context).getBoolean(KEY_VIBRATION, true)
    fun setVibration(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_VIBRATION, value).apply()

    fun getVolume(context: Context): Int = prefs(context).getInt(KEY_VOLUME, 70)
    fun setVolume(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_VOLUME, value).apply()

    fun reset(context: Context) {
        prefs(context).edit().clear().apply()
    }

    fun timbreNameRes(timbre: Int): Int = when (timbre) {
        TIMBRE_ORGAN -> R.string.timbre_organ
        TIMBRE_SYNTH -> R.string.timbre_synth
        else -> R.string.timbre_piano
    }
}