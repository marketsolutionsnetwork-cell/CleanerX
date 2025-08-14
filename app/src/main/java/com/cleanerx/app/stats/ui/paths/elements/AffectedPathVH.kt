package com.cleanerx.app.stats.ui.paths.elements

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.StatsAffectedPathsPathItemBinding
import com.cleanerx.app.stats.core.AffectedPath
import com.cleanerx.app.stats.core.iconRes
import com.cleanerx.app.stats.ui.paths.AffectedPathsAdapter


class AffectedPathVH(parent: ViewGroup) :
    AffectedPathsAdapter.BaseVH<AffectedPathVH.Item, StatsAffectedPathsPathItemBinding>(
        R.layout.stats_affected_paths_path_item,
        parent
    ) {

    override val viewBinding = lazy { StatsAffectedPathsPathItemBinding.bind(itemView) }

    override val onBindData: StatsAffectedPathsPathItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        icon.setImageResource(item.path.action.iconRes)
        primary.text = item.path.path.userReadablePath.get(context)
    }

    data class Item(
        val path: AffectedPath,
    ) : AffectedPathsAdapter.Item {
        override val stableId: Long = path.hashCode().toLong()
    }
}