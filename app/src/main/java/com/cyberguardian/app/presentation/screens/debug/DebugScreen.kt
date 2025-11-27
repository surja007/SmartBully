package com.cyberguardian.app.presentation.screens.debug

import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cyberguardian.app.accessibility.MessageData
import com.cyberguardian.app.accessibility.SmartMonitorService
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugScreen() {
    val context = LocalContext.current
    var messages by remember { mutableStateOf(listOf<MessageData>()) }
    var isServiceEnabled by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isServiceEnabled = isAccessibilityServiceEnabled(context)
        
        SmartMonitorService.messageFlow.collectLatest { message ->
            messages = (listOf(message) + messages).take(20)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Debug - Accessibility Service") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Service Status: ${if (isServiceEnabled) "ENABLED" else "DISABLED"}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Messages detected: ${messages.size}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Text(
                "Recent Messages:",
                style = MaterialTheme.typography.titleMedium
            )

            if (messages.isEmpty()) {
                Card {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    ) {
                        Text(
                            "No messages detected yet. Try sending a message in WhatsApp or other supported apps.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(messages) { message ->
                        MessageCard(message)
                    }
                }
            }
        }
    }
}

@Composable
fun MessageCard(message: MessageData) {
    val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    
    Card {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    message.packageName.substringAfterLast("."),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    dateFormat.format(Date(message.timestamp)),
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                message.text,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun isAccessibilityServiceEnabled(context: Context): Boolean {
    val serviceName = "${context.packageName}/${SmartMonitorService::class.java.name}"
    val enabledServices = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    )
    return enabledServices?.contains(serviceName) == true
}