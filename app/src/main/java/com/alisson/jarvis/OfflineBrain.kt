package com.alisson.jarvis

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Núcleo offline determinístico. Funciona sem rede e sem chaves de provedores.
 * Não é um modelo generativo: executa respostas e tarefas locais conhecidas.
 */
object OfflineBrain {
    private val locale = Locale.forLanguageTag("pt-BR")

    fun answer(context: Context, message: String): String {
        val text = message.trim().lowercase(locale)
        val time = SimpleDateFormat("HH:mm", locale).format(Date())
        val date = SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy", locale).format(Date())
        return when {
            text.contains("que horas") || text == "horas" ->
                "Agora são $time."
            text.contains("que dia") || text.contains("qual a data") ->
                "Hoje é $date."
            text.contains("o que você pode fazer") || text == "ajuda" || text.contains("suas funções") ->
                "Mesmo sem internet, posso abrir aplicativos pelo nome, voltar, ir à tela inicial, mostrar notificações e aplicativos recentes, abrir os painéis de Wi-Fi e Bluetooth, tocar em textos visíveis, digitar em campos selecionados, rolar telas, ler o conteúdo acessível da tela e guardar anotações. Para perguntas gerais complexas, preciso de um modelo de IA local instalado ou de um provedor online."
            text.contains("está online") || text.contains("tem internet") || text.contains("modo offline") ->
                "Meu núcleo local está ativo. Comandos básicos e memória funcionam sem internet. Para raciocínio generativo avançado, preciso de um modelo local compatível ou de uma conexão com um provedor de IA."
            text.contains("bateria") || text.contains("carga do celular") ->
                batteryStatus(context)
            text.contains("informações do celular") || text.contains("informacoes do celular") ||
                text.contains("qual é meu celular") || text.contains("modelo do aparelho") ->
                "Este aparelho é ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}, com Android ${android.os.Build.VERSION.RELEASE}."
            text.contains("minhas anotações") || text.contains("minha memória") ->
                readNotes(context)
            text.contains("limpar conversa") || text.contains("apagar histórico") ->
                "Para proteger seus dados, confirme a limpeza do histórico pela função de memória do JARVIS. Não apaguei nada."
            text.contains("quem é você") || text.contains("seu nome") ->
                "Sou JARVIS, seu assistente pessoal. Meu núcleo local continua disponível mesmo sem conexão."
            text.contains("obrigado") || text.contains("obrigada") ->
                "Sempre à disposição."
            text.contains("olá") || text == "oi" || text.contains("bom dia") || text.contains("boa noite") ->
                "Olá. JARVIS está operacional no modo local."
            else ->
                "Estou funcionando localmente, mas ainda não tenho um modelo de linguagem generativo instalado neste aparelho. Posso executar comandos locais conhecidos sem internet. Para responder a essa pergunta com raciocínio avançado, conecte um provedor online ou instale um modelo local compatível."
        }
    }

    private fun batteryStatus(context: Context): String {
        return try {
            val battery = context.registerReceiver(
                null,
                android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED)
            )
            val level = battery?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = battery?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1) ?: -1
            val status = battery?.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1)
            if (level < 0 || scale <= 0) "Não consegui consultar a bateria agora."
            else {
                val percent = (level * 100) / scale
                val charging = status == android.os.BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == android.os.BatteryManager.BATTERY_STATUS_FULL
                "A bateria está em $percent por cento${if (charging) " e o celular está carregando" else ""}."
            }
        } catch (_: Exception) {
            "Não consegui consultar a bateria agora."
        }
    }

    private fun readNotes(context: Context): String {
        val raw = context.getSharedPreferences("jarvis_memory", Context.MODE_PRIVATE)
            .getString("notes", "[]") ?: "[]"
        return try {
            val notes = org.json.JSONArray(raw)
            if (notes.length() == 0) "Ainda não tenho anotações salvas."
            else {
                val start = maxOf(0, notes.length() - 5)
                "Anotações recentes: " + (start until notes.length()).joinToString(". ") { notes.optString(it) }
            }
        } catch (_: Exception) {
            "Não consegui ler as anotações locais."
        }
    }
}
