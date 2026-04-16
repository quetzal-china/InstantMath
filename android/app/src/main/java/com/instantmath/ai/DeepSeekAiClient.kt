package com.instantmath.ai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedWriter
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class DeepSeekAiClient(private val context: Context) : AiClient {
    private val executor = Executors.newSingleThreadExecutor()

    override fun request(mode: AiMode, text: String, callback: (Result<List<String>>) -> Unit) {
        val apiKey = AiPrefs.getDeepSeekApiKey(context).trim()
        if (apiKey.isBlank()) {
            callback(Result.failure(IllegalStateException("DeepSeek API Key 未配置")))
            return
        }

        val model = AiPrefs.getDeepSeekModel(context).trim().ifBlank { "deepseek-chat" }

        executor.execute {
            try {
                val url = URL("https://api.deepseek.com/chat/completions")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 2500
                    readTimeout = 2500
                    doInput = true
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    setRequestProperty("Authorization", "Bearer $apiKey")
                }

                val systemPrompt = buildSystemPrompt(mode)
                val userPrompt = buildUserPrompt(mode, text)

                val body = JSONObject()
                    .put("model", model)
                    .put(
                        "messages",
                        JSONArray()
                            .put(JSONObject().put("role", "system").put("content", systemPrompt))
                            .put(JSONObject().put("role", "user").put("content", userPrompt))
                    )
                    .put("stream", false)
                    .put("temperature", 0.3)

                BufferedWriter(OutputStreamWriter(conn.outputStream, Charsets.UTF_8)).use { w ->
                    w.write(body.toString())
                }

                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val respText = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val resp = JSONObject(respText)

                val content = resp
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .optString("content", "")

                val candidates = DeepSeekParser.parseCandidates(content).take(3)
                if (candidates.isEmpty()) {
                    callback(Result.failure(IllegalStateException("DeepSeek 未返回可用候选")))
                } else {
                    callback(Result.success(candidates))
                }
            } catch (e: Exception) {
                callback(Result.failure(e))
            }
        }
    }

    private fun buildSystemPrompt(mode: AiMode): String {
        return when (mode) {
            AiMode.COMPLETE -> {
                "你是一个中文提问补全器。用户给出一个包含少量 ASCII 数学表达式的中文疑问草稿。你的任务是生成 3 条“可直接追加在原句末尾”的短补全，使问题更完整、更易让 AI 回答。输出必须是严格 JSON：{\"candidates\":[\"...\",\"...\",\"...\"]}。禁止输出 Markdown、解释或多余文本。"
            }
            AiMode.REWRITE -> {
                "你是一个中文提问改写器。用户给出一个包含少量 ASCII 数学表达式的中文疑问草稿。你的任务是生成 3 条“完整问题句”的改写版本，使表述更清晰、更利于 AI 回答，同时保持原意。输出必须是严格 JSON：{\"candidates\":[\"...\",\"...\",\"...\"]}。禁止输出 Markdown、解释或多余文本。"
            }
        }
    }

    private fun buildUserPrompt(mode: AiMode, text: String): String {
        val header = when (mode) {
            AiMode.COMPLETE -> "请补全（追加型）"
            AiMode.REWRITE -> "请改写（替换型）"
        }
        return "$header：\n$text"
    }
}
