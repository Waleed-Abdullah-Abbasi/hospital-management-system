package com.hms.alertsystem.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.hms.alertsystem.model.Alert
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AlertRepository(private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private val alertsCollection = db.collection("alerts")

    /**
     * Get all alerts as a Flow for real-time updates
     */
    fun getAllAlerts(): Flow<List<Alert>> = callbackFlow {
        val subscription = alertsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val alerts = snapshot?.toObjects(Alert::class.java) ?: emptyList()
                trySend(alerts)
            }

        awaitClose { subscription.remove() }
    }

    /**
     * Get alerts filtered by priority
     */
    fun getAlertsByPriority(priority: Alert.Priority): Flow<List<Alert>> = callbackFlow {
        val subscription = alertsCollection
            .whereEqualTo("priority", priority.name)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val alerts = snapshot?.toObjects(Alert::class.java) ?: emptyList()
                trySend(alerts)
            }

        awaitClose { subscription.remove() }
    }

    /**
     * Get unread alerts for a specific user
     */
    fun getUnreadAlerts(userId: String): Flow<List<Alert>> = callbackFlow {
        val subscription = alertsCollection
            .whereEqualTo("isRead", false)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val alerts = snapshot?.toObjects(Alert::class.java) ?: emptyList()
                trySend(alerts)
            }

        awaitClose { subscription.remove() }
    }

    /**
     * Get critical and high priority alerts
     */
    fun getCriticalAlerts(): Flow<List<Alert>> = callbackFlow {
        val subscription = alertsCollection
            .whereIn("priority", listOf("CRITICAL", "HIGH"))
            .whereEqualTo("isAcknowledged", false)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val alerts = snapshot?.toObjects(Alert::class.java) ?: emptyList()
                trySend(alerts)
            }

        awaitClose { subscription.remove() }
    }

    /**
     * Create a new alert
     */
    suspend fun createAlert(alert: Alert): Result<String> {
        return try {
            val docRef = alertsCollection.document()
            val newAlert = alert.copy(id = docRef.id)
            docRef.set(newAlert).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Mark alert as read
     */
    suspend fun markAsRead(alertId: String): Result<Unit> {
        return try {
            alertsCollection.document(alertId)
                .update("isRead", true)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Acknowledge an alert
     */
    suspend fun acknowledgeAlert(alertId: String, userId: String): Result<Unit> {
        return try {
            val updates = hashMapOf<String, Any>(
                "isAcknowledged" to true,
                "acknowledgedBy" to userId,
                "acknowledgedAt" to com.google.firebase.Timestamp.now()
            )
            alertsCollection.document(alertId)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete an alert
     */
    suspend fun deleteAlert(alertId: String): Result<Unit> {
        return try {
            alertsCollection.document(alertId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get a single alert by ID
     */
    suspend fun getAlertById(alertId: String): Alert? {
        return try {
            alertsCollection.document(alertId)
                .get()
                .await()
                ?.toObject(Alert::class.java)
        } catch (e: Exception) {
            null
        }
    }
}
