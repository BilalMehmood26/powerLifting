package com.buzzware.powerliftingacademy.utils

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    private const val PREF_NAME = "power_lifting_pref"
    private const val KEY_LANGUAGE = "app_language"

    fun setLocale(context: Context, languageCode: String): Context {
        saveLanguagePreference(context, languageCode)

        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        UserSession.userLanguage = languageCode
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)

        return context.createConfigurationContext(config)
    }

    fun loadLocale(context: Context): Context {
        val lang = getSavedLanguage(context) ?: "en"
        UserSession.userLanguage = lang
        return setLocale(context, lang)
    }

    private fun saveLanguagePreference(context: Context, languageCode: String) {
        val prefs: SharedPreferences =
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply()
    }

    private fun getSavedLanguage(context: Context): String? {
        val prefs: SharedPreferences =
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANGUAGE, null)
    }
}