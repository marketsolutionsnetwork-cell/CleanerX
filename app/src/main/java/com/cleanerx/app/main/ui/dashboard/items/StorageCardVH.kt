package com.cleanerx.app.main.ui.dashboard.items

import android.content.res.ColorStateList
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.DashboardStorageItemBinding
import com.cleanerx.app.main.ui.dashboard.DashboardAdapter
import java.text.SimpleDateFormat
import java.util.*

class StorageCardVH(parent: ViewGroup) :
    DashboardAdapter.BaseVH<StorageCardVH.Item, DashboardStorageItemBinding>(
        R.layout.dashboard_storage_item,
        parent
    ) {

    override val viewBinding = lazy { DashboardStorageItemBinding.bind(itemView) }

    override val onBindData: DashboardStorageItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        // Update UI elements
        updateTextViews(item)
        setClickListeners(item)
        updateUIState(item)
        updateStorageVisual(item)
    }

    private fun DashboardStorageItemBinding.updateStorageVisual(item: Item) {
        // Instead of using a progress bar, we'll update text colors and display
        // based on storage status

        // Update percentage text color
        storagePercent.setTextColor(
            when {
                item.percentUsed >= 90 -> ContextCompat.getColor(context, R.color.storage_critical)
                item.percentUsed >= 75 -> ContextCompat.getColor(context, R.color.storage_warning)
                else -> ContextCompat.getColor(context, R.color.colorPrimary)
            }
        )

        // We can't show a visual bar without the usage_bar View
        // Instead, we'll rely on text and status indicators
    }

    private fun DashboardStorageItemBinding.updateTextViews(item: Item) {
        // Used storage
        storageUsed.text = context.getString(
            R.string.storage_used_format,
            item.usedFormatted,
            item.totalFormatted
        )

        // Free storage
        storageFree.text = context.getString(R.string.storage_free_format, item.freeFormatted)

        // Percentage
        storagePercent.text = "${item.percentUsed}%"

        // Info text
        storageInfo.text = context.getString(
            R.string.storage_available_format,
            item.availablePercent
        )

        // Status text view (not a Chip anymore)
        storageStatusChip.apply {
            text = when (item.status) {
                StorageStatus.CRITICAL -> context.getString(R.string.storage_status_critical)
                StorageStatus.WARNING -> context.getString(R.string.storage_status_warning)
                StorageStatus.NORMAL -> context.getString(R.string.storage_status_normal)
            }

            // Set background color for TextView
            backgroundTintList = ColorStateList.valueOf(
                when (item.status) {
                    StorageStatus.CRITICAL -> ContextCompat.getColor(context, R.color.storage_critical_light)
                    StorageStatus.WARNING -> ContextCompat.getColor(context, R.color.storage_warning_light)
                    StorageStatus.NORMAL -> ContextCompat.getColor(context, R.color.storage_normal_light)
                }
            )

            // Set text color
            setTextColor(
                when (item.status) {
                    StorageStatus.CRITICAL -> ContextCompat.getColor(context, R.color.storage_critical)
                    StorageStatus.WARNING -> ContextCompat.getColor(context, R.color.storage_warning)
                    StorageStatus.NORMAL -> ContextCompat.getColor(context, R.color.colorPrimary)
                }
            )
        }
    }

    private fun DashboardStorageItemBinding.setClickListeners(item: Item) {
        // Card click
        root.setOnClickListener { item.onClick() }

        // Refresh button
        refreshButton.setOnClickListener {
            item.onRefresh()
            // Temporary disable button for feedback
            refreshButton.isEnabled = false
            refreshButton.postDelayed({
                refreshButton.isEnabled = true
            }, 2000)
        }

        // Quick action buttons
        cleanupButton.setOnClickListener { item.onQuickCleanup() }
        detailsButton.setOnClickListener { item.onViewDetails() }

        // Quick cleanup button in warning section (if exists in binding)
        try {
            val quickCleanupBtn = root.findViewById<com.google.android.material.button.MaterialButton>(R.id.quickCleanupBtn)
            quickCleanupBtn?.setOnClickListener { item.onQuickCleanup() }
        } catch (e: Exception) {
            // Button doesn't exist in layout
        }
    }

    private fun DashboardStorageItemBinding.updateUIState(item: Item) {
        // Show/hide quick actions based on storage level
        // Note: quickActionsGroup might not exist in binding if it's gone in XML
        try {
            val quickActionsGroup = root.findViewById<android.view.ViewGroup>(R.id.quickActionsGroup)
            quickActionsGroup?.isVisible = item.percentUsed >= 75
        } catch (e: Exception) {
            // View doesn't exist
        }

        // Update button text based on storage level
        cleanupButton.text = if (item.percentUsed >= 90) {
            context.getString(R.string.storage_emergency_cleanup)
        } else {
            context.getString(R.string.storage_quick_cleanup)
        }

        // Update last updated time
        lastUpdated.text = item.lastUpdated

        // Set title based on storage type
        storageTitle.text = when (item.storageType) {
            StorageType.INTERNAL -> context.getString(R.string.storage_internal)
            StorageType.EXTERNAL -> context.getString(R.string.storage_external)
            StorageType.SYSTEM -> context.getString(R.string.storage_system)
        }

        // Update storage type indicator icon
        storageTypeIndicator.setImageResource(
            when (item.storageType) {
                StorageType.INTERNAL -> R.drawable.ic_baseline_storage_24
                StorageType.EXTERNAL -> R.drawable.ic_baseline_sd_card_24
                StorageType.SYSTEM -> R.drawable.ic_baseline_system_24
            }
        )

        // Set tint color for storage type indicator
        storageTypeIndicator.imageTintList = ColorStateList.valueOf(
            when (item.status) {
                StorageStatus.CRITICAL -> ContextCompat.getColor(context, R.color.storage_critical)
                StorageStatus.WARNING -> ContextCompat.getColor(context, R.color.storage_warning)
                StorageStatus.NORMAL -> ContextCompat.getColor(context, R.color.colorPrimary)
            }
        )
    }

    data class Item(
        val storageType: StorageType,
        val total: Long,
        val used: Long,
        val free: Long,
        val percentUsed: Int,
        val lastUpdated: String = getCurrentTime(),
        val isLoading: Boolean = false,
        val onClick: () -> Unit = {},
        val onLongClick: () -> Unit = {},
        val onRefresh: () -> Unit = {},
        val onQuickCleanup: () -> Unit = {},
        val onViewDetails: () -> Unit = {},
    ) : DashboardAdapter.Item {

        override val stableId: Long = storageType.hashCode().toLong()

        val availablePercent: Int = 100 - percentUsed
        val totalFormatted: String = formatSize(total)
        val usedFormatted: String = formatSize(used)
        val freeFormatted: String = formatSize(free)

        // Storage status
        val status: StorageStatus = when {
            percentUsed >= 90 -> StorageStatus.CRITICAL
            percentUsed >= 75 -> StorageStatus.WARNING
            else -> StorageStatus.NORMAL
        }

        companion object {
            fun formatSize(bytes: Long): String {
                return when {
                    bytes <= 0 -> "0 B"
                    bytes < 1024 -> "$bytes B"
                    bytes < 1024 * 1024 -> String.format("%.1f KB", bytes / 1024.0)
                    bytes < 1024 * 1024 * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024))
                    bytes < 1024L * 1024 * 1024 * 1024 -> String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024))
                    else -> String.format("%.1f TB", bytes / (1024.0 * 1024 * 1024 * 1024))
                }
            }

            fun getCurrentTime(): String {
                return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            }
        }
    }

    enum class StorageType {
        INTERNAL,
        EXTERNAL,
        SYSTEM
    }

    enum class StorageStatus {
        NORMAL,
        WARNING,
        CRITICAL
    }
}