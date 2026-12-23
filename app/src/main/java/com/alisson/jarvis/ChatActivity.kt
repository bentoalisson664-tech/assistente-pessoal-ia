package com.alisson.jarvis

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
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
    private val voiceRequestCode = 71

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
        val settings = TextView(this).apply {
            text = "⚙"
            textSize = 22f
            setTextColor(accent)
            gravity = Gravity.CENTER
            setPadding(dp(10), 0, dp(4), 0)
            contentDescription = "Abrir configurações"
            setOnClickListener { startActivity(Intent(this@ChatActivity, MainActivity::class.java)) }
        }
        header.addView(settings)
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
        val voiceButton = Button(this).apply {
            text = "🎙"
            textSize = 16f
            isAllCaps = false
            setTextColor(accent)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0xFF1A2D42.toInt())
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), 0xFF2D7188.toInt())
            }
            minWidth = dp(46)
            minHeight = dp(48)
            setPadding(0, 0, 0, 0)
            contentDescription = "Ditado por voz"
            setOnClickListener { startVoiceInput() }
        }
        composer.addView(input, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        composer.addView(voiceButton, LinearLayout.LayoutParams(dp(46), dp(48)).apply {
            rightMargin = dp(6)
        })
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

    private fun startVoiceInput() {
        val intent = Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "Fale com o JARVIS")
        }
        try {
            startActivityForResult(intent, voiceRequestCode)
        } catch (_: Exception) {
            addBubble("O reconhecimento de voz não está disponível neste aparelho.", false)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == voiceRequestCode && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull().orEmpty()
            if (spoken.isNotBlank()) {
                input.setText(spoken)
                input.setSelection(input.text.length)
            }
        }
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

        val geminiKey = SecureSecrets.get(this, "gemini_api_key")
        val providers = listOf(
            BrainProvider("Gemini", geminiKey,
                "https://generativelanguage.googleapis.com/v1beta/models", "gemini-2.5-flash", gemini = true)
        )
        val notes = getSharedPreferences("jarvis_memory", MODE_PRIVATE)
            .getString("notes", "[]").orEmpty()
        val prompt = JarvisMemory.buildPrompt(this, message, notes)

        if (providers.none { it.key.isNotBlank() }) {
            finishAnswer(message, "Nenhuma chave de IA foi encontrada. Abra as configurações do JARVIS, cole sua chave do Google Gemini e cadastre sua chave na tela de configurações do JARVIS. Depois volte e tente novamente.")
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
