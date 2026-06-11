package com.hms.alertsystem.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.hms.alertsystem.R
import com.hms.alertsystem.ui.MainActivity
import com.hms.alertsystem.util.AlertColorHelper

class FCMNotificationService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Send the new token to your server if needed
        sendRegistrationToServer(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        
        message.notification?.let { notification ->
            handleNotification(
                title = notification.title ?: "Hospital Alert",
                body = notification.body ?: "",
                priority = notification.priority ?: "MEDIUM",
                imageUrl = notification.imageUrl?.toString(),
                data = message.data
            )
        }
        
        // Handle data payload even if notification is present
        if (message.data.isNotEmpty()) {
            handleDataPayload(message.data)
        }
    }

    private fun handleNotification(
        title: String,
        body: String,
        priority: String,
        imageUrl: String?,
        data: Map<String, String>
    ) {
        val notificationId = System.currentTimeMillis().toInt()
        val alertPriority = parsePriority(priority)
        val channelId = getChannelForPriority(alertPriority)
        
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("alert_id", data["alert_id"])
            putExtra("alert_type", data["alert_type"])
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(getNotificationPriority(alertPriority))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setColor(AlertColorHelper.getPriorityColor(this, alertPriority))
            .setVibrationPattern(longArrayOf(0, 1000, 500, 1000))
        
        // Add big picture style if image URL is provided
        imageUrl?.let { url ->
            // In production, download and set the bitmap
            // For now, we'll skip this for simplicity
        }
        
        // Add actions for critical alerts
        if (alertPriority == com.hms.alertsystem.model.Alert.Priority.CRITICAL) {
            val acknowledgeIntent = Intent(this, AcknowledgeReceiver::class.java).apply {
                putExtra("alert_id", data["alert_id"])
                action = "ACKNOWLEDGE_ALERT"
            }
            
            val acknowledgePendingIntent = PendingIntent.getBroadcast(
                this,
                notificationId,
                acknowledgeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            notificationBuilder.addAction(
                R.drawable.ic_check,
                "Acknowledge",
                acknowledgePendingIntent
            )
        }
        
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notificationBuilder.build())
    }

    private fun handleDataPayload(data: Map<String, String>) {
        // Handle silent notifications or background data updates
        val alertType = data["alert_type"]
        val alertId = data["alert_id"]
        
        // You can trigger local database updates here
        // or perform other background tasks
    }

    private fun parsePriority(priority: String): com.hms.alertsystem.model.Alert.Priority {
        return when (priority.uppercase()) {
            "CRITICAL" -> com.hms.alertsystem.model.Alert.Priority.CRITICAL
            "HIGH" -> com.hms.alertsystem.model.Alert.Priority.HIGH
            "LOW" -> com.hms.alertsystem.model.Alert.Priority.LOW
            else -> com.hms.alertsystem.model.Alert.Priority.MEDIUM
        }
    }

    private fun getChannelForPriority(priority: com.hms.alertsystem.model.Alert.Priority): String {
        return when (priority) {
            com.hms.alertsystem.model.Alert.Priority.CRITICAL,
            com.hms.alertsystem.model.Alert.Priority.HIGH -> 
                com.hms.alertsystem.AlertApplication.CRITICAL_ALERTS_CHANNEL
            com.hms.alertsystem.model.Alert.Priority.MEDIUM -> 
                com.hms.alertsystem.AlertApplication.REGULAR_ALERTS_CHANNEL
            com.hms.alertsystem.model.Alert.Priority.LOW -> 
                com.hms.alertsystem.AlertApplication.INFO_CHANNEL
        }
    }

    private fun getNotificationPriority(priority: com.hms.alertsystem.model.Alert.Priority): Int {
        return when (priority) {
            com.hms.alertsystem.model.Alert.Priority.CRITICAL -> 
                NotificationCompat.PRIORITY_MAX
            com.hms.alertsystem.model.Alert.Priority.HIGH -> 
                NotificationCompat.PRIORITY_HIGH
            com.hms.alertsystem.model.Alert.Priority.MEDIUM -> 
                NotificationCompat.PRIORITY_DEFAULT
            com.hms.alertsystem.model.Alert.Priority.LOW -> 
                NotificationCompat.PRIORITY_LOW
        }
    }

    private fun sendRegistrationToServer(token: String) {
        // TODO: Send token to your server for device registration
        // This allows you to send targeted notifications to specific users/devices
    }
}
