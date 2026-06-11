package com.hms.alertsystem.model

import com.google.firebase.firestore.DocumentId

data class User(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: Role = Role.STAFF,
    val department: String = "",
    val phone: String? = null,
    val isActive: Boolean = true,
    val notificationPreferences: NotificationPreferences = NotificationPreferences(),
    val createdAt: com.google.firebase.Timestamp? = null,
    val lastLoginAt: com.google.firebase.Timestamp? = null
) {
    enum class Role {
        DOCTOR,
        NURSE,
        ADMIN,
        STAFF,
        RECEPTIONIST,
        LAB_TECHNICIAN
    }

    data class NotificationPreferences(
        val enableCriticalAlerts: Boolean = true,
        val enableRegularAlerts: Boolean = true,
        val enableInfoAlerts: Boolean = false,
        val soundEnabled: Boolean = true,
        val vibrationEnabled: Boolean = true,
        val quietHoursStart: Int? = null, // 24-hour format (e.g., 22 for 10 PM)
        val quietHoursEnd: Int? = null     // 24-hour format (e.g., 7 for 7 AM)
    )

    fun canReceiveAlert(priority: Alert.Priority): Boolean {
        return when (priority) {
            Alert.Priority.CRITICAL, Alert.Priority.HIGH -> 
                enableCriticalAlerts
            Alert.Priority.MEDIUM -> 
                enableRegularAlerts
            Alert.Priority.LOW -> 
                enableInfoAlerts
        }
    }
}
