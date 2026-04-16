package com.instantmath.ai

import android.content.Context
import org.json.JSONObject
import java.io.BufferedWriter
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class HttpAiClient(private val context: Context) : AiClient {
    private val executor = Executors.newSingleThreadExecutor()

    override fun request(mode: AiMode, text: String, callback: (Result<List<String>>) -> Unit) {
        val endpoint = AiPrefs.getEndpoint(context).trim()
        if (endpoint.isBlank()) {
            callback(Result.failure(IllegalStateException("AI 未配置")))
            return
        }

        executor.execute {
            try {
                val url = URL(endpoint)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 2500
                    readTimeout = 2500
                    doInput = true
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }

                val body = JSONObject()
                    .put("mode", mode.name.lowercase())
                    .put("text", text)
                    .put("n", 3)

                BufferedWriter(OutputStreamWriter(conn.outputStream, Charsets.UTF_8)).use { w ->
                    w.write(body.toString())
                }

                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val respText = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val resp = JSONObject(respText)
                val candidates = mutableListOf<String>()

                if (resp.has("candidates")) {
                    val arr = resp.getJSONArray("candidates")
                    for (i in 0 until arr.length()) {
                        candidates.add(arr.getString(i))
                    }
                } else if (resp.has("choices")) {
                    val arr = resp.getJSONArray("choices")
                    for (i in 0 until arr.length()) {
                        val item = arr.get(i)
                        when (item) {
                            is JSONObject -> candidates.add(item.optString("text"))
                            else -> candidates.add(item.toString())
                        }
                    }
                } else if (resp.has("data")) {
                    val arr = resp.getJSONArray("data")
                    for (i in 0 until arr.length()) {
                        candidates.add(arr.getString(i))
                    }
                }

                callback(Result.success(candidates.filter { it.isNotBlank() }.take(3)))
            } catch (e: Exception) {
                callback(Result.failure(e))
            }
        }
    }
}
