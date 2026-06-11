package com.hms.alertsystem.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Alert(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val priority: Priority = Priority.MEDIUM,
    val department: String = "",
    val patientId: String? = null,
    val patientName: String? = null,
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val isRead: Boolean = false,
    val isAcknowledged: Boolean = false,
    val acknowledgedBy: String? = null,
    val acknowledgedAt: Timestamp? = null,
    val category: Category = Category.GENERAL,
    val metadata: Map<String, Any> = emptyMap()
) {
    enum class Priority {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }

    enum class Category {
        GENERAL,
        EMERGENCY,
        LAB_RESULT,
        MEDICATION,
        APPOINTMENT,
        SYSTEM,
        STAFF_ALERT
    }

    fun isCritical(): Boolean = priority == Priority.CRITICAL || priority == Priority.HIGH
    
    fun requiresImmediateAttention(): Boolean = 
        isCritical() && !isAcknowledged
}
