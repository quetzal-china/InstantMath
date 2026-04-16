package com.instantmath.ai

import android.content.Context

object AiPrefs {
    fun getEndpoint(context: Context): String {
        return context.getSharedPreferences("instantmath_ai", Context.MODE_PRIVATE)
            .getString("endpoint", "") ?: ""
    }

    fun setEndpoint(context: Context, endpoint: String) {
        context.getSharedPreferences("instantmath_ai", Context.MODE_PRIVATE)
            .edit()
            .putString("endpoint", endpoint)
            .apply()
    }

    fun getDeepSeekApiKey(context: Context): String {
        return context.getSharedPreferences("instantmath_ai", Context.MODE_PRIVATE)
            .getString("deepseek_api_key", "") ?: ""
    }

    fun setDeepSeekApiKey(context: Context, apiKey: String) {
        context.getSharedPreferences("instantmath_ai", Context.MODE_PRIVATE)
            .edit()
            .putString("deepseek_api_key", apiKey)
            .apply()
    }

    fun getDeepSeekModel(context: Context): String {
        return context.getSharedPreferences("instantmath_ai", Context.MODE_PRIVATE)
            .getString("deepseek_model", "deepseek-chat") ?: "deepseek-chat"
    }

    fun setDeepSeekModel(context: Context, model: String) {
        context.getSharedPreferences("instantmath_ai", Context.MODE_PRIVATE)
            .edit()
            .putString("deepseek_model", model)
            .apply()
    }
}
