package com.alisson.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val requestPermissionsCode = 41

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
            text = "Assistente de voz pronto para configurar."
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 24, 0, 24)
        }
        root.addView(heading)
        root.addView(status)
        root.addView(button("ATIVAR JARVIS — SEMPRE OUVINDO") { requestAccessAndStart() })
        root.addView(button("DESATIVAR JARVIS") { stopJarvis() })
        root.addView(button("CONFIGURAR VOZ DO CELULAR") {
            try { startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
            catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        })
        root.addView(button("COMO FUNCIONA") {
            status.text = "Com o serviço ativo, diga “Jarvis” antes do comando. Exemplo: “Jarvis, que horas são”. O Android mantém uma notificação enquanto o microfone está em uso."
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { action() }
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
            status.text = "Solicitei a ativação. Veja a notificação persistente do JARVIS."
        } catch (error: Exception) {
            status.text = "O Android não permitiu iniciar o microfone: ${error.localizedMessage ?: "verifique as permissões"}"
        }
    }

    private fun stopJarvis() {
        stopService(Intent(this, JarvisVoiceService::class.java))
        status.text = "JARVIS desativado."
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != requestPermissionsCode) return
        if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) startJarvis()
        else status.text = "Para ativar o modo de voz, permita o microfone e as notificações."
    }
}