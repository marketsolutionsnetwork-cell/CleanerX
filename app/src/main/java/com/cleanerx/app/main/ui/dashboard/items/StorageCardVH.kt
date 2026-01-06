package com.cleanerx.app.main.ui.dashboard.items

import android.view.ViewGroup
import androidx.core.view.isVisible
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.DashboardStorageItemBinding
import com.cleanerx.app.main.ui.dashboard.DashboardAdapter
import kotlin.math.pow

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
        // Update progress bar
        storageProgress.progress = item.percentUsed

        // Update text views
        storageUsed.text = "Used: ${item.usedFormatted}"
        storageFree.text = "Free: ${item.freeFormatted}"
        storagePercent.text = "${item.percentUsed}%"

        // Set click listeners
        root.setOnClickListener { item.onClick() }
        refreshButton.setOnClickListener { item.onRefresh() }

        // اگر loadingIndicator ندارید، این خط را کامنت کنید
        // loadingIndicator.isVisible = item.isLoading
        // storageProgress.isVisible = !item.isLoading
    }

    data class Item(
        val total: Long,
        val used: Long,
        val free: Long,
        val percentUsed: Int,
        val isLoading: Boolean = false,
        val onClick: () -> Unit = {},
        val onRefresh: () -> Unit = {},
    ) : DashboardAdapter.Item {
        override val stableId: Long = this.javaClass.hashCode().toLong()

        val usedFormatted: String = formatSize(used)
        val freeFormatted: String = formatSize(free)

        companion object {
            fun formatSize(bytes: Long): String {
                if (bytes <= 0) return "0 B"
                val units = arrayOf("B", "KB", "MB", "GB", "TB")
                val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
                return String.format("%.1f %s",
                    bytes / 1024.0.pow(digitGroups.toDouble()),
                    units[digitGroups]
                )
            }
        }
    }
}