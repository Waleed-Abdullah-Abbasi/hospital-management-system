package com.hms.alertsystem.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hms.alertsystem.databinding.ItemAlertBinding
import com.hms.alertsystem.model.Alert
import com.hms.alertsystem.util.AlertColorHelper
import java.text.SimpleDateFormat
import java.util.*

class AlertAdapter(
    private val onAlertClick: (Alert) -> Unit,
    private val onAcknowledgeClick: (Alert) -> Unit
) : ListAdapter<Alert, AlertAdapter.AlertViewHolder>(AlertDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertViewHolder {
        val binding = ItemAlertBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AlertViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AlertViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AlertViewHolder(
        private val binding: ItemAlertBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onAlertClick(getItem(position))
                }
            }

            binding.buttonAcknowledge.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onAcknowledgeClick(getItem(position))
                }
            }
        }

        fun bind(alert: Alert) {
            binding.apply {
                textViewTitle.text = alert.title
                textViewMessage.text = alert.message
                textViewDepartment.text = alert.department
                textViewPriority.text = AlertColorHelper.getPriorityLabel(alert.priority)
                textViewCategory.text = "${AlertColorHelper.getCategoryIcon(alert.category)} ${alert.category.name}"
                
                // Format the date
                alert.createdAt?.let { timestamp ->
                    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                    textViewTime.text = dateFormat.format(timestamp.toDate())
                } ?: run {
                    textViewTime.text = "Unknown time"
                }

                // Set priority color
                val context = root.context
                textViewPriority.setTextColor(AlertColorHelper.getPriorityColor(context, alert.priority))
                
                // Show/hide acknowledge button based on status
                if (alert.isAcknowledged) {
                    buttonAcknowledge.visibility = android.view.View.GONE
                    textViewStatus.visibility = android.view.View.VISIBLE
                    textViewStatus.text = "✓ Acknowledged"
                } else {
                    buttonAcknowledge.visibility = android.view.View.VISIBLE
                    textViewStatus.visibility = android.view.View.GONE
                    
                    // Enable acknowledge button only for critical/high priority
                    buttonAcknowledge.isEnabled = alert.isCritical()
                }

                // Set read/unread indicator
                if (alert.isRead) {
                    cardView.alpha = 0.6f
                } else {
                    cardView.alpha = 1.0f
                    // Add unread indicator
                    viewUnreadIndicator.visibility = android.view.View.VISIBLE
                }

                // Show patient info if available
                if (!alert.patientName.isNullOrEmpty()) {
                    textViewPatientInfo.visibility = android.view.View.VISIBLE
                    textViewPatientInfo.text = "Patient: ${alert.patientName}"
                } else {
                    textViewPatientInfo.visibility = android.view.View.GONE
                }
            }
        }
    }

    class AlertDiffCallback : DiffUtil.ItemCallback<Alert>() {
        override fun areItemsTheSame(oldItem: Alert, newItem: Alert): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Alert, newItem: Alert): Boolean {
            return oldItem == newItem
        }
    }
}
