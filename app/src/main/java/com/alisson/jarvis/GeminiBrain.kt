package com.alisson.jarvis

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

data class BrainProvider(val name: String, val key: String, val endpoint: String, val model: String, val gemini: Boolean = false, val anthropic: Boolean = false)

object GeminiBrain {
    fun ask(providers: List<BrainProvider>, prompt: String, callback: (String) -> Unit) {
        Thread {
            val answer = try {
                val system = JarvisCore.identityPrompt
                val configured = providers.filter { it.key.isNotBlank() }
                if (configured.isEmpty()) "Configure ao menos uma chave de IA na tela de configuração do JARVIS."
                else {
                    val errors = mutableListOf<String>()
                    var result: String? = null
                    for (provider in configured) {
                        try {
                            result = when {
                                provider.gemini -> askGemini(provider, system, prompt)
                                provider.anthropic -> askAnthropic(provider, system, prompt)
                                else -> askCompatible(provider, system, prompt)
                            }
                            if (!result.isNullOrBlank()) break
                        } catch (e: Exception) {
                            errors.add(provider.name + ": " + (e.message ?: "falha"))
                        }
                    }
                    result ?: "Todos os cérebros configurados falharam. " + errors.joinToString("; ").take(700)
                }
            } catch (e: Exception) {
                "Falha no cérebro JARVIS: ${e.localizedMessage ?: "erro inesperado"}"
            }
            callback(answer)
        }.start()
    }

    private fun askCompatible(provider: BrainProvider, system: String, prompt: String): String {
        val connection = URL(provider.endpoint.trimEnd('/') + "/chat/completions").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 45000
            connection.doOutput = true
            connection.setRequestProperty("Authorization", "Bearer " + provider.key)
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            val messages = JSONArray()
                .put(JSONObject().put("role", "system").put("content", system))
                .put(JSONObject().put("role", "user").put("content", prompt))
            val body = JSONObject().put("model", provider.model).put("messages", messages)
                .put("max_tokens", 900).put("temperature", 0.7)
            connection.outputStream.use { it.write(body.toString().toByteArray(StandardCharsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("HTTP $code: " + errorMessage(raw))
            return JSONObject(raw).getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").optString("content")
                .ifBlank { throw IllegalStateException("O modelo não retornou texto.") }
        } finally { connection.disconnect() }
    }

    private fun askAnthropic(provider: BrainProvider, system: String, prompt: String): String {
        val connection = URL(provider.endpoint.trimEnd('/') + "/messages").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 45000
            connection.doOutput = true
            connection.setRequestProperty("x-api-key", provider.key)
            connection.setRequestProperty("anthropic-version", "2023-06-01")
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            val body = JSONObject()
                .put("model", provider.model)
                .put("max_tokens", 900)
                .put("system", system)
                .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
            connection.outputStream.use { it.write(body.toString().toByteArray(StandardCharsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("HTTP $code: " + errorMessage(raw))
            val blocks = JSONObject(raw).optJSONArray("content") ?: JSONArray()
            val text = (0 until blocks.length()).mapNotNull { index ->
                blocks.optJSONObject(index)?.takeIf { it.optString("type") == "text" }?.optString("text")
            }.joinToString("\n")
            return text.ifBlank { throw IllegalStateException("Claude não retornou texto.") }
        } finally { connection.disconnect() }
    }

    private fun askGemini(provider: BrainProvider, system: String, prompt: String): String {
        val connection = URL(provider.endpoint.trimEnd('/') + "/" + provider.model +
            ":generateContent").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 45000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("x-goog-api-key", provider.key)
            val requestParts = JSONArray().put(JSONObject().put("text", system + "\n\nUsuário: " + prompt))
            val body = JSONObject().put("contents", JSONArray().put(JSONObject().put("parts", requestParts)))
                .put("generationConfig", JSONObject().put("temperature", 0.7).put("maxOutputTokens", 900))
            connection.outputStream.use { it.write(body.toString().toByteArray(StandardCharsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("HTTP $code: " + errorMessage(raw))
            val candidates = JSONObject(raw).optJSONArray("candidates") ?: JSONArray()
            val parts = candidates.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts") ?: JSONArray()
            val text = (0 until parts.length()).mapNotNull { index ->
                parts.optJSONObject(index)?.optString("text")?.takeIf { it.isNotBlank() }
            }.joinToString("\n")
            return text.ifBlank { throw IllegalStateException("Gemini não retornou texto.") }
        } finally { connection.disconnect() }
    }

    private fun errorMessage(raw: String): String = try {
        JSONObject(raw).optJSONObject("error")?.optString("message")?.take(220).orEmpty().ifBlank { raw.take(220) }
    } catch (_: Exception) { raw.take(220) }
}
