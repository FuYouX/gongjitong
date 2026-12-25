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

/**
 * Visual theme style, independent from light/dark [ThemeMode].
 * DEEP_SEA is inherently dark and takes priority over [ThemeMode];
 * the other styles follow the light/dark mode. Default: GLASS.
 */
enum class AppThemeStyle(val label: String, val description: String) {
    CYAN("青蓝高密度", "青蓝渐变 · 纯数据"),
    DEEP_SEA("深海夜蓝", "深色 · 青蓝发光"),
    GLASS("玻璃拟态", "毛玻璃 · 渐变底"),
    MONO("极简黑白", "黑白灰 · 克制");

    companion object {
        private const val PREFS_NAME = "gongjitong_appearance_prefs"
        private const val KEY_THEME_STYLE = "theme_style"

        fun load(context: Context): AppThemeStyle {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_THEME_STYLE, GLASS.name)
            return entries.firstOrNull { it.name == raw } ?: GLASS
        }

        fun save(context: Context, style: AppThemeStyle) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_THEME_STYLE, style.name)
                .apply()
        }
    }
}
