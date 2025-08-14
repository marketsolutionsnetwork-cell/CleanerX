package com.cleanerx.app.deduplicator.ui.details.cluster.elements

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.text.format.Formatter
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cleanerx.app.R
import com.cleanerx.app.common.coil.loadFilePreview
import com.cleanerx.app.common.getQuantityString2
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.lists.modular.ModularAdapter
import com.cleanerx.app.common.lists.selection.SelectableItem
import com.cleanerx.app.databinding.DeduplicatorClusterElementPhashgroupHeaderBinding
import com.cleanerx.app.deduplicator.core.scanner.phash.PHashDuplicate
import com.cleanerx.app.deduplicator.ui.details.cluster.ClusterAdapter
import kotlin.math.roundToLong


class PHashGroupHeaderVH(parent: ViewGroup) :
    ClusterAdapter.BaseVH<PHashGroupHeaderVH.Item, DeduplicatorClusterElementPhashgroupHeaderBinding>(
        R.layout.deduplicator_cluster_element_phashgroup_header,
        parent
    ), ClusterAdapter.ClusterItem.VH, ModularAdapter.Module.RecyclerViewLifecycle {

    override val viewBinding = lazy { DeduplicatorClusterElementPhashgroupHeaderBinding.bind(itemView) }
    private var handler: Handler? = null
    private var callback: Runnable? = null

    override val onBindData: DeduplicatorClusterElementPhashgroupHeaderBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val group = item.group

        if (handler == null) {
            handler = Handler(Looper.getMainLooper())
        } else {
            callback?.let { handler!!.removeCallbacks(it) }
        }
        val dupesOrdered = group.duplicates.toList()
        var imageIndex = 0
        val imageChanger = {
            val previews = dupesOrdered.map { it.lookup }
            if (previews.isNotEmpty()) {
                imageIndex = (imageIndex + 1) % previews.size
                val preview = previews[imageIndex]
                previewImage.loadFilePreview(preview)
                @SuppressLint("SetTextI18n")
                previewPath.text = "#${imageIndex + 1}: ${preview.userReadablePath.get(context)}"
            }
        }
        previewImage.post(object : Runnable {
            override fun run() {
                imageChanger()
                previewImage.postDelayed(this, 3000)
                previewImage.setOnClickListener { item.onViewActionClick(dupesOrdered[imageIndex]) }
            }
        })

        countValue.text = context.getQuantityString2(com.cleanerx.app.common.R.plurals.result_x_files, group.count)
        sizeValue.text = Formatter.formatFileSize(context, group.averageSize.roundToLong())

        header.setOnClickListener { item.onItemClick(item) }
        footer.setOnClickListener { item.onItemClick(item) }
    }

    private fun cleanup() {
        handler?.apply {
            callback?.let {
                removeCallbacks(it)
                callback = null
            }
            removeCallbacksAndMessages(null)
            handler = null
        }
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {

    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        cleanup()
    }

    data class Item(
        override val group: PHashDuplicate.Group,
        val onItemClick: (Item) -> Unit,
        val onViewActionClick: (PHashDuplicate) -> Unit,
    ) : ClusterAdapter.Item, SelectableItem, ClusterAdapter.GroupItem {

        override val itemSelectionKey: String?
            get() = null
        override val stableId: Long = group.identifier.hashCode().toLong()
    }

}