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
}

