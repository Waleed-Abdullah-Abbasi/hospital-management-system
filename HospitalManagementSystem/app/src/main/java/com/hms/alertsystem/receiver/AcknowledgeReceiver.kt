package com.hms.alertsystem.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.hms.alertsystem.repository.AlertRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AcknowledgeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alertId = intent.getStringExtra("alert_id") ?: return
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = AlertRepository()
                // In a real app, you'd get the current user ID from authentication
                val userId = "current_user_id" 
                repository.acknowledgeAlert(alertId, userId)
                
                // Show success feedback
                launch(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Alert acknowledged",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Failed to acknowledge alert",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
