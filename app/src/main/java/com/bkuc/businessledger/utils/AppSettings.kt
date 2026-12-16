package com.bkuc.businessledger.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object AppSettings {

    private const val FILE = "settings"
    private const val KEY_DARK = "dark"
    private const val KEY_NAME = "business_name"

    private fun prefs(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun isDark(c: Context) = prefs(c).getBoolean(
        KEY_DARK,
        c.getSharedPreferences("setting", Context.MODE_PRIVATE).getBoolean(KEY_DARK, false)
    )

    fun setDark(c: Context, value: Boolean) {
        prefs(c).edit().putBoolean(KEY_DARK, value).apply()
        c.getSharedPreferences("setting", Context.MODE_PRIVATE).edit().remove(KEY_DARK).apply()
    }

    fun businessName(c: Context): String =
        prefs(c).getString(KEY_NAME, "City Mart") ?: "City Mart"

    fun applyTheme(c: Context) {
        AppCompatDelegate.setDefaultNightMode(
            if (isDark(c)) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    fun applyEnglishOnly() {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty || locales[0]?.language != "en") {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
        }
    }

    fun setBusinessName(c: Context, name: String) =
        prefs(c).edit().putString(KEY_NAME, name).apply()
}
