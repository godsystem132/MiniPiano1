package com.example.minipiano

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class MiniPianoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(
            if (AppPrefs.isDark(this)) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}