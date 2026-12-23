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
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF050B16.toInt(), 0xFF0B1B2D.toInt(), 0xFF07111F.toInt())
            )
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0xCC101F31.toInt())
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), 0xFF24536A.toInt())
            }
            elevation = dp(5).toFloat()
        }
        val mark = TextView(this).apply {
            text = "◈"
            textSize = 34f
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
            text = "PERSONAL AI • GEMINI CORE"
            textSize = 10f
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
        val systemLine = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(14), dp(6), dp(10))
        }
        val liveDot = TextView(this).apply {
            text = "●"
            textSize = 10f
            setTextColor(0xFF43E6B2.toInt())
            setPadding(0, 0, dp(7), 0)
        }
        systemLine.addView(liveDot)
        systemLine.addView(TextView(this).apply {
            text = "SISTEMA JARVIS"
            textSize = 10f
            letterSpacing = 0.14f
            setTextColor(0xFF8FAFC7.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        val spacer = TextView(this).apply { text = " " }
        systemLine.addView(spacer, LinearLayout.LayoutParams(0, 1, 1f))
        systemLine.addView(TextView(this).apply {
            text = "NÚCLEO GEMINI"
            textSize = 9f
            letterSpacing = 0.08f
            setTextColor(accent)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0x222EDCF5)
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), 0x664BD9F2)
            }
        })
        root.addView(systemLine)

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
                setColor(0xF2122134.toInt())
                cornerRadius = dp(25).toFloat()
                setStroke(dp(1), 0xFF2A718B.toInt())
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
                colors = intArrayOf(0xFF67F0FF.toInt(), 0xFF20B9E0.toInt())
                orientation = android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM
                cornerRadius = dp(18).toFloat()
            }
            elevation = dp(5).toFloat()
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
                text = "J.A.R.V.I.S.  •  INTERFACE DE INTELIGÊNCIA ARTIFICIAL"
                textSize = 10f
                gravity = Gravity.CENTER
                setTextColor(0xFF718399.toInt())
                setPadding(0, dp(8), 0, 0)
            })
        }
        root.addView(composerWrap)
        setContentView(root)
        addBubble("Olá. Sou o J.A.R.V.I.S., seu sistema pessoal de inteligência. Estou pronto para receber suas solicitações.", false)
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
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = android.graphics.drawable.GradientDrawable().apply {
                if (fromUser) {
                    colors = intArrayOf(0xFF146184.toInt(), 0xFF123E5D.toInt())
                    orientation = android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT
                } else {
                    setColor(0xE817293D.toInt())
                    setStroke(dp(1), 0xFF24445C.toInt())
                }
                cornerRadii = if (fromUser) floatArrayOf(
                    dp(20).toFloat(), dp(20).toFloat(), dp(7).toFloat(), dp(7).toFloat(),
                    dp(20).toFloat(), dp(20).toFloat(), dp(20).toFloat(), dp(20).toFloat()
                ) else floatArrayOf(
                    dp(7).toFloat(), dp(7).toFloat(), dp(20).toFloat(), dp(20).toFloat(),
                    dp(20).toFloat(), dp(20).toFloat(), dp(20).toFloat(), dp(20).toFloat()
                )
            }
            elevation = dp(2).toFloat()
            setLineSpacing(dp(3).toFloat(), 1f)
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
