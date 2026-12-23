package com.alisson.jarvis

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.text.InputType
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val requestPermissionsCode = 41
    private val requestAssistantRoleCode = 42
    private val requestLocalModelCode = 43

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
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
            textSize = 32f
            setTextColor(0xFF53D8FB.toInt())
        }
        status = TextView(this).apply {
            text = "Assistente pronto para configurar."
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 24, 0, 24)
        }
        val hero = android.widget.ImageView(this).apply {
            setImageResource(R.drawable.jarvis_hero)
            contentDescription = "Emblema futurista do JARVIS"
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (220 * resources.displayMetrics.density).toInt()
            )
            setPadding(0, 8, 0, 8)
        }
        root.addView(JarvisHudView(this), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            (270 * resources.displayMetrics.density).toInt()
        ).apply { bottomMargin = (14 * resources.displayMetrics.density).toInt() })
        root.addView(hero)
        root.addView(heading)
        root.addView(status)
        root.addView(button("ABRIR CONVERSA POR TEXTO COM JARVIS") {
            startActivity(Intent(this, ChatActivity::class.java))
        })
        val prefs = getSharedPreferences("jarvis_config", MODE_PRIVATE)
        root.addView(TextView(this).apply {
            text = "SUA IA PESSOAL"
            setTextColor(0xFF53D8FB.toInt())
            textSize = 20f
            setPadding(0, 24, 0, 8)
        })
        root.addView(TextView(this).apply {
            text = "Conte ao JARVIS sobre você, suas preferências e objetivos. Esse perfil fica salvo apenas neste aparelho."
            setTextColor(0xFFB8C7D9.toInt())
        })
        val personalProfileInput = EditText(this).apply {
            hint = "Ex.: meus objetivos, como gosto de conversar, projetos e assuntos importantes..."
            setHintTextColor(0xFF9AA9B8.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF13243A.toInt())
            gravity = Gravity.TOP
            minLines = 4
            maxLines = 8
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setText(prefs.getString("personal_profile", "").orEmpty())
        }
        root.addView(personalProfileInput, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = (8 * resources.displayMetrics.density).toInt() })
        root.addView(button("SALVAR MEU PERFIL PESSOAL") {
            prefs.edit().putString("personal_profile", personalProfileInput.text.toString().trim().take(4000)).apply()
            status.text = "Seu perfil pessoal foi salvo neste aparelho. O JARVIS usará essas informações nas próximas conversas."
        })
        fun secretField(hintText: String, saved: String) = EditText(this).apply {
            hint = hintText
            setHintTextColor(0xFF9AA9B8.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setSingleLine(true)
            setText(saved)
        }
        fun modelField(hintText: String, saved: String) = EditText(this).apply {
            hint = hintText
            setHintTextColor(0xFF9AA9B8.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setSingleLine(true)
            setText(saved)
        }
        SecureSecrets.migrate(this, prefs, "openrouter_api_key")
        SecureSecrets.migrate(this, prefs, "gemini_api_key")
        SecureSecrets.migrate(this, prefs, "openai_api_key")
        SecureSecrets.migrate(this, prefs, "groq_api_key")
        SecureSecrets.migrate(this, prefs, "mistral_api_key")
        SecureSecrets.migrate(this, prefs, "together_api_key")
        SecureSecrets.migrate(this, prefs, "cerebras_api_key")
        SecureSecrets.migrate(this, prefs, "claude_api_key")
        SecureSecrets.migrate(this, prefs, "deepseek_api_key")
        val routerInput = secretField("Chave OpenRouter", SecureSecrets.get(this, "openrouter_api_key"))
        val routerModel = modelField("Modelo OpenRouter", prefs.getString("openrouter_model", "openai/gpt-4.1-mini") ?: "openai/gpt-4.1-mini")
        val geminiInput = secretField("Chave Google Gemini", SecureSecrets.get(this, "gemini_api_key"))
        val openAiInput = secretField("Chave OpenAI", SecureSecrets.get(this, "openai_api_key"))
        val groqInput = secretField("Chave Groq", SecureSecrets.get(this, "groq_api_key"))
        val mistralInput = secretField("Chave Mistral", SecureSecrets.get(this, "mistral_api_key"))
        val togetherInput = secretField("Chave Together AI", SecureSecrets.get(this, "together_api_key"))
        val cerebrasInput = secretField("Chave Cerebras", SecureSecrets.get(this, "cerebras_api_key"))
        val claudeInput = secretField("Chave Anthropic Claude", SecureSecrets.get(this, "claude_api_key"))
        val deepseekInput = secretField("Chave DeepSeek", SecureSecrets.get(this, "deepseek_api_key"))
        root.addView(TextView(this).apply { text = "CÉREBROS DE IA — CONFIGURE UM OU MAIS"; setTextColor(0xFF53D8FB.toInt()); textSize = 18f })
        root.addView(TextView(this).apply { text = "A ordem de tentativa é OpenRouter, Gemini, OpenAI, Groq, Mistral, Together, Cerebras, Claude e DeepSeek."; setTextColor(0xFFB8C7D9.toInt()) })
        root.addView(routerInput); root.addView(routerModel)
        root.addView(geminiInput)
        root.addView(openAiInput)
        root.addView(groqInput)
        root.addView(mistralInput)
        root.addView(togetherInput)
        root.addView(cerebrasInput)
        root.addView(claudeInput)
        root.addView(deepseekInput)
        root.addView(button("SALVAR E CONECTAR OS 9 CÉREBROS") {
            val keys = listOf(routerInput.text.toString().trim(), geminiInput.text.toString().trim(),
                openAiInput.text.toString().trim(), groqInput.text.toString().trim(),
                mistralInput.text.toString().trim(), togetherInput.text.toString().trim(),
                cerebrasInput.text.toString().trim(), claudeInput.text.toString().trim(),
                deepseekInput.text.toString().trim())
            if (keys.all { it.isBlank() }) status.text = "Adicione ao menos uma chave de IA."
            else {
                SecureSecrets.put(this, "openrouter_api_key", keys[0])
                SecureSecrets.put(this, "gemini_api_key", keys[1])
                SecureSecrets.put(this, "openai_api_key", keys[2])
                SecureSecrets.put(this, "groq_api_key", keys[3])
                SecureSecrets.put(this, "mistral_api_key", keys[4])
                SecureSecrets.put(this, "together_api_key", keys[5])
                SecureSecrets.put(this, "cerebras_api_key", keys[6])
                SecureSecrets.put(this, "claude_api_key", keys[7])
                SecureSecrets.put(this, "deepseek_api_key", keys[8])
                prefs.edit().putString("openrouter_model", routerModel.text.toString().trim().ifBlank { "openai/gpt-4.1-mini" }).apply()
                status.text = "Chaves salvas com criptografia neste aparelho. O JARVIS tentará os provedores configurados em sequência."
            }
        })
        root.addView(button("INSTALAR CÉREBRO GENERATIVO OFFLINE (.LITERTLM)") { chooseLocalModel() })
        root.addView(button("DEFINIR JARVIS COMO ASSISTENTE DO ANDROID") { requestAssistantRole() })
        root.addView(button("LIBERAR CONTROLE DE ACESSIBILIDADE") {
            status.text = "Ative JARVIS na lista de serviços instalados. O Android pedirá sua confirmação."
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        root.addView(button("ATIVAR ESCUTA CONTÍNUA EXPERIMENTAL") { requestAccessAndStart() })
        root.addView(button("DESATIVAR JARVIS") { stopJarvis() })
        root.addView(button("CONFIGURAR VOZ DO CELULAR") {
            try { startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
            catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        })
        root.addView(button("COMO FUNCIONA") {
            status.text = "Defina JARVIS como assistente padrão e autorize o serviço de acessibilidade para comandos como voltar, início e notificações. A escuta pela palavra Jarvis é experimental e pode ser interrompida pelo Android."
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun chooseLocalModel() {
        val picker = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        try {
            startActivityForResult(picker, requestLocalModelCode)
            status.text = "Selecione um arquivo de modelo LiteRT-LM compatível (.litertlm). O arquivo será copiado para o armazenamento privado do JARVIS."
        } catch (error: Exception) {
            status.text = "Não consegui abrir o seletor de arquivos: ${error.localizedMessage}"
        }
    }

    private fun requestAssistantRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_ASSISTANT)) {
                if (roleManager.isRoleHeld(RoleManager.ROLE_ASSISTANT)) {
                    status.text = "JARVIS já está definido como assistente padrão."
                } else {
                    try {
                        startActivityForResult(roleManager.createRequestRoleIntent(RoleManager.ROLE_ASSISTANT), requestAssistantRoleCode)
                    } catch (error: Exception) {
                        status.text = "Não foi possível abrir a escolha do assistente: ${error.localizedMessage}"
                    }
                }
            } else {
                status.text = "Este Android não disponibilizou a função de assistente padrão para o JARVIS."
            }
        } else {
            status.text = "Abra as configurações e procure Aplicativos padrão > Assistente digital."
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun requestAccessAndStart() {
        val required = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) required.add(Manifest.permission.POST_NOTIFICATIONS)
        val missing = required.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) {
            requestPermissions(missing.toTypedArray(), requestPermissionsCode)
            return
        }
        startJarvis()
    }

    private fun startJarvis() {
        try {
            val intent = Intent(this, JarvisVoiceService::class.java).setAction(JarvisVoiceService.ACTION_START)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
            status.text = "Escuta contínua experimental solicitada. O Android exibirá uma notificação."
        } catch (error: Exception) {
            status.text = "O Android não permitiu iniciar o microfone: ${error.localizedMessage ?: "verifique as permissões"}"
        }
    }

    private fun stopJarvis() {
        stopService(Intent(this, JarvisVoiceService::class.java))
        status.text = "JARVIS desativado."
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestLocalModelCode && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            status.text = "Copiando e inicializando o modelo local. Isso pode levar alguns minutos."
            Thread {
                val outcome = try {
                    val temporary = java.io.File(cacheDir, "jarvis-model-import.tmp")
                    contentResolver.openInputStream(uri)?.use { input ->
                        temporary.outputStream().use { output -> input.copyTo(output) }
                    } ?: throw IllegalStateException("Não foi possível ler o arquivo selecionado.")
                    try {
                        LocalModelBrain.installAndInitialize(this, temporary)
                    } finally {
                        temporary.delete()
                    }
                } catch (error: Throwable) {
                    "Falha ao instalar o modelo local: ${error.message ?: "erro desconhecido"}"
                }
                runOnUiThread { status.text = outcome }
            }.start()
            return
        }
        if (requestCode == requestAssistantRoleCode) {
            val held = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_ASSISTANT) == true
            } else false
            status.text = if (held) "JARVIS foi escolhido como assistente padrão." else "A escolha do JARVIS como assistente padrão não foi confirmada."
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != requestPermissionsCode) return
        if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) startJarvis()
        else status.text = "Para ativar a escuta contínua, permita o microfone e as notificações."
    }
}