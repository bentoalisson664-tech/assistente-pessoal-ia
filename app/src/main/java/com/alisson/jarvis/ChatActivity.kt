package com.alisson.jarvis

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Conversa por texto com o mesmo núcleo e provedores usados pelo assistente de voz. */
class ChatActivity : Activity() {
    private lateinit var transcript: TextView
    private lateinit var input: EditText
    private lateinit var sendButton: Button
    private lateinit var scroll: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildChat()
    }

    private fun buildChat() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(0xFF07111F.toInt())
        }
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S  |  CONVERSA"
            textSize = 22f
            setTextColor(0xFF53D8FB.toInt())
        }
        transcript = TextView(this).apply {
            text = "JARVIS: Olá. Estou pronto. Digite sua mensagem abaixo.\n\n"
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(14, 14, 14, 14)
        }
        scroll = ScrollView(this).apply {
            addView(transcript)
            isFillViewport = true
        }
        input = EditText(this).apply {
            hint = "Escreva para o JARVIS..."
            setHintTextColor(0xFF9AA9B8.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF142438.toInt())
            minLines = 2
            maxLines = 5
            gravity = Gravity.TOP
            setPadding(14, 12, 14, 12)
        }
        sendButton = Button(this).apply {
            text = "ENVIAR"
            isAllCaps = false
            setOnClickListener { sendMessage() }
        }
        val clearButton = Button(this).apply {
            text = "LIMPAR HISTÓRICO DA CONVERSA"
            isAllCaps = false
            setOnClickListener { confirmClearConversation() }
        }
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(input, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            addView(sendButton, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            addView(clearButton, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        root.addView(title)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ).apply { topMargin = 18; bottomMargin = 12 })
        root.addView(footer)
        setContentView(root)
    }

    private fun confirmClearConversation() {
        AlertDialog.Builder(this)
            .setTitle("Limpar histórico?")
            .setMessage("Isso apaga somente as mensagens anteriores da conversa. Suas anotações pessoais e chaves de IA serão mantidas.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Limpar") { _, _ ->
                JarvisMemory.clearConversation(this)
                transcript.text = "JARVIS: Histórico limpo. Podemos começar uma nova conversa.\n\n"
            }
            .show()
    }

    private fun sendMessage() {
        val message = input.text.toString().trim()
        if (message.isBlank() || !sendButton.isEnabled) return
        appendLine("VOCÊ: $message")
        input.setText("")
        sendButton.isEnabled = false
        appendLine("JARVIS: Estou pensando...")

        val prefs = getSharedPreferences("jarvis_config", MODE_PRIVATE)
        val providers = listOf(
            BrainProvider("OpenRouter", SecureSecrets.get(this, "openrouter_api_key"),
                "https://openrouter.ai/api/v1", prefs.getString("openrouter_model", "openai/gpt-4.1-mini").orEmpty()),
            BrainProvider("Gemini", SecureSecrets.get(this, "gemini_api_key"),
                "https://generativelanguage.googleapis.com/v1beta/models", "gemini-2.5-flash", true),
            BrainProvider("OpenAI", SecureSecrets.get(this, "openai_api_key"),
                "https://api.openai.com/v1", "gpt-4.1-mini"),
            BrainProvider("Groq", SecureSecrets.get(this, "groq_api_key"),
                "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile"),
            BrainProvider("Mistral", SecureSecrets.get(this, "mistral_api_key"),
                "https://api.mistral.ai/v1", "mistral-small-latest"),
            BrainProvider("Together AI", SecureSecrets.get(this, "together_api_key"),
                "https://api.together.xyz/v1", "meta-llama/Llama-3.3-70B-Instruct-Turbo"),
            BrainProvider("Cerebras", SecureSecrets.get(this, "cerebras_api_key"),
                "https://api.cerebras.ai/v1", "llama-3.3-70b"),
            BrainProvider("Claude", SecureSecrets.get(this, "claude_api_key"),
                "https://api.anthropic.com/v1", "claude-sonnet-4-5-20250929", anthropic = true),
            BrainProvider("DeepSeek", SecureSecrets.get(this, "deepseek_api_key"),
                "https://api.deepseek.com/v1", "deepseek-chat")
        )
        val notes = getSharedPreferences("jarvis_memory", MODE_PRIVATE)
            .getString("notes", "[]").orEmpty()
        val prompt = JarvisMemory.buildPrompt(this, message, notes)

        if (providers.none { it.key.isNotBlank() }) {
            answerLocally(message, prompt)
        } else {
            GeminiBrain.ask(providers, prompt) { answer ->
                if (answer.startsWith("Todos os cérebros configurados falharam")) {
                    answerLocally(message, prompt)
                } else {
                    finishAnswer(message, answer)
                }
            }
        }
    }

    private fun answerLocally(message: String, prompt: String) {
        if (LocalModelBrain.savedModelPath(this) != null) {
            LocalModelBrain.ask(this, prompt) { answer -> finishAnswer(message, answer) }
        } else {
            finishAnswer(message, OfflineBrain.answer(this, message))
        }
    }

    private fun finishAnswer(message: String, answer: String) {
        JarvisMemory.saveTurn(this, message, answer)
        runOnUiThread {
            val marker = "JARVIS: Estou pensando..."
            val current = transcript.text.toString()
            transcript.text = current.substringBeforeLast(marker).trimEnd() + "\nJARVIS: $answer\n\n"
            sendButton.isEnabled = true
            scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
        }
    }

    private fun appendLine(line: String) {
        transcript.append("$line\n\n")
        scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
    }
}
