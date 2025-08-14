package com.cleanerx.app.stats.ui.paths.elements

import android.text.format.DateUtils
import android.text.format.Formatter
import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.toSystemTimezone
import com.cleanerx.app.databinding.StatsAffectedPathsHeaderItemBinding
import com.cleanerx.app.main.core.iconRes
import com.cleanerx.app.main.core.labelRes
import com.cleanerx.app.stats.core.AffectedPath
import com.cleanerx.app.stats.core.Report
import com.cleanerx.app.stats.ui.paths.AffectedPathsAdapter
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle


class AffectedPathsHeaderVH(parent: ViewGroup) :
    AffectedPathsAdapter.BaseVH<AffectedPathsHeaderVH.Item, StatsAffectedPathsHeaderItemBinding>(
        R.layout.stats_affected_paths_header_item,
        parent
    ) {

    override val viewBinding = lazy { StatsAffectedPathsHeaderItemBinding.bind(itemView) }

    override val onBindData: StatsAffectedPathsHeaderItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val report = item.report
        toolIcon.setImageResource(report.tool.iconRes)
        toolValue.text = getString(report.tool.labelRes)

        subtitle.apply {
            text = report.startAt.toSystemTimezone().format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT))
            val duration = DateUtils.formatElapsedTime(report.duration.toSeconds())
            append(" ~ ($duration)")
        }

        countValue.text = report.affectedCount?.let {
            getQuantityString(com.cleanerx.app.common.R.plurals.result_x_items, it)
        } ?: "?"

        sizeVaule.text = report.affectedSpace?.let {
            Formatter.formatShortFileSize(context, it)
        } ?: "?"
    }

    data class Item(
        val report: Report,
        val affectedPaths: Collection<AffectedPath>,
    ) : AffectedPathsAdapter.Item {

        override val stableId: Long = report.reportId.hashCode().toLong()
    }

}