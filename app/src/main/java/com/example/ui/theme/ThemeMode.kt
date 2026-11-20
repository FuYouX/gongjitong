package com.example.ui.theme

import android.content.Context

enum class ThemeMode(val label: String) {
    SYSTEM("跟随系统"),
    LIGHT("白天"),
    DARK("黑夜");

    companion object {
        private const val PREFS_NAME = "gongjitong_appearance_prefs"
        private const val KEY_THEME_MODE = "theme_mode"

        fun load(context: Context): ThemeMode {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_THEME_MODE, SYSTEM.name)
            return entries.firstOrNull { it.name == raw } ?: SYSTEM
        }

        fun save(context: Context, mode: ThemeMode) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_THEME_MODE, mode.name)
                .apply()
        }
    }
}
