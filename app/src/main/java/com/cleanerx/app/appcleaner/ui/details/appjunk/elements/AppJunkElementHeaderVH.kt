package com.cleanerx.app.appcleaner.ui.details.appjunk.elements

import android.text.format.Formatter
import android.view.ViewGroup
import androidx.core.view.isGone
import androidx.core.view.isVisible
import com.cleanerx.app.R
import com.cleanerx.app.appcleaner.core.AppJunk
import com.cleanerx.app.appcleaner.ui.details.appjunk.AppJunkElementsAdapter
import com.cleanerx.app.common.coil.loadAppIcon
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.error.localized
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.pkgs.getSettingsIntent
import com.cleanerx.app.databinding.AppcleanerAppjunkElementHeaderBinding


class AppJunkElementHeaderVH(parent: ViewGroup) :
    AppJunkElementsAdapter.BaseVH<AppJunkElementHeaderVH.Item, AppcleanerAppjunkElementHeaderBinding>(
        R.layout.appcleaner_appjunk_element_header,
        parent
    ) {

    override val viewBinding = lazy { AppcleanerAppjunkElementHeaderBinding.bind(itemView) }

    override val onBindData: AppcleanerAppjunkElementHeaderBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val junk = item.appJunk

        icon.apply {
            loadAppIcon(junk.pkg)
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
        appName.text = junk.label.get(context)
        appId.text = junk.pkg.packageName

        sizeValue.text = Formatter.formatFileSize(context, junk.size)

        userLabel.isVisible = junk.userProfile != null
        userValue.apply {
            isVisible = junk.userProfile != null
            text = junk.userProfile?.label ?: "ID#${junk.userProfile?.handle?.handleId}"
        }

        val hasHint = false
        hintsLabel.isGone = !hasHint
        hintsValue.isGone = !hasHint
        hintsValue.text = ""

        errorLabel.isGone = junk.acsError == null
        errorValue.isGone = junk.acsError == null
        errorValue.text = junk.acsError?.localized(context)?.description?.get(context) ?: ""

        deleteAction.setOnClickListener { item.onDeleteAllClicked(item) }
        excludeAction.setOnClickListener { item.onExcludeClicked(item) }
    }

    data class Item(
        val appJunk: AppJunk,
        val onDeleteAllClicked: (Item) -> Unit,
        val onExcludeClicked: (Item) -> Unit,
    ) : AppJunkElementsAdapter.Item {

        override val itemSelectionKey: String? = null
        override val stableId: Long = this::class.java.hashCode().toLong()
    }

}