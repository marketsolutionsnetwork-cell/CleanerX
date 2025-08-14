package com.cleanerx.app.appcontrol.ui.list

import android.text.format.Formatter
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.cleanerx.app.R
import com.cleanerx.app.appcontrol.core.AppInfo
import com.cleanerx.app.appcontrol.core.SortSettings
import com.cleanerx.app.common.coil.loadAppIcon
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.lists.selection.SelectableItem
import com.cleanerx.app.common.lists.selection.SelectableVH
import com.cleanerx.app.common.toSystemTimezone
import com.cleanerx.app.databinding.AppcontrolListItemBinding
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle


class AppControlListRowVH(parent: ViewGroup) :
    AppControlListAdapter.BaseVH<AppControlListRowVH.Item, AppcontrolListItemBinding>(
        R.layout.appcontrol_list_item,
        parent
    ), SelectableVH {

    override val viewBinding = lazy { AppcontrolListItemBinding.bind(itemView) }

    private var lastItem: Item? = null
    override val itemSelectionKey: String?
        get() = lastItem?.itemSelectionKey

    override fun updatedSelectionState(selected: Boolean) {
        itemView.isActivated = selected
    }

    private val usageDateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
    private val installFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)

    override val onBindData: AppcontrolListItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        lastItem = item
        val appInfo = item.appInfo
        icon.loadAppIcon(appInfo.pkg)
        label.text = appInfo.label.get(context)
        packagename.text = appInfo.pkg.packageName

        extraInfo.text = when (item.sortMode) {
            SortSettings.Mode.INSTALLED_AT -> getString(
                R.string.appcontrol_item_installedat_x_label,
                appInfo.installedAt?.toSystemTimezone()?.format(installFormatter)
                    ?: getString(com.cleanerx.app.common.R.string.general_na_label)
            )

            SortSettings.Mode.LAST_UPDATE -> getString(
                R.string.appcontrol_item_lastupdate_x_label,
                appInfo.updatedAt?.toSystemTimezone()?.format(installFormatter)
                    ?: getString(com.cleanerx.app.common.R.string.general_na_label)
            )

            SortSettings.Mode.SCREEN_TIME -> if (appInfo.usage == null) {
                context.getString(com.cleanerx.app.common.R.string.general_na_label)
            } else {
                val since = appInfo.usage.screenTimeSince.toSystemTimezone().format(usageDateFormatter)
                val durationTxt = item.lablrScreenTime ?: "?"
                getString(R.string.appcontrol_item_screentime_x_since_y_label, durationTxt, since)
            }

            else -> "${appInfo.pkg.versionName ?: "?"}  (${appInfo.pkg.versionCode})"
        }

        sizes.apply {
            text = appInfo.sizes?.let { Formatter.formatShortFileSize(context, it.total) }
            isVisible = appInfo.sizes != null
        }

        tagContainer.setPkg(appInfo)

        itemView.setOnClickListener { item.onItemClicked(appInfo) }
    }

    data class Item(
        override val appInfo: AppInfo,
        val sortMode: SortSettings.Mode,
        val lablrName: String?,
        val lablrPkg: String?,
        val lablrUpdated: String?,
        val lablrInstalled: String?,
        val lablrSize: String?,
        val lablrScreenTime: String?,
        val onItemClicked: (AppInfo) -> Unit,
    ) : AppControlListAdapter.Item, SelectableItem {

        override val itemSelectionKey: String
            get() = appInfo.installId.toString()

        override val stableId: Long = appInfo.installId.hashCode().toLong()
    }
}