package com.hms.alertsystem.util

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import com.hms.alertsystem.model.Alert

object AlertColorHelper {

    fun getPriorityColor(context: Context, priority: Alert.Priority): Int {
        return when (priority) {
            Alert.Priority.CRITICAL -> Color.parseColor("#FF0000") // Red
            Alert.Priority.HIGH -> Color.parseColor("#FF6B35") // Orange
            Alert.Priority.MEDIUM -> Color.parseColor("#FFC107") // Amber
            Alert.Priority.LOW -> Color.parseColor("#4CAF50") // Green
        }
    }

    fun getCategoryIcon(category: Alert.Category): String {
        return when (category) {
            Alert.Category.EMERGENCY -> "🚨"
            Alert.Category.LAB_RESULT -> "🔬"
            Alert.Category.MEDICATION -> "💊"
            Alert.Category.APPOINTMENT -> "📅"
            Alert.Category.STAFF_ALERT -> "👥"
            Alert.Category.SYSTEM -> "⚙️"
            Alert.Category.GENERAL -> "📢"
        }
    }

    fun getPriorityLabel(priority: Alert.Priority): String {
        return when (priority) {
            Alert.Priority.CRITICAL -> "CRITICAL"
            Alert.Priority.HIGH -> "HIGH"
            Alert.Priority.MEDIUM -> "MEDIUM"
            Alert.Priority.LOW -> "LOW"
        }
    }

    fun createPriorityBadge(context: Context, priority: Alert.Priority): GradientDrawable {
        val drawable = GradientDrawable()
        drawable.shape = GradientDrawable.RECTANGLE
        drawable.cornerRadius = 12f
        drawable.setColor(getPriorityColor(context, priority))
        return drawable
    }
}
