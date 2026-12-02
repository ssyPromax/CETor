package com.example.data

import android.content.Context

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getDeepSeekApiKey(): String = prefs.getString(KEY_DEEPSEEK_API_KEY, "")?.trim().orEmpty()

    fun setDeepSeekApiKey(apiKey: String) {
        prefs.edit().putString(KEY_DEEPSEEK_API_KEY, apiKey.trim()).apply()
    }

    fun getDeepSeekModel(): String =
        prefs.getString(KEY_DEEPSEEK_MODEL, DEFAULT_DEEPSEEK_MODEL)?.trim()
            ?.ifBlank { DEFAULT_DEEPSEEK_MODEL }
            ?: DEFAULT_DEEPSEEK_MODEL

    fun setDeepSeekModel(model: String) {
        prefs.edit().putString(KEY_DEEPSEEK_MODEL, model.trim().ifBlank { DEFAULT_DEEPSEEK_MODEL }).apply()
    }

    fun isAutoUpdateEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_UPDATE_ENABLED, true)

    fun setAutoUpdateEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_UPDATE_ENABLED, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "cetor_app_prefs"
        private const val KEY_DEEPSEEK_API_KEY = "deepseek_api_key"
        private const val KEY_DEEPSEEK_MODEL = "deepseek_model"
        private const val KEY_AUTO_UPDATE_ENABLED = "auto_update_enabled"
        const val DEFAULT_DEEPSEEK_MODEL = "deepseek-chat"
    }
}
