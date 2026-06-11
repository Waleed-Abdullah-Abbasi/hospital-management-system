package com.hms.alertsystem.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.hms.alertsystem.databinding.ActivityMainBinding
import com.hms.alertsystem.util.NotificationPermissionHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: AlertAdapter

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val notificationGranted = permissions[Manifest.permission.POST_NOTIFICATIONS] ?: true
        
        if (notificationGranted) {
            Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show()
        } else {
            showPermissionDeniedMessage()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupRecyclerView()
        setupViewModel()
        setupSwipeRefresh()
        checkNotificationPermission()
        observeAlerts()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Hospital Alerts"
        supportActionBar?.subtitle = "Real-time Notification System"
    }

    private fun setupRecyclerView() {
        adapter = AlertAdapter(
            onAlertClick = { alert ->
                // Navigate to alert detail
                openAlertDetail(alert.id)
            },
            onAcknowledgeClick = { alert ->
                viewModel.acknowledgeAlert(alert.id)
            }
        )
        
        binding.recyclerViewAlerts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
            setHasFixedSize(true)
        }
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshAlerts()
        }
        
        // Set color scheme for swipe refresh
        binding.swipeRefresh.setColorSchemeResources(
            android.R.color.holo_blue_bright,
            android.R.color.holo_green_light,
            android.R.color.holo_orange_light,
            android.R.color.holo_red_light
        )
    }

    private fun checkNotificationPermission() {
        if (!NotificationPermissionHelper.isNotificationPermissionGranted(this)) {
            requestNotificationPermission()
        }
    }

    private fun requestNotificationPermission() {
        val permissions = NotificationPermissionHelper.getRequiredPermissions()
        if (permissions.isNotEmpty()) {
            requestPermissionLauncher.launch(permissions)
        }
    }

    private fun showPermissionDeniedMessage() {
        Snackbar.make(
            binding.root,
            "Notification permission is required for hospital alerts",
            Snackbar.LENGTH_LONG
        ).setAction("Settings") {
            // Open app settings
        }.show()
    }

    private fun observeAlerts() {
        viewModel.alerts.observe(this) { result ->
            binding.swipeRefresh.isRefreshing = false
            
            result.onSuccess { alerts ->
                adapter.submitList(alerts)
                
                if (alerts.isEmpty()) {
                    binding.emptyState.visibility = View.VISIBLE
                    binding.recyclerViewAlerts.visibility = View.GONE
                } else {
                    binding.emptyState.visibility = View.GONE
                    binding.recyclerViewAlerts.visibility = View.VISIBLE
                }
            }
            
            result.onError { error ->
                Toast.makeText(
                    this,
                    "Error loading alerts: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading && !binding.swipeRefresh.isRefreshing) {
                binding.progressBar.visibility = View.VISIBLE
            } else {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun openAlertDetail(alertId: String) {
        // TODO: Implement navigation to AlertDetailActivity
        Toast.makeText(this, "Opening alert: $alertId", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter -> {
                showFilterDialog()
                true
            }
            R.id.action_settings -> {
                openSettings()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showFilterDialog() {
        // TODO: Implement filter dialog
        Toast.makeText(this, "Filter alerts", Toast.LENGTH_SHORT).show()
    }

    private fun openSettings() {
        // TODO: Implement settings screen
        Toast.makeText(this, "Opening settings", Toast.LENGTH_SHORT).show()
    }
}
