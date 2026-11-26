package com.example.storagewidget

import android.content.Context

enum class WidgetTheme {
    LIGHT,
    DARK;

    companion object {
        fun fromName(name: String?): WidgetTheme =
            entries.firstOrNull { it.name == name } ?: LIGHT
    }
}

object WidgetPrefs {
    private const val FILE = "widget_prefs"
    private const val KEY_THEME = "theme_"

    fun getTheme(context: Context, appWidgetId: Int): WidgetTheme {
        val name = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getString(KEY_THEME + appWidgetId, WidgetTheme.LIGHT.name)
        return WidgetTheme.fromName(name)
    }

    fun setTheme(context: Context, appWidgetId: Int, theme: WidgetTheme) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME + appWidgetId, theme.name)
            .apply()
    }

    fun remove(context: Context, appWidgetId: Int) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_THEME + appWidgetId)
            .apply()
    }
}
