package com.cyberguardian.app.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.cyberguardian.app.SmartBullyApp
import com.cyberguardian.app.R
import com.cyberguardian.app.domain.model.BullyingEvent
import com.cyberguardian.app.domain.model.SeverityLevel
import com.cyberguardian.app.presentation.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun showAlert(event: BullyingEvent) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, SmartBullyApp.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getTitleForSeverity(event.severityLevel))
            .setContentText(getMessageForType(event.type))
            .setPriority(getPriorityForSeverity(event.severityLevel))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(event.id.toInt(), notification)
    }

    private fun getTitleForSeverity(severity: SeverityLevel): String {
        return when (severity) {
            SeverityLevel.HIGH -> "⚠️ High Severity Alert"
            SeverityLevel.MEDIUM -> "⚡ Potential Cyberbullying Detected"
            SeverityLevel.LOW -> "ℹ️ Concerning Content Detected"
        }
    }

    private fun getMessageForType(type: String): String {
        return when (type) {
            "threat" -> "Threatening language detected in a message"
            "harassment" -> "Harassment detected in a message"
            "hate_speech" -> "Hate speech detected in a message"
            "severe_toxic" -> "Severe toxic content detected"
            "insult" -> "Insulting language detected"
            else -> "Potentially harmful content detected"
        }
    }

    private fun getPriorityForSeverity(severity: SeverityLevel): Int {
        return when (severity) {
            SeverityLevel.HIGH -> NotificationCompat.PRIORITY_MAX
            SeverityLevel.MEDIUM -> NotificationCompat.PRIORITY_HIGH
            SeverityLevel.LOW -> NotificationCompat.PRIORITY_DEFAULT
        }
    }
}
