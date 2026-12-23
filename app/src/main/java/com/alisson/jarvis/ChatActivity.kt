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
    private lateinit var messages: LinearLayout
    private lateinit var input: EditText
    private lateinit var sendButton: Button
    private lateinit var scroll: ScrollView
    private var thinkingBubble: TextView? = null

    private val bg = 0xFF0B1220.toInt()
    private val panel = 0xFF111D2E.toInt()
    private val userColor = 0xFF174A69.toInt()
    private val accent = 0xFF55DDF5.toInt()
    private val white = 0xFFF2F6FA.toInt()
    private val muted = 0xFF9AABBE.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildChat()
    }

    private fun buildChat() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(8), dp(4), dp(16))
        }
        val mark = TextView(this).apply {
            text = "✦"
            textSize = 28f
            setTextColor(accent)
            setPadding(0, 0, dp(12), 0)
        }
        val heading = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        heading.addView(TextView(this).apply {
            text = "JARVIS"
            textSize = 21f
            setTextColor(white)
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        heading.addView(TextView(this).apply {
            text = "Seu assistente pessoal"
            textSize = 12f
            setTextColor(muted)
        })
        header.addView(mark)
        header.addView(heading, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val clear = TextView(this).apply {
            text = "⋯"
            textSize = 27f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(dp(12), 0, dp(8), 0)
            setOnClickListener { confirmClearConversation() }
        }
        header.addView(clear)
        root.addView(header)

        scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = ScrollView.OVER_SCROLL_NEVER
        }
        messages = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, dp(16))
        }
        scroll.addView(messages)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM
            setPadding(dp(8), dp(8), dp(4), dp(4))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(panel)
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), 0xFF26394F.toInt())
            }
        }
        input = EditText(this).apply {
            hint = "Pergunte qualquer coisa..."
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 15f
            background = null
            minLines = 1
            maxLines = 5
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(8), dp(8), dp(8))
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEND
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEND) {
                    sendMessage()
                    true
                } else false
            }
        }
        sendButton = Button(this).apply {
            text = "↑"
            textSize = 21f
            setTextColor(0xFF06121C.toInt())
            isAllCaps = false
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(accent)
                cornerRadius = dp(18).toFloat()
            }
            setPadding(0, 0, 0, 0)
            minWidth = dp(48)
            minHeight = dp(48)
            setOnClickListener { sendMessage() }
        }
        composer.addView(input, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        composer.addView(sendButton)
        val composerWrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10), 0, 0)
            addView(composer)
            addView(TextView(this@ChatActivity).apply {
                text = "O JARVIS pode cometer erros. Confira informações importantes."
                textSize = 10f
                gravity = Gravity.CENTER
                setTextColor(0xFF718399.toInt())
                setPadding(0, dp(8), 0, 0)
            })
        }
        root.addView(composerWrap)
        setContentView(root)
        addBubble("Olá! Eu sou o JARVIS. Como posso ajudar você hoje?", false)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun addBubble(text: String, fromUser: Boolean): TextView {
        val line = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (fromUser) Gravity.END else Gravity.START
            setPadding(0, dp(5), 0, dp(5))
        }
        val bubble = TextView(this).apply {
            this.text = text
            textSize = 15f
            setTextColor(white)
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(if (fromUser) userColor else panel)
                cornerRadius = dp(18).toFloat()
            }
        }
        line.addView(bubble, LinearLayout.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.82f).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        messages.addView(line)
        scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
        return bubble
    }

    private fun confirmClearConversation() {
        AlertDialog.Builder(this)
            .setTitle("Limpar conversa?")
            .setMessage("Isso apaga somente o histórico de mensagens. Seu perfil pessoal e suas chaves ficam preservados.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Limpar") { _, _ ->
                JarvisMemory.clearConversation(this)
                messages.removeAllViews()
                addBubble("Conversa limpa. Podemos começar de novo. O que deseja fazer?", false)
            }
            .show()
    }

    private fun sendMessage() {
        val message = input.text.toString().trim()
        if (message.isBlank() || !sendButton.isEnabled) return
        addBubble(message, true)
        input.setText("")
        sendButton.isEnabled = false
        thinkingBubble = addBubble("Pensando…", false)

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
            finishAnswer(message, "Nenhuma chave de IA foi encontrada. Abra as configurações do JARVIS, cole sua chave do Google Gemini e toque em SALVAR E CONECTAR OS 9 CÉREBROS. Depois volte e tente novamente.")
        } else {
            GeminiBrain.ask(providers, prompt) { answer ->
                // Não esconder falhas de rede/autenticação com uma resposta offline genérica.
                // Mostrar o erro real ajuda o usuário a corrigir a conexão do provedor.
                finishAnswer(message, answer)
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
            thinkingBubble?.let { bubble ->
                val line = bubble.parent as? android.view.ViewGroup
                line?.removeView(bubble)
                if (line != null && line.childCount == 0) messages.removeView(line)
            }
            thinkingBubble = null
            addBubble(answer, false)
            sendButton.isEnabled = true
        }
    }
}
