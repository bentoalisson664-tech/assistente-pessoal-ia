package com.alisson.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private lateinit var status: TextView
    private val prefs by lazy { getSharedPreferences("jarvis_memory", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 56, 32, 32)
            setBackgroundColor(0xFF07111F.toInt())
        }
        val heading = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 30f
            setTextColor(0xFF53D8FB.toInt())
        }
        status = TextView(this).apply {
            text = "Sistema online. Toque no microfone para falar."
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 24, 0, 24)
        }
        root.addView(heading)
        root.addView(status)
        root.addView(button("FALAR COM JARVIS") { listen() })
        root.addView(button("ATIVAR ACESSIBILIDADE") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        root.addView(button("CONFIGURAR ASSISTENTE PADRÃO") {
            status.text = "Procure JARVIS nas opções de Aplicativo de assistente digital padrão, se o sistema oferecer essa opção."
            startActivity(Intent(Settings.ACTION_VOICE_INPUT_SETTINGS))
        })
        root.addView(button("TESTAR VOZ") { say("Olá. JARVIS está pronto para receber seus comandos.") })
        setContentView(root)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
        }
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        setOnClickListener { action() }
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) tts?.language = Locale("pt", "BR")
    }

    private fun say(message: String) {
        status.text = message
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    private fun listen() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Fale com o JARVIS")
        }
        try { startActivityForResult(intent, 11) }
        catch (_: Exception) { say("Não encontrei um serviço de reconhecimento de voz instalado.") }
    }

    @Deprecated("Deprecated by Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 11 || resultCode != RESULT_OK) return
        val command = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.lowercase(Locale("pt", "BR")) ?: return
        when {
            command.contains("que horas") || command == "horas" -> say("Agora são " + java.text.SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(java.util.Date()))
            command.startsWith("lembrar ") -> {
                val note = command.removePrefix("lembrar ")
                prefs.edit().putString("last_note", note).apply()
                say("Anotado: $note")
            }
            command.contains("minha memória") || command.contains("o que eu pedi para lembrar") -> say(prefs.getString("last_note", "Ainda não há lembretes salvos.") ?: "Sem memória.")
            command.contains("abrir youtube") -> {
                val launch = packageManager.getLaunchIntentForPackage("com.google.android.youtube")
                if (launch != null) startActivity(launch) else say("YouTube não está instalado.")
            }
            command.contains("configurações") -> startActivity(Intent(Settings.ACTION_SETTINGS))
            command.contains("olá") || command.contains("oi jarvis") -> say("Olá. Estou ouvindo.")
            else -> say("Entendi: $command. Esse comando ainda precisa ser configurado.")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
