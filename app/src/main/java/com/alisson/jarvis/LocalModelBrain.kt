package com.alisson.jarvis

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import java.io.File

/**
 * Real on-device generative brain backed by Google's LiteRT-LM runtime.
 * The user supplies a compatible .litertlm model file; no model is bundled in the APK.
 */
object LocalModelBrain {
    private const val PREFS = "jarvis_config"
    private const val MODEL_PATH_KEY = "local_model_path"
    private val lock = Any()
    @Volatile private var loadedPath: String? = null
    private var engine: Engine? = null
    private var conversation: Conversation? = null

    fun savedModelPath(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(MODEL_PATH_KEY, null)
            ?.takeIf { File(it).isFile && File(it).length() > 0L }

    fun installAndInitialize(context: Context, source: File): String {
        require(source.isFile && source.length() > 0L) { "O arquivo de modelo está vazio ou não existe." }
        val folder = File(context.filesDir, "jarvis-models").apply { mkdirs() }
        val destination = File(folder, "local-model.litertlm")
        source.copyTo(destination, overwrite = true)
        val result = initialize(context, destination.absolutePath)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(MODEL_PATH_KEY, destination.absolutePath).apply()
        return result
    }

    fun initialize(context: Context, path: String): String = synchronized(lock) {
        val model = File(path)
        require(model.isFile && model.canRead() && model.length() > 0L) {
            "Modelo local inválido ou sem permissão de leitura."
        }
        if (loadedPath == model.absolutePath && engine?.isInitialized() == true && conversation != null) {
            return "Cérebro generativo local já está carregado."
        }
        releaseLocked()
        val cache = File(context.cacheDir, "litertlm").apply { mkdirs() }
        val created = Engine(
            EngineConfig(
                modelPath = model.absolutePath,
                backend = Backend.CPU(threadCount = 4),
                cacheDir = cache.absolutePath
            )
        )
        try {
            created.initialize()
            val chat = created.createConversation(
                ConversationConfig(
                    systemInstruction = Contents.of(JarvisCore.identityPrompt),
                    maxOutputToken = 512
                )
            )
            engine = created
            conversation = chat
            loadedPath = model.absolutePath
            "Cérebro generativo local carregado e pronto, sem depender de internet."
        } catch (error: Throwable) {
            try { created.close() } catch (_: Throwable) { }
            throw error
        }
    }

    fun ask(context: Context, prompt: String, callback: (String) -> Unit) {
        Thread {
            val answer = try {
                synchronized(lock) {
                    if (conversation == null || engine?.isInitialized() != true) {
                        val path = savedModelPath(context)
                            ?: throw IllegalStateException("Nenhum modelo generativo local foi instalado.")
                        initialize(context, path)
                    }
                    conversation!!.sendMessage(prompt).toString().trim()
                        .ifBlank { throw IllegalStateException("O modelo local não retornou texto.") }
                }
            } catch (error: Throwable) {
                "O cérebro local não conseguiu responder: ${error.message ?: "falha de inferência"}"
            }
            callback(answer)
        }.start()
    }

    fun release() = synchronized(lock) { releaseLocked() }

    private fun releaseLocked() {
        try { conversation?.close() } catch (_: Throwable) { }
        conversation = null
        try { if (engine?.isInitialized() == true) engine?.close() } catch (_: Throwable) { }
        engine = null
        loadedPath = null
    }
}
