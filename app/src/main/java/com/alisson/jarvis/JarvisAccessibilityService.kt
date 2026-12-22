package com.alisson.jarvis

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class JarvisAccessibilityService : AccessibilityService() {
    companion object {
        const val ACTION_BACK = "back"
        const val ACTION_HOME = "home"
        const val ACTION_RECENTS = "recents"
        const val ACTION_NOTIFICATIONS = "notifications"
        @Volatile private var instance: JarvisAccessibilityService? = null

        fun perform(action: String): Boolean {
            val service = instance ?: return false
            val globalAction = when (action) {
                ACTION_BACK -> AccessibilityService.GLOBAL_ACTION_BACK
                ACTION_HOME -> AccessibilityService.GLOBAL_ACTION_HOME
                ACTION_RECENTS -> AccessibilityService.GLOBAL_ACTION_RECENTS
                ACTION_NOTIFICATIONS -> AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS
                else -> return false
            }
            return service.performGlobalAction(globalAction)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }
}