package com.hms.alertsystem.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.hms.alertsystem.model.Alert
import com.hms.alertsystem.repository.AlertRepository
import com.hms.alertsystem.util.Result
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AlertRepository(FirebaseFirestore.getInstance())
    
    private val _alerts = MutableLiveData<Result<List<Alert>>>()
    val alerts: LiveData<Result<List<Alert>>> = _alerts
    
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        loadAlerts()
    }

    fun loadAlerts() {
        viewModelScope.launch {
            _isLoading.value = true
            
            repository.getAllAlerts()
                .catch { exception ->
                    _alerts.value = Result.Error(exception as Exception, "Failed to load alerts")
                    _isLoading.value = false
                }
                .collect { alertList ->
                    _alerts.value = Result.Success(alertList)
                    _isLoading.value = false
                }
        }
    }

    fun refreshAlerts() {
        loadAlerts()
    }

    fun acknowledgeAlert(alertId: String) {
        viewModelScope.launch {
            // In a real app, get the current user ID from authentication
            val userId = "current_user_id"
            val result = repository.acknowledgeAlert(alertId, userId)
            
            result.onSuccess {
                // Alert acknowledged successfully
                // The real-time listener will update the UI automatically
            }.onFailure { error ->
                // Handle error
                _alerts.value = Result.Error(error, "Failed to acknowledge alert")
            }
        }
    }

    fun markAsRead(alertId: String) {
        viewModelScope.launch {
            repository.markAsRead(alertId)
        }
    }

    fun filterByPriority(priority: Alert.Priority) {
        viewModelScope.launch {
            _isLoading.value = true
            
            repository.getAlertsByPriority(priority)
                .catch { exception ->
                    _alerts.value = Result.Error(exception as Exception, "Failed to filter alerts")
                    _isLoading.value = false
                }
                .collect { alertList ->
                    _alerts.value = Result.Success(alertList)
                    _isLoading.value = false
                }
        }
    }

    fun showCriticalAlertsOnly() {
        filterByPriority(Alert.Priority.CRITICAL)
    }

    fun showAllAlerts() {
        loadAlerts()
    }
}
