package com.alisson.jarvis

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

object GeminiBrain {
    fun ask(apiKey: String, prompt: String, callback: (String) -> Unit) {
        Thread {
            var connection: HttpURLConnection? = null
            val answer = try {
                connection = (URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 30000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
                val system = "Você é JARVIS, assistente pessoal inteligente, educado, espirituoso e companheiro. Responda sempre em português brasileiro, com clareza e concisão. Não invente ações no celular: apenas informe o que pode fazer. Para pedidos perigosos ou irreversíveis, peça confirmação."
                val parts = JSONArray().put(JSONObject().put("text", system + "\n\nUsuário: " + prompt))
                val body = JSONObject().put("contents", JSONArray().put(JSONObject().put("parts", parts)))
                    .put("generationConfig", JSONObject().put("temperature", 0.7).put("maxOutputTokens", 700))
                connection.outputStream.use { it.write(body.toString().toByteArray(StandardCharsets.UTF_8)) }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val raw = stream.bufferedReader().use { it.readText() }
                if (code !in 200..299) {
                    val message = try { JSONObject(raw).getJSONObject("error").optString("message") } catch (_: Exception) { "HTTP $code" }
                    "Não consegui acessar meu cérebro Gemini: $message"
                } else {
                    val json = JSONObject(raw)
                    json.getJSONArray("candidates").getJSONObject(0)
                        .getJSONObject("content").getJSONArray("parts").getJSONObject(0).optString("text")
                        .ifBlank { "Não consegui formular uma resposta." }
                }
            } catch (e: Exception) {
                "Falha ao conversar com meu cérebro: ${e.localizedMessage ?: "erro de conexão"}"
            } finally {
                connection?.disconnect()
            }
            callback(answer)
        }.start()
    }
}
