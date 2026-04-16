package com.instantmath.ai

interface AiClient {
    fun request(mode: AiMode, text: String, callback: (Result<List<String>>) -> Unit)
}

