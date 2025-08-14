package com.cleanerx.app.main.ui.settings.general

import android.content.Context
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.cleanerx.app.R
import com.cleanerx.app.common.datastore.valueBlocking
import com.cleanerx.app.databinding.GeneralOnetapToolsDialogBinding
import com.cleanerx.app.main.core.GeneralSettings
import javax.inject.Inject

class OneClickOptionsDialog @Inject constructor(private val settings: GeneralSettings) {

    fun show(context: Context): AlertDialog = MaterialAlertDialogBuilder(context).apply {
        setTitle(R.string.dashboard_settings_oneclick_tools_title)
        setMessage(R.string.dashboard_settings_oneclick_tools_desc)

        val binding = GeneralOnetapToolsDialogBinding.inflate(LayoutInflater.from(context)).apply {
            corpsefinderToggle.isChecked = settings.oneClickCorpseFinderEnabled.valueBlocking
            systemcleanerToggle.isChecked = settings.oneClickSystemCleanerEnabled.valueBlocking
            appcleanerToggle.isChecked = settings.oneClickAppCleanerEnabled.valueBlocking
            deduplicatorToggle.isChecked = settings.oneClickDeduplicatorEnabled.valueBlocking

            corpsefinderToggle.setOnCheckedChangeListener { _, isChecked ->
                settings.oneClickCorpseFinderEnabled.valueBlocking = isChecked
            }
            systemcleanerToggle.setOnCheckedChangeListener { _, isChecked ->
                settings.oneClickSystemCleanerEnabled.valueBlocking = isChecked
            }
            appcleanerToggle.setOnCheckedChangeListener { _, isChecked ->
                settings.oneClickAppCleanerEnabled.valueBlocking = isChecked
            }
            deduplicatorToggle.setOnCheckedChangeListener { _, isChecked ->
                settings.oneClickDeduplicatorEnabled.valueBlocking = isChecked
            }
        }
        setView(binding.root)

    }.show()
}