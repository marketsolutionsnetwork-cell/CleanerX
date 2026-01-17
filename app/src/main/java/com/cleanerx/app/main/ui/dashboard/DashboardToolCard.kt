package com.cleanerx.app.main.ui.dashboard

import android.view.ViewGroup
import androidx.core.view.isGone
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.cleanerx.app.R
import com.cleanerx.app.common.dpToPx
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.databinding.DashboardToolCardBinding
import com.cleanerx.app.main.core.SDMTool

class DashboardToolCard(parent: ViewGroup) :
    DashboardAdapter.BaseVH<DashboardToolCard.Item, DashboardToolCardBinding>(
        R.layout.dashboard_tool_card,
        parent
    ) {

    override val viewBinding = lazy { DashboardToolCardBinding.bind(itemView) }

    override val onBindData: DashboardToolCardBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->

        // Set icon and title based on tool type
        icon.setImageResource(
            when (item.toolType) {
                SDMTool.Type.CORPSEFINDER -> R.drawable.ic_baseline_ghost_24
                SDMTool.Type.SYSTEMCLEANER -> R.drawable.ic_baseline_view_list_24
                SDMTool.Type.APPCLEANER -> R.drawable.ic_scan_24dp  // Updated to new icon
                SDMTool.Type.DEDUPLICATOR -> R.drawable.ic_content_duplicate_24
                SDMTool.Type.APPCONTROL -> R.drawable.ic_baseline_admin_panel_settings_24
                SDMTool.Type.ANALYZER -> R.drawable.ic_baseline_analytics_24
            }
        )

        title.setText(
            when (item.toolType) {
                SDMTool.Type.CORPSEFINDER -> R.string.corpsefinder_tool_name
                SDMTool.Type.SYSTEMCLEANER -> R.string.systemcleaner_tool_name
                SDMTool.Type.APPCLEANER -> R.string.appcleaner_tool_name
                SDMTool.Type.DEDUPLICATOR -> R.string.deduplicator_tool_name
                SDMTool.Type.APPCONTROL -> R.string.appcontrol_tool_name
                SDMTool.Type.ANALYZER -> R.string.analyzer_tool_name
            }
        )

        description.apply {
            setText(
                when (item.toolType) {
                    SDMTool.Type.CORPSEFINDER -> R.string.corpsefinder_explanation_short
                    SDMTool.Type.SYSTEMCLEANER -> R.string.systemcleaner_explanation_short
                    SDMTool.Type.APPCLEANER -> R.string.appcleaner_explanation_short
                    SDMTool.Type.DEDUPLICATOR -> R.string.deduplicator_explanation_short
                    SDMTool.Type.APPCONTROL -> R.string.appcontrol_explanation_short
                    SDMTool.Type.ANALYZER -> R.string.analyzer_explanation_short
                }
            )
            isGone = item.progress != null || item.result != null
        }

        toolLoadingIndicator.isGone = !item.isInitializing

        activityContainer.isGone = item.progress == null && item.result == null
        statusPrimary.isVisible = item.progress == null && item.result != null
        statusSecondary.isVisible = item.progress == null && item.result != null

        // Handle progress or result display
        if (item.progress != null) {
            // Show progress bar and hide result texts
            progressBar.isVisible = true
            progressText.isVisible = true
            statusPrimary.isVisible = false
            statusSecondary.isVisible = false

            // Update progress bar
            when (item.progress.count) {
                is Progress.Count.Percent -> {
                    val count = item.progress.count as Progress.Count.Percent
                    progressBar.progress = count.current.toInt()
                    progressBar.max = count.max.toInt()
                    progressText.text = count.displayValue(context)
                }
                is Progress.Count.Counter -> {
                    val count = item.progress.count as Progress.Count.Counter
                    progressBar.progress = count.current.toInt()
                    progressBar.max = count.max.toInt()
                    progressText.text = count.displayValue(context)
                }
                is Progress.Count.Indeterminate -> {
                    progressBar.isIndeterminate = true
                    progressText.text = ""
                }
                else -> {
                    progressBar.isVisible = false
                    progressText.isVisible = false
                }
            }

            // Update status texts from progress data
            statusPrimary.text = item.progress.primary.get(context)
            statusSecondary.text = item.progress.secondary.get(context)

        } else if (item.result != null) {
            // Hide progress bar and show result texts
            progressBar.isVisible = false
            progressText.isVisible = false
            statusPrimary.isVisible = true
            statusSecondary.isVisible = true

            statusPrimary.text = item.result.primaryInfo.get(context)
            statusSecondary.text = item.result.secondaryInfo?.get(context)
        } else {
            // Reset everything
            progressBar.progress = 0
            progressText.text = ""
            statusPrimary.text = null
            statusSecondary.text = null
        }

        detailsAction.apply {
            isGone = item.progress != null || item.onDelete == null
            setOnClickListener { item.onViewDetails() }
        }

        scanAction.apply {
            if (item.onDelete == null) {
                text = getString(com.cleanerx.app.common.R.string.general_scan_action)
                iconPadding = context.dpToPx(4f)
                setIconResource(R.drawable.ic_baseline_search_24)
            } else {
                text = null
                iconPadding = 0
                icon = null
            }
            isGone = item.progress != null
            setOnClickListener { item.onScan() }
            isEnabled = !item.isInitializing
        }

        deleteAction.apply {
            isGone = item.progress != null || item.onDelete == null
            setOnClickListener { item.onDelete?.invoke() }
            if (item.showProRequirement) {
                setIconResource(R.drawable.ic_baseline_stars_24)
            } else if (item.onDelete != null) {
                setIconResource(R.drawable.ic_baseline_delete_24)
            } else {
                icon = null
            }
            isEnabled = !item.isInitializing
        }

        cancelAction.apply {
            isGone = item.progress == null
            setOnClickListener { item.onCancel() }
        }

        itemView.apply {
            setOnClickListener { item.onViewTool() }
            isClickable = item.progress == null && item.onDelete != null
        }
    }

    data class Item(
        val toolType: SDMTool.Type,
        val isInitializing: Boolean,
        val result: SDMTool.Task.Result?,
        val progress: Progress.Data?,
        val showProRequirement: Boolean,
        val onScan: () -> Unit,
        val onDelete: (() -> Unit)?,
        val onViewTool: () -> Unit,
        val onViewDetails: () -> Unit,
        val onCancel: () -> Unit,
    ) : DashboardAdapter.Item, MainActionItem {
        override val stableId: Long = toolType.hashCode().toLong()
    }
}