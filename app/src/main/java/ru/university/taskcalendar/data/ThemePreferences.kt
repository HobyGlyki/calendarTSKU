package ru.university.taskcalendar.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

class ThemePreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getNightMode(): Int = prefs.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

    fun setNightMode(mode: Int) {
        prefs.edit().putInt(KEY_NIGHT_MODE, mode).apply()
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun applySavedTheme() {
        AppCompatDelegate.setDefaultNightMode(getNightMode())
    }

    companion object {
        private const val PREFS_NAME = "task_calendar_prefs"
        private const val KEY_NIGHT_MODE = "key_night_mode"
    }
}
