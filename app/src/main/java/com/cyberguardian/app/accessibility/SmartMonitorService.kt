package com.cyberguardian.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

@AndroidEntryPoint
class SmartMonitorService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val recentMessages = mutableSetOf<String>()
    private val debounceDelay = 500L

    companion object {
        private const val TAG = "SmartMonitorService"
        private val _messageFlow = MutableSharedFlow<MessageData>(extraBufferCapacity = 10)
        val messageFlow = _messageFlow.asSharedFlow()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return

        val packageName = event.packageName?.toString() ?: return
        if (!isSupportedApp(packageName)) return

        Log.d(TAG, "Event received: ${event.eventType} from $packageName")

        when (event.eventType) {
            AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED -> {
                handleNotification(event)
            }
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> {
                handleWindowChange(event)
            }
        }
    }

    private fun handleNotification(event: AccessibilityEvent) {
        val text = event.text?.joinToString(" ") ?: return
        if (text.isBlank() || text.length < 5) return

        val packageName = event.packageName?.toString() ?: return
        
        Log.d(TAG, "Notification text: $text from $packageName")
        processMessage(text, packageName)
    }

    private fun handleWindowChange(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return
        
        // Check if there's text in the event itself
        val eventText = event.text?.joinToString(" ")
        if (!eventText.isNullOrBlank() && eventText.length > 5) {
            Log.d(TAG, "Window text: $eventText from $packageName")
            processMessage(eventText, packageName)
            return
        }

        // Fallback to scanning the window
        rootInActiveWindow?.let { root ->
            extractTextFromNode(root, packageName)
            root.recycle()
        }
    }

    private fun extractTextFromNode(node: AccessibilityNodeInfo, packageName: String) {
        try {
            // Check if this node has text content
            if (node.text != null && node.text.isNotBlank()) {
                val text = node.text.toString()
                if (text.length > 5 && isLikelyMessage(text)) {
                    Log.d(TAG, "Node text: $text from $packageName")
                    processMessage(text, packageName)
                }
            }

            // Check content description
            if (node.contentDescription != null && node.contentDescription.isNotBlank()) {
                val text = node.contentDescription.toString()
                if (text.length > 5 && isLikelyMessage(text)) {
                    Log.d(TAG, "Content desc: $text from $packageName")
                    processMessage(text, packageName)
                }
            }

            // Recursively check child nodes
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { child ->
                    extractTextFromNode(child, packageName)
                    child.recycle()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error extracting text from node", e)
        }
    }

    private fun isLikelyMessage(text: String): Boolean {
        // Filter out UI elements, timestamps, etc.
        val lowerText = text.lowercase()
        return !lowerText.matches(Regex("^\\d{1,2}:\\d{2}.*")) && // Not a timestamp
               !lowerText.contains("typing") &&
               !lowerText.contains("online") &&
               !lowerText.contains("last seen") &&
               text.split(" ").size > 1 // More than one word
    }

    private fun processMessage(text: String, packageName: String) {
        val messageKey = "$packageName:${text.hashCode()}"
        
        if (recentMessages.contains(messageKey)) {
            Log.d(TAG, "Duplicate message ignored: $text")
            return
        }
        
        recentMessages.add(messageKey)
        Log.i(TAG, "Processing message: $text from $packageName")
        
        serviceScope.launch {
            delay(debounceDelay)
            _messageFlow.emit(MessageData(text, packageName, System.currentTimeMillis()))
            Log.d(TAG, "Message emitted to flow")
            
            delay(5000)
            recentMessages.remove(messageKey)
        }
    }

    private fun isSupportedApp(packageName: String): Boolean {
        return packageName in listOf(
            "com.whatsapp",
            "com.facebook.orca",
            "com.instagram.android",
            "org.telegram.messenger",
            "com.snapchat.android"
        )
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.i(TAG, "SmartMonitorService connected")
    }

    override fun onInterrupt() {
        Log.w(TAG, "SmartMonitorService interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        Log.i(TAG, "SmartMonitorService destroyed")
    }
}

data class MessageData(
    val text: String,
    val packageName: String,
    val timestamp: Long
)
