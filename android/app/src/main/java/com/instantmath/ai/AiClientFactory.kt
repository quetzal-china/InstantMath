package com.instantmath.ai

import android.content.Context

object AiClientFactory {
    fun create(context: Context): AiClient {
        val apiKey = AiPrefs.getDeepSeekApiKey(context).trim()
        return if (apiKey.isNotBlank()) {
            DeepSeekAiClient(context)
        } else {
            HttpAiClient(context)
        }
    }
}

