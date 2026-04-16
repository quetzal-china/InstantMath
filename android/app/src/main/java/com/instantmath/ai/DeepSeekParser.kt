package com.instantmath.ai

import org.json.JSONObject

object DeepSeekParser {
    fun parseCandidates(content: String): List<String> {
        val trimmed = content.trim()
        if (trimmed.isBlank()) return emptyList()

        val json = extractJsonObject(trimmed)
        if (json != null) {
            val candidates = json.optJSONArray("candidates")
            if (candidates != null) {
                val out = ArrayList<String>(candidates.length())
                for (i in 0 until candidates.length()) {
                    val s = candidates.optString(i).trim()
                    if (s.isNotBlank()) out.add(s)
                }
                if (out.isNotEmpty()) return out
            }
        }

        return trimmed
            .split("\n")
            .map { it.trim().trimStart('-', '*', '•') }
            .filter { it.isNotBlank() }
            .take(3)
    }

    private fun extractJsonObject(text: String): JSONObject? {
        return try {
            JSONObject(text)
        } catch (_: Exception) {
            val start = text.indexOf('{')
            val end = text.lastIndexOf('}')
            if (start == -1 || end == -1 || end <= start) return null
            val slice = text.substring(start, end + 1)
            try {
                JSONObject(slice)
            } catch (_: Exception) {
                null
            }
        }
    }
}

