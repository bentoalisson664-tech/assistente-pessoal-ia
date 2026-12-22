package com.alisson.jarvis

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.os.Bundle

class JarvisAccessibilityService : AccessibilityService() {
    companion object {
        const val ACTION_BACK = "back"
        const val ACTION_HOME = "home"
        const val ACTION_RECENTS = "recents"
        const val ACTION_NOTIFICATIONS = "notifications"
        const val ACTION_SCROLL_DOWN = "scroll_down"
        const val ACTION_SCROLL_UP = "scroll_up"
        @Volatile private var instance: JarvisAccessibilityService? = null

        fun perform(action: String): Boolean {
            val service = instance ?: return false
            val globalAction = when (action) {
                ACTION_BACK -> AccessibilityService.GLOBAL_ACTION_BACK
                ACTION_HOME -> AccessibilityService.GLOBAL_ACTION_HOME
                ACTION_RECENTS -> AccessibilityService.GLOBAL_ACTION_RECENTS
                ACTION_NOTIFICATIONS -> AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS
                else -> return service.scroll(action == ACTION_SCROLL_DOWN)
            }
            return service.performGlobalAction(globalAction)
        }

        fun clickText(text: String): Boolean = instance?.clickNode(text) ?: false
        fun typeText(text: String): Boolean = instance?.typeIntoFocusedField(text) ?: false
        fun describeScreen(): String = instance?.screenDescription() ?: "Acessibilidade não está ativada."
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    private fun scroll(down: Boolean): Boolean {
        val root = rootInActiveWindow ?: return false
        val action = if (down) AccessibilityNodeInfo.ACTION_SCROLL_FORWARD else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        return findScrollable(root)?.performAction(action) ?: false
    }

    private fun findScrollable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isScrollable) return node
        for (i in 0 until node.childCount) {
            val found = node.getChild(i)?.let { findScrollable(it) }
            if (found != null) return found
        }
        return null
    }

    private fun clickNode(query: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val target = query.trim().lowercase(java.util.Locale.forLanguageTag("pt-BR"))
        if (target.isBlank()) return false
        val nodes = root.findAccessibilityNodeInfosByText(query)
        for (node in nodes) {
            val label = (node.text?.toString() ?: node.contentDescription?.toString())
                .orEmpty().trim().lowercase(java.util.Locale.forLanguageTag("pt-BR"))
            if (label.contains(target) || target.contains(label).takeIf { label.isNotBlank() } == true) {
                var candidate: AccessibilityNodeInfo? = node
                var depth = 0
                while (candidate != null && depth < 6) {
                    if (candidate.isClickable && candidate.isEnabled) {
                        if (candidate.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
                    }
                    candidate = candidate.parent
                    depth++
                }
            }
        }
        return false
    }

    private fun typeIntoFocusedField(value: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val field = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
        if (!field.isEditable) return false
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value)
        }
        return field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }

    private fun screenDescription(): String {
        val root = rootInActiveWindow ?: return "Não consegui ler a tela atual."
        val output = mutableListOf<String>()
        fun walk(node: AccessibilityNodeInfo, depth: Int) {
            if (output.size >= 45 || depth > 12) return
            // Never read text typed into editable fields or password inputs.
            val label = if (node.isPassword || node.isEditable) {
                node.contentDescription?.toString().orEmpty().trim()
            } else {
                (node.text?.toString() ?: node.contentDescription?.toString()).orEmpty().trim()
            }
            if (label.isNotBlank()) output.add(label.take(140))
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                walk(child, depth + 1)
            }
        }
        walk(root, 0)
        return if (output.isEmpty()) "A tela não expôs textos acessíveis." else output.distinct().joinToString("; ")
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }
}
