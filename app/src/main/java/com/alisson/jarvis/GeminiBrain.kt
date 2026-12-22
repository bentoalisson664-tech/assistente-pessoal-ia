package com.alisson.jarvis

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

object GeminiBrain {
    fun ask(openRouterKey: String, model: String, geminiKey: String, prompt: String, callback: (String) -> Unit) {
        Thread {
            val answer: String = try {
                val system = "Você é JARVIS, assistente pessoal inteligente, educado, espirituoso e companheiro. Responda sempre em português brasileiro. Seja útil e proativo, explique limites com honestidade. Nunca diga que executou uma ação no celular se ela não foi realmente executada. Para ações perigosas, financeiras, destrutivas ou irreversíveis, peça confirmação. Quando não souber, admita."
                var primaryError = ""
                val primaryAnswer = if (openRouterKey.isNotBlank()) {
                    try { askOpenRouter(openRouterKey, model.ifBlank { "openai/gpt-4.1-mini" }, system, prompt) }
                    catch (e: Exception) { primaryError = e.message ?: "Falha no provedor principal"; null }
                } else null
                if (primaryAnswer != null) primaryAnswer
                else if (geminiKey.isNotBlank()) {
                    try { askGemini(geminiKey, system, prompt) }
                    catch (e: Exception) {
                        val backupError = e.message ?: "Falha no Gemini"
                        "Não consegui acessar os cérebros agora. Provedor principal: $primaryError. Gemini: $backupError. Verifique conexão, créditos e limites."
                    }
                } else if (primaryError.isNotBlank()) {
                    "O provedor principal falhou: $primaryError. Configure uma chave Gemini de reserva para redundância."
                } else {
                    "Configure uma chave OpenRouter ou Gemini para conectar meu cérebro."
                }
            } catch (e: Exception) {
                "Falha no cérebro JARVIS: ${e.localizedMessage ?: "erro inesperado"}"
            }
            callback(answer)
        }.start()
    }

    private fun askOpenRouter(key: String, model: String, system: String, prompt: String): String {
        val connection = URL("https://openrouter.ai/api/v1/chat/completions").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 45000
            connection.doOutput = true
            connection.setRequestProperty("Authorization", "Bearer $key")
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            val messages = JSONArray()
                .put(JSONObject().put("role", "system").put("content", system))
                .put(JSONObject().put("role", "user").put("content", prompt))
            val body = JSONObject().put("model", model).put("messages", messages)
                .put("max_tokens", 900).put("temperature", 0.7)
            connection.outputStream.use { it.write(body.toString().toByteArray(StandardCharsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) throw IllegalStateException("OpenRouter HTTP $code: " + errorMessage(raw))
            return JSONObject(raw).getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").optString("content")
                .ifBlank { throw IllegalStateException("O modelo não retornou texto.") }
        } finally { connection.disconnect() }
    }

    private fun askGemini(key: String, system: String, prompt: String): String {
        val connection = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + key)
            .openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 45000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            val parts = JSONArray().put(JSONObject().put("text", system + "\n\nUsuário: " + prompt))
            val body = JSONObject().put("contents", JSONArray().put(JSONObject().put("parts", parts)))
                .put("generationConfig", JSONObject().put("temperature", 0.7).put("maxOutputTokens", 900))
            connection.outputStream.use { it.write(body.toString().toByteArray(StandardCharsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) throw IllegalStateException("Gemini HTTP $code: " + errorMessage(raw))
            return JSONObject(raw).getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts").getJSONObject(0).optString("text")
                .ifBlank { throw IllegalStateException("Gemini não retornou texto.") }
        } finally { connection.disconnect() }
    }

    private fun errorMessage(raw: String): String = try {
        JSONObject(raw).optJSONObject("error")?.optString("message")?.take(240).orEmpty().ifBlank { raw.take(240) }
    } catch (_: Exception) { raw.take(240) }
}
