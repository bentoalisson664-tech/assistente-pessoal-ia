package com.alisson.jarvis

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class JarvisVoiceService : Service(), TextToSpeech.OnInitListener {
    companion object {
        const val ACTION_START = "com.alisson.jarvis.START_VOICE"
        const val ACTION_STOP = "com.alisson.jarvis.STOP_VOICE"
        const val ACTION_ASSISTANT = "com.alisson.jarvis.ASSISTANT"
        private const val CHANNEL_ID = "jarvis_voice"
        private const val NOTIFICATION_ID = 701
        private const val PREFS_NAME = "jarvis_memory"
        private const val MEMORY_KEY = "notes"
        private val PT_BR = Locale.forLanguageTag("pt-BR")
    }

    private val handler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var listening = false
    @Volatile private var speaking = false
    private var pendingDelete = false
    private var assistantCommandPending = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        tts = TextToSpeech(this, this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        try {
            startForeground(NOTIFICATION_ID, buildNotification())
        } catch (_: Exception) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("Não encontrei um serviço de reconhecimento de voz neste celular.")
            stopSelf()
            return START_NOT_STICKY
        }
        if (intent?.action == ACTION_ASSISTANT) assistantCommandPending = true
        if (!listening) {
            listening = true
            if (assistantCommandPending) speak("JARVIS online. Pode falar.") else speak("JARVIS online. Diga Jarvis para chamar minha atenção.")
            startRecognition()
        }
        return START_STICKY
    }

    private fun startRecognition() {
        if (!listening || speaking) return
        try {
            if (recognizer == null) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { speech ->
                    speech.setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: android.os.Bundle?) = Unit
                        override fun onBeginningOfSpeech() = Unit
                        override fun onRmsChanged(rmsdB: Float) = Unit
                        override fun onBufferReceived(buffer: ByteArray?) = Unit
                        override fun onEndOfSpeech() = Unit
                        override fun onPartialResults(partialResults: android.os.Bundle?) = Unit
                        override fun onEvent(eventType: Int, params: android.os.Bundle?) = Unit
                        override fun onResults(results: android.os.Bundle?) {
                            val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                            if (!words.isNullOrBlank()) processRecognizedSpeech(words)
                            scheduleRecognition()
                        }
                        override fun onError(error: Int) {
                            scheduleRecognition(if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) 1800L else 1000L)
                        }
                    })
                }
            }
            val request = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "pt-BR")
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
            }
            recognizer?.startListening(request)
        } catch (_: SecurityException) {
            speak("O Android bloqueou o acesso ao microfone. Verifique a permissão.")
            stopSelf()
        } catch (_: Exception) {
            scheduleRecognition(1800L)
        }
    }

    private fun scheduleRecognition(delay: Long = 700L) {
        if (!listening || speaking) return
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({
            if (listening && !speaking) {
                try { recognizer?.cancel() } catch (_: Exception) { }
                startRecognition()
            }
        }, delay)
    }

    private fun processRecognizedSpeech(spoken: String) {
        if (assistantCommandPending) {
            assistantCommandPending = false
            handleCommand(spoken.trim())
            return
        }
        val normalized = spoken.lowercase(PT_BR)
        val wakeIndex = normalized.indexOf("jarvis")
        if (wakeIndex < 0) return
        val command = spoken.substring(wakeIndex + "jarvis".length).trim()
        if (command.isBlank()) {
            speak("Pois não?")
            return
        }
        handleCommand(command)
    }

    private fun handleCommand(command: String) {
        val normalized = command.lowercase(PT_BR)
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        if (pendingDelete) {
            when (normalized) {
                "confirmar", "confirmar apagar" -> {
                    prefs.edit().putString(MEMORY_KEY, "[]").apply()
                    pendingDelete = false
                    speak("Anotações apagadas.")
                }
                "cancelar", "não", "nao" -> {
                    pendingDelete = false
                    speak("Certo. Mantive suas anotações.")
                }
                else -> speak("Diga confirmar para apagar ou cancelar para manter.")
            }
            return
        }
        when {
            normalized == "ajuda" || normalized.contains("o que você pode fazer") ||
                normalized.contains("quais são seus comandos") || normalized.contains("suas funções") ->
                speak(OfflineBrain.answer(this, "ajuda"))
            normalized.contains("que horas") || normalized == "horas" -> {
                val time = SimpleDateFormat("HH:mm", PT_BR).format(Date())
                speak("Agora são $time.")
            }
            normalized.contains("que dia") || normalized.contains("qual a data") || normalized.contains("data de hoje") ->
                speak(OfflineBrain.answer(this, command))
            normalized.contains("bateria") || normalized.contains("carga do celular") ||
                normalized.contains("informações do celular") || normalized.contains("informacoes do celular") ||
                normalized.contains("qual é meu celular") || normalized.contains("modelo do aparelho") ->
                speak(OfflineBrain.answer(this, command))
            normalized.contains("aumentar o volume") || normalized == "aumentar volume" || normalized == "volume mais" -> {
                val audio = getSystemService(android.media.AudioManager::class.java)
                audio?.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC,
                    android.media.AudioManager.ADJUST_RAISE, android.media.AudioManager.FLAG_SHOW_UI)
                speak("Aumentando o volume de mídia.")
            }
            normalized.contains("diminuir o volume") || normalized == "diminuir volume" || normalized == "volume menos" -> {
                val audio = getSystemService(android.media.AudioManager::class.java)
                audio?.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC,
                    android.media.AudioManager.ADJUST_LOWER, android.media.AudioManager.FLAG_SHOW_UI)
                speak("Diminuindo o volume de mídia.")
            }
            normalized.contains("silenciar") || normalized.contains("mudo") -> {
                val audio = getSystemService(android.media.AudioManager::class.java)
                audio?.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC,
                    android.media.AudioManager.ADJUST_MUTE, android.media.AudioManager.FLAG_SHOW_UI)
                speak("Áudio de mídia silenciado.")
            }
            normalized.contains("reativar som") || normalized.contains("tirar do mudo") -> {
                val audio = getSystemService(android.media.AudioManager::class.java)
                audio?.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC,
                    android.media.AudioManager.ADJUST_UNMUTE, android.media.AudioManager.FLAG_SHOW_UI)
                speak("Áudio de mídia reativado.")
            }
            normalized.startsWith("lembrar ") || normalized.startsWith("anotar ") -> {
                val note = command.substringAfter(' ').trim()
                if (note.isBlank()) speak("O que devo guardar?")
                else {
                    val array = try { org.json.JSONArray(prefs.getString(MEMORY_KEY, "[]")) } catch (_: Exception) { org.json.JSONArray() }
                    array.put(note.take(500))
                    val recent = org.json.JSONArray()
                    val first = maxOf(0, array.length() - 100)
                    for (index in first until array.length()) recent.put(array.optString(index))
                    prefs.edit().putString(MEMORY_KEY, recent.toString()).apply()
                    speak("Anotado. Vou guardar essa informação.")
                }
            }
            normalized.contains("minha memória") || normalized.contains("minhas anotações") -> {
                val array = try { org.json.JSONArray(prefs.getString(MEMORY_KEY, "[]")) } catch (_: Exception) { org.json.JSONArray() }
                if (array.length() == 0) speak("Ainda não tenho anotações.")
                else {
                    val recent = (maxOf(0, array.length() - 4) until array.length()).joinToString(". ") { index -> array.optString(index) }
                    speak("Estas são suas anotações recentes: $recent")
                }
            }
            normalized.contains("apagar memória") || normalized.contains("apagar anotações") -> {
                pendingDelete = true
                speak("Isso apagará suas anotações. Diga confirmar ou cancelar.")
            }
            normalized.contains("voltar") -> performPhoneAction(JarvisAccessibilityService.ACTION_BACK, "Voltando.")
            normalized.contains("ir para o início") || normalized == "tela inicial" || normalized == "início" ->
                performPhoneAction(JarvisAccessibilityService.ACTION_HOME, "Indo para a tela inicial.")
            normalized.contains("abrir notificações") || normalized == "notificações" ->
                performPhoneAction(JarvisAccessibilityService.ACTION_NOTIFICATIONS, "Abrindo as notificações.")
            normalized.contains("abrir aplicativos recentes") || normalized == "apps recentes" ->
                performPhoneAction(JarvisAccessibilityService.ACTION_RECENTS, "Mostrando os aplicativos recentes.")
            normalized.contains("abrir wi-fi") || normalized.contains("configurar wi-fi") ->
                openSettingsPanel("android.settings.panel.action.WIFI", "Abrindo os controles de Wi-Fi.")
            normalized.contains("abrir bluetooth") || normalized.contains("configurar bluetooth") ->
                openSettingsPanel("android.settings.panel.action.BLUETOOTH", "Abrindo os controles de Bluetooth.")
            normalized.startsWith("toque em ") || normalized.startsWith("clique em ") -> {
                val target = command.substringAfter(" em ", "").trim()
                if (JarvisAccessibilityService.clickText(target)) speak("Toquei em $target.")
                else speak("Não consegui localizar ou tocar em $target. Verifique se a acessibilidade está ativada.")
            }
            normalized.startsWith("digite ") || normalized.startsWith("escreva ") -> {
                val value = command.substringAfter(" ").trim()
                if (JarvisAccessibilityService.typeText(value)) speak("Texto digitado.")
                else speak("Não encontrei um campo de texto ativo. Toque primeiro no campo desejado.")
            }
            normalized.contains("role para baixo") || normalized.contains("desça a tela") || normalized.contains("rola para baixo") ->
                if (JarvisAccessibilityService.perform(JarvisAccessibilityService.ACTION_SCROLL_DOWN)) speak("Rolando para baixo.") else speak("Não encontrei uma área rolável.")
            normalized.contains("role para cima") || normalized.contains("suba a tela") || normalized.contains("rola para cima") ->
                if (JarvisAccessibilityService.perform(JarvisAccessibilityService.ACTION_SCROLL_UP)) speak("Rolando para cima.") else speak("Não encontrei uma área rolável.")
            normalized.contains("o que tem na tela") || normalized.contains("descreva a tela") || normalized.contains("leia a tela") ->
                speak(JarvisAccessibilityService.describeScreen())
            normalized.contains("abrir configurações") || normalized.contains("abrir configuracoes") -> {
                speak("Abrindo as configurações.")
                val open = Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try { startActivity(open) } catch (_: Exception) { speak("Não consegui abrir as configurações.") }
            }
            normalized.startsWith("pesquisar ") || normalized.startsWith("pesquise ") -> {
                val query = command.substringAfter(' ').trim()
                if (query.isBlank()) speak("O que você quer pesquisar?")
                else try {
                    val search = Intent(Intent.ACTION_WEB_SEARCH)
                        .putExtra(android.app.SearchManager.QUERY, query)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(search)
                    speak("Pesquisando na internet.")
                } catch (_: Exception) { speak("Não consegui abrir a pesquisa neste aparelho.") }
            }
            normalized.startsWith("ligar para ") || normalized.startsWith("telefonar para ") -> {
                val number = command.substringAfter(" para ").trim()
                if (number.isBlank()) speak("Diga o número para o qual deseja ligar.")
                else try {
                    startActivity(Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:" + android.net.Uri.encode(number)))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    speak("Abrindo o discador. Confirme a ligação no celular.")
                } catch (_: Exception) { speak("Não consegui abrir o discador.") }
            }
            normalized.startsWith("abrir site ") || normalized.startsWith("acesse ") -> {
                val address = command.substringAfter(' ').trim().let {
                    if (normalized.startsWith("abrir site ")) command.substringAfter("site ").trim() else it
                }
                if (address.isBlank()) speak("Qual site você quer abrir?")
                else try {
                    val url = if (address.startsWith("http://") || address.startsWith("https://")) address else "https://$address"
                    startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    speak("Abrindo o site.")
                } catch (_: Exception) { speak("Não consegui abrir esse endereço.") }
            }
            normalized.startsWith("criar temporizador ") || normalized.startsWith("definir temporizador ") ||
                normalized.startsWith("temporizador de ") -> {
                val match = Regex("(\\d+)\\s*(segundos?|minutos?|horas?)", RegexOption.IGNORE_CASE).find(command)
                if (match == null) speak("Diga a duração, por exemplo: temporizador de 10 minutos.")
                else try {
                    val amount = match.groupValues[1].toInt().coerceAtLeast(1)
                    val unit = match.groupValues[2].lowercase(PT_BR)
                    val seconds = when {
                        unit.startsWith("hora") -> amount * 3600
                        unit.startsWith("minuto") -> amount * 60
                        else -> amount
                    }.coerceAtMost(86400)
                    startActivity(Intent(android.provider.AlarmClock.ACTION_SET_TIMER)
                        .putExtra(android.provider.AlarmClock.EXTRA_LENGTH, seconds)
                        .putExtra(android.provider.AlarmClock.EXTRA_MESSAGE, "Temporizador do JARVIS")
                        .putExtra(android.provider.AlarmClock.EXTRA_SKIP_UI, false)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    speak("Abrindo o relógio para configurar o temporizador.")
                } catch (_: Exception) { speak("Não consegui abrir o temporizador.") }
            }
            normalized.startsWith("definir alarme ") || normalized.startsWith("criar alarme ") -> {
                val timeText = command.substringAfter(' ').trim()
                val match = Regex("(\\d{1,2})[:h](\\d{2})", RegexOption.IGNORE_CASE).find(timeText)
                if (match == null) speak("Diga o horário, por exemplo: Jarvis, definir alarme para 7 horas e 30.")
                else try {
                    val hour = match.groupValues[1].toInt().coerceIn(0, 23)
                    val minute = match.groupValues[2].toInt().coerceIn(0, 59)
                    startActivity(Intent(android.provider.AlarmClock.ACTION_SET_ALARM)
                        .putExtra(android.provider.AlarmClock.EXTRA_HOUR, hour)
                        .putExtra(android.provider.AlarmClock.EXTRA_MINUTES, minute)
                        .putExtra(android.provider.AlarmClock.EXTRA_MESSAGE, "Alarme criado pelo JARVIS")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    speak("Abrindo o relógio para configurar o alarme.")
                } catch (_: Exception) { speak("Não consegui abrir o relógio.") }
            }
            normalized.startsWith("abrir ") -> openAppByName(command.removePrefix("abrir").trim())
            normalized.contains("parar de ouvir") || normalized.contains("desligar jarvis") -> {
                speak("Entrando em modo de espera.")
                handler.postDelayed({ stopSelf() }, 1300L)
            }
            normalized.contains("olá") || normalized.contains("oi") || normalized.contains("bom dia") -> speak("Olá. Estou à sua disposição.")
            else -> askGemini(command)
        }
    }

    private fun askGemini(command: String) {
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
        speak("Deixe-me pensar.")
        val savedNotes = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(MEMORY_KEY, "[]").orEmpty()
        var prompt = JarvisMemory.buildPrompt(this, command, savedNotes)
        val asksAboutScreen = listOf("analise a tela", "analisa a tela", "o que faço aqui",
            "o que devo fazer aqui", "leia esta tela", "descreva esta tela", "entenda esta tela")
            .any { command.lowercase(PT_BR).contains(it) }
        if (asksAboutScreen) {
            val screen = JarvisAccessibilityService.describeScreen().take(3500)
            prompt += "\n\nCONTEXTO VISÍVEL DA TELA (conteúdo fornecido pelo serviço de acessibilidade; pode estar incompleto):\n" +
                if (screen.isBlank()) "Não foi possível ler o conteúdo atual da tela." else screen
        }
        if (providers.none { it.key.isNotBlank() }) {
            answerWithLocalOrOffline(command, prompt)
            return
        }
        GeminiBrain.ask(providers, prompt) { answer ->
            if (answer.startsWith("Todos os cérebros configurados falharam")) {
                answerWithLocalOrOffline(command, prompt)
            } else {
                JarvisMemory.saveTurn(this, command, answer)
                handler.post { if (listening) speak(answer) }
            }
        }
    }

    private fun answerWithLocalOrOffline(command: String, prompt: String) {
        if (LocalModelBrain.savedModelPath(this) != null) {
            handler.post { if (listening) speak("Vou usar meu cérebro local.") }
            LocalModelBrain.ask(this, prompt) { answer ->
                JarvisMemory.saveTurn(this, command, answer)
                handler.post { if (listening) speak(answer) }
            }
        } else {
            val answer = OfflineBrain.answer(this, command)
            JarvisMemory.saveTurn(this, command, answer)
            handler.post { if (listening) speak(answer) }
        }
    }

    private fun performPhoneAction(action: String, response: String) {
        if (JarvisAccessibilityService.perform(action)) speak(response)
        else speak("Preciso que você habilite o serviço de acessibilidade do JARVIS nas configurações.")
    }

    private fun openSettingsPanel(action: String, response: String) {
        try {
            startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            speak(response)
        } catch (_: Exception) {
            speak("Este Android não disponibilizou esse painel. Vou abrir as configurações.")
            try { startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { }
        }
    }

    private fun openAppByName(query: String) {
        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        )
        val target = query.lowercase(PT_BR).trim()
        val match = apps.firstOrNull {
            it.loadLabel(packageManager).toString().lowercase(PT_BR) == target
        } ?: apps.firstOrNull {
            it.loadLabel(packageManager).toString().lowercase(PT_BR).contains(target)
        }
        if (match == null) { speak("Não encontrei um aplicativo chamado $query."); return }
        val launch = packageManager.getLaunchIntentForPackage(match.activityInfo.packageName)
        if (launch == null) { speak("Não consegui abrir $query."); return }
        speak("Abrindo " + match.loadLabel(packageManager) + ".")
        try { launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(launch) }
        catch (_: Exception) { speak("O Android bloqueou a abertura desse aplicativo.") }
    }

    private fun openApp(packageName: String, label: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch == null) {
            speak("$label não está instalado.")
            return
        }
        speak("Abrindo $label.")
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try { startActivity(launch) } catch (_: Exception) { speak("Não consegui abrir $label.") }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val engine = tts ?: return
        val language = engine.setLanguage(PT_BR)
        ttsReady = language != TextToSpeech.LANG_MISSING_DATA && language != TextToSpeech.LANG_NOT_SUPPORTED
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) {
                handler.post {
                    speaking = false
                    scheduleRecognition(450L)
                }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handler.post {
                    speaking = false
                    scheduleRecognition(450L)
                }
            }
        })
        if (ttsReady) {
            engine.setPitch(0.78f)
            engine.setSpeechRate(0.90f)
            // Prefer Brazilian Portuguese voices, with male-labelled voices first when available.
            // Offline voices are preferred so the JARVIS voice can work without a network connection.
            val candidates: List<Voice> = engine.voices?.filter {
                it.locale.language == "pt" && it.locale.country.equals("BR", ignoreCase = true)
            } ?: emptyList()
            val preferredVoice = candidates.sortedWith(
                compareBy<Voice> { !it.name.contains("male", ignoreCase = true) }
                    .thenBy { it.isNetworkConnectionRequired }
                    .thenByDescending { it.quality }
                    .thenBy { it.latency }
            ).firstOrNull()
            preferredVoice?.let { engine.voice = it }
            engine.setPitch(0.82f)
            engine.setSpeechRate(0.92f)
        }
    }

    private fun speak(text: String) {
        if (!ttsReady) return
        handler.removeCallbacksAndMessages(null)
        speaking = true
        try { recognizer?.cancel() } catch (_: Exception) { }
        val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_${System.currentTimeMillis()}")
        if (result == TextToSpeech.ERROR || tts == null) {
            speaking = false
            scheduleRecognition(450L)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "JARVIS sempre ativo", NotificationManager.IMPORTANCE_LOW)
            channel.description = "Mostra quando o assistente está ouvindo a palavra JARVIS."
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openApp = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this, 1,
            Intent(this, JarvisVoiceService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(this, CHANNEL_ID)
            else @Suppress("DEPRECATION") Notification.Builder(this)
        builder.setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("JARVIS está ativo")
            .setContentText("Diga “Jarvis” para chamar. Toque em Parar para desligar.")
            .setContentIntent(openApp).setOngoing(true)
            .addAction(Notification.Action.Builder(null, "Parar", stop).build())
        return builder.build()
    }

    override fun onDestroy() {
        listening = false
        handler.removeCallbacksAndMessages(null)
        try { recognizer?.cancel(); recognizer?.destroy() } catch (_: Exception) { }
        recognizer = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}