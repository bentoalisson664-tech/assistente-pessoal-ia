package com.alisson.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    companion object {
        private const val REQUEST_AUDIO = 10
        private const val REQUEST_SPEECH = 11
        private const val PREFS_NAME = "jarvis_memory"
        private const val MEMORY_KEY = "notes"
    }

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingMemoryDeletion = false
    private lateinit var status: TextView
    private val prefs by lazy { getSharedPreferences(PREFS_NAME, MODE_PRIVATE) }
    private val locale = Locale.forLanguageTag("pt-BR")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Build the UI first: TextToSpeech may invoke onInit asynchronously,
        // and onInit updates the status view.
        buildInterface()
        tts = TextToSpeech(this, this)

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_AUDIO)
        }
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(32, 48, 32, 32)
            setBackgroundColor(0xFF07111F.toInt())
        }

        val heading = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 30f
            setTextColor(0xFF53D8FB.toInt())
        }
        status = TextView(this).apply {
            text = "JARVIS iniciado. Toque no botão para falar."
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 24, 0, 24)
        }

        root.addView(heading)
        root.addView(status)
        root.addView(button("FALAR COM JARVIS") { listen() })
        root.addView(button("VER MINHA MEMÓRIA") { showMemory() })
        root.addView(button("CONFIGURAÇÕES DO CELULAR") {
            safeStartActivity(Intent(Settings.ACTION_SETTINGS), "Não consegui abrir as configurações.")
        })
        root.addView(button("TESTAR VOZ") { say("Olá! Sou o JARVIS. Estou pronto para receber seus comandos.") })

        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { action() }
    }

    override fun onInit(result: Int) {
        if (result != TextToSpeech.SUCCESS) {
            runOnUiThread { status.text = "A síntese de voz não pôde ser inicializada." }
            return
        }

        val languageResult = tts?.setLanguage(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
        ttsReady = languageResult != TextToSpeech.LANG_MISSING_DATA &&
            languageResult != TextToSpeech.LANG_NOT_SUPPORTED

        runOnUiThread {
            status.text = if (ttsReady) {
                "Sistema iniciado. Toque em FALAR COM JARVIS."
            } else {
                "Voz em português indisponível. Instale os dados de voz nas configurações do Android."
            }
        }
    }

    private fun say(message: String) {
        status.text = message
        if (ttsReady) {
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
        }
    }

    private fun listen() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_AUDIO)
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            say("Não encontrei um serviço de reconhecimento de voz neste celular.")
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Fale com o JARVIS")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        try {
            startActivityForResult(intent, REQUEST_SPEECH)
            status.text = "Estou ouvindo..."
        } catch (_: Exception) {
            say("Não foi possível iniciar o reconhecimento de voz.")
        }
    }

    @Deprecated("Mantido para compatibilidade com a implementação atual de reconhecimento")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_SPEECH) return
        if (resultCode != RESULT_OK) {
            status.text = "Não recebi um comando. Toque para tentar novamente."
            return
        }

        val command = data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()

        if (command.isNullOrBlank()) {
            say("Não consegui entender. Pode repetir?")
            return
        }
        handleCommand(command)
    }

    private fun handleCommand(command: String) {
        val normalized = command.lowercase(locale)

        if (pendingMemoryDeletion) {
            when (normalized) {
                "confirmar", "confirmar apagar", "confirmar apagar memória" -> {
                    saveNotes(emptyList())
                    pendingMemoryDeletion = false
                    say("Pronto. Apaguei as anotações deste aplicativo.")
                }
                "cancelar", "não", "nao" -> {
                    pendingMemoryDeletion = false
                    say("Tudo bem. Mantive suas anotações.")
                }
                else -> say("Aguardo confirmação. Diga confirmar para apagar ou cancelar para manter.")
            }
            return
        }

        when {
            normalized.contains("que horas") || normalized == "horas" -> {
                val now = SimpleDateFormat("HH:mm", locale).format(Date())
                say("Agora são $now.")
            }
            normalized.startsWith("lembrar ") || normalized.startsWith("anotar ") -> {
                val note = command.substringAfter(' ').trim()
                if (note.isBlank()) {
                    say("Diga lembrar seguido da informação.")
                } else {
                    val notes = loadNotes().toMutableList()
                    notes.add(note)
                    saveNotes(notes)
                    say("Anotado. Guardei sua informação.")
                }
            }
            normalized.contains("minha memória") || normalized.contains("o que eu pedi para lembrar") -> showMemory()
            normalized == "apagar memória" || normalized == "apagar minhas anotações" -> {
                pendingMemoryDeletion = true
                say("Isso apagará todas as anotações deste aplicativo. Diga confirmar para continuar ou cancelar.")
            }
            normalized.contains("abrir youtube") -> openApp("com.google.android.youtube", "YouTube")
            normalized.contains("abrir chrome") || normalized.contains("abrir navegador") ->
                openApp("com.android.chrome", "Chrome")
            normalized.contains("abrir whatsapp") -> openApp("com.whatsapp", "WhatsApp")
            normalized.contains("abrir configurações") || normalized == "configurações" ->
                safeStartActivity(Intent(Settings.ACTION_SETTINGS), "Não consegui abrir as configurações.")
            normalized.contains("olá") || normalized.contains("oi jarvis") || normalized == "bom dia" ->
                say("Olá! Estou aqui. O que vamos fazer?")
            else -> say("Entendi: $command. Esse comando ainda não está disponível.")
        }
    }

    private fun openApp(packageName: String, appName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent == null) {
            say("$appName não está instalado ou não está disponível.")
            return
        }
        safeStartActivity(launchIntent, "Não consegui abrir $appName.")
    }

    private fun safeStartActivity(intent: Intent, errorMessage: String) {
        try {
            startActivity(intent)
        } catch (_: Exception) {
            say(errorMessage)
        }
    }

    private fun loadNotes(): List<String> {
        val encoded = prefs.getString(MEMORY_KEY, null) ?: return emptyList()
        return try {
            val array = org.json.JSONArray(encoded)
            List(array.length()) { index -> array.optString(index) }.filter { it.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveNotes(notes: List<String>) {
        val array = org.json.JSONArray()
        notes.forEach { array.put(it) }
        prefs.edit().putString(MEMORY_KEY, array.toString()).apply()
    }

    private fun showMemory() {
        val notes = loadNotes()
        if (notes.isEmpty()) {
            say("Ainda não há anotações salvas.")
            return
        }
        val message = "Você tem ${notes.size} anotação(ões). " +
            notes.takeLast(5).mapIndexed { index, note -> "${index + 1}: $note" }.joinToString(". ")
        say(message)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_AUDIO &&
            (grantResults.isEmpty() || grantResults[0] != PackageManager.PERMISSION_GRANTED)
        ) {
            say("O acesso ao microfone foi negado. Autorize o microfone nas permissões do aplicativo para falar comigo.")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}
