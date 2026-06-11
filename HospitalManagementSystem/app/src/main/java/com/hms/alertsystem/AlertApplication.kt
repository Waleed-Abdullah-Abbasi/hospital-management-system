package com.hms.alertsystem

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.firebase.firestore.FirebaseFirestore

class AlertApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Initialize Firebase Firestore
        FirebaseFirestore.getInstance().firebaseSettings = 
            FirebaseFirestore.Settings.Builder()
                .setPersistenceEnabled(true)
                .build()
        
        // Create notification channels for Android O and above
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)
            
            // Critical Alerts Channel - For emergency medical alerts
            val criticalChannel = NotificationChannel(
                CRITICAL_ALERTS_CHANNEL,
                "Critical Medical Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Emergency medical notifications requiring immediate attention"
                enableVibration(true)
                enableLights(true)
                lightColor = android.graphics.Color.RED
            }
            
            // Regular Alerts Channel - For general hospital notifications
            val regularChannel = NotificationChannel(
                REGULAR_ALERTS_CHANNEL,
                "Regular Hospital Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General hospital notifications and updates"
                enableVibration(true)
            }
            
            // Info Channel - For informational messages
            val infoChannel = NotificationChannel(
                INFO_CHANNEL,
                "Information",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Informational messages and updates"
            }
            
            notificationManager.createNotificationChannels(
                listOf(criticalChannel, regularChannel, infoChannel)
            )
        }
    }

    companion object {
        const val CRITICAL_ALERTS_CHANNEL = "critical_alerts_channel"
        const val REGULAR_ALERTS_CHANNEL = "regular_alerts_channel"
        const val INFO_CHANNEL = "info_channel"
    }
}
