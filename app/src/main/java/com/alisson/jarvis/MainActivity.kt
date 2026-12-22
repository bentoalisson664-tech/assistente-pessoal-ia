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
        root.addView(heading)
        root.addView(status)
        val prefs = getSharedPreferences("jarvis_config", MODE_PRIVATE)
        fun secretField(hintText: String, saved: String) = EditText(this).apply {
            hint = hintText
            setHintTextColor(0xFF9AA9B8.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setSingleLine(true)
            setText(saved)
        }
        val routerInput = secretField("Chave OpenRouter (cérebro principal)", prefs.getString("openrouter_api_key", "") ?: "")
        val modelInput = EditText(this).apply {
            hint = "Modelo (ex.: openai/gpt-4.1-mini)"
            setHintTextColor(0xFF9AA9B8.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setSingleLine(true)
            setText(prefs.getString("openrouter_model", "openai/gpt-4.1-mini"))
        }
        val geminiInput = secretField("Chave Gemini (cérebro reserva)", prefs.getString("gemini_api_key", "") ?: "")
        root.addView(TextView(this).apply { text = "CÉREBRO PRINCIPAL — OPENROUTER"; setTextColor(0xFF53D8FB.toInt()) })
        root.addView(routerInput)
        root.addView(modelInput)
        root.addView(TextView(this).apply { text = "CÉREBRO DE RESERVA — GEMINI"; setTextColor(0xFF53D8FB.toInt()) })
        root.addView(geminiInput)
        root.addView(button("SALVAR E CONECTAR OS CÉREBROS") {
            val router = routerInput.text.toString().trim()
            val gemini = geminiInput.text.toString().trim()
            if (router.isBlank() && gemini.isBlank()) status.text = "Adicione pelo menos uma chave de IA."
            else {
                prefs.edit()
                    .putString("openrouter_api_key", router)
                    .putString("openrouter_model", modelInput.text.toString().trim().ifBlank { "openai/gpt-4.1-mini" })
                    .putString("gemini_api_key", gemini)
                    .apply()
                status.text = "Configuração salva neste celular. O OpenRouter será o principal e o Gemini será a reserva automática."
            }
        })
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