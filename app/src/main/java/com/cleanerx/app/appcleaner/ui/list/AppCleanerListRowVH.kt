package com.cleanerx.app.appcleaner.ui.list

import android.content.res.ColorStateList
import android.text.format.Formatter
import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.appcleaner.core.AppJunk
import com.cleanerx.app.common.coil.loadAppIcon
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.pkgs.getSettingsIntent
import com.cleanerx.app.common.ui.performClickWithRipple
import com.cleanerx.app.databinding.AppcleanerListItemBinding

class AppCleanerListRowVH(parent: ViewGroup) :
    AppCleanerListAdapter.BaseVH<AppCleanerListRowVH.Item, AppcleanerListItemBinding>(
        R.layout.appcleaner_list_item,
        parent
    ) {
    private var lastItem: Item? = null
    override val itemSelectionKey: String?
        get() = lastItem?.itemSelectionKey

    override fun updatedSelectionState(selected: Boolean) {
        itemView.isActivated = selected
    }

    override val viewBinding = lazy { AppcleanerListItemBinding.bind(itemView) }

    override val onBindData: AppcleanerListItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        lastItem = item
        val junk = item.junk
        icon.apply {
            loadAppIcon(junk.pkg)
            setOnClickListener { root.performClickWithRipple() }
            setOnLongClickListener {
                val intent = junk.pkg.getSettingsIntent(context)
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    log(WARN) { "Settings intent failed for ${junk.pkg}: $e" }
                }
                true
            }
        }
        primary.text = junk.label.get(context)
        secondary.text = junk.pkg.packageName

        items.text = getQuantityString(com.cleanerx.app.common.R.plurals.result_x_items, junk.itemCount)
        size.text = Formatter.formatShortFileSize(context, junk.size)

        root.setOnClickListener { item.onItemClicked(item) }
        detailsAction.apply {
            setIconResource(
                when {
                    junk.acsError != null -> R.drawable.ic_folder_alert_24
                    else -> R.drawable.ic_folder_info_24
                }
            )
            iconTint = when {
                junk.acsError != null -> ColorStateList.valueOf(getColorForAttr(androidx.appcompat.R.attr.colorError))
                else -> ColorStateList.valueOf(getColorForAttr(com.google.android.material.R.attr.colorPrimaryFixed))
            }
            setOnClickListener { item.onDetailsClicked(item) }
        }
    }

    data class Item(
        override val junk: AppJunk,
        val onItemClicked: (Item) -> Unit,
        val onDetailsClicked: (Item) -> Unit,
    ) : AppCleanerListAdapter.Item {

        override val stableId: Long = junk.pkg.id.hashCode().toLong()
        override val itemSelectionKey: String = junk.identifier.toString()
    }

}