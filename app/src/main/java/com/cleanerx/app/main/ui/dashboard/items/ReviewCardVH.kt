package com.cleanerx.app.main.ui.dashboard.items

import android.app.Activity
import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.DashboardReviewItemBinding
import com.cleanerx.app.main.ui.dashboard.DashboardAdapter


class ReviewCardVH(
    private val activity: Activity,
    parent: ViewGroup
) : DashboardAdapter.BaseVH<ReviewCardVH.Item, DashboardReviewItemBinding>(
    R.layout.dashboard_review_item,
    parent
) {

    override val viewBinding = lazy { DashboardReviewItemBinding.bind(itemView) }

    override val onBindData: DashboardReviewItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->

        reviewAction.setOnClickListener { item.onReview(activity) }
        dismissAction.setOnClickListener { item.onDismiss() }
        root.setOnClickListener { reviewAction.performClick() }
    }

    data class Item(
        val onReview: (Activity) -> Unit,
        val onDismiss: () -> Unit,
    ) : DashboardAdapter.Item {
        override val stableId: Long = this.javaClass.hashCode().toLong()
    }

}