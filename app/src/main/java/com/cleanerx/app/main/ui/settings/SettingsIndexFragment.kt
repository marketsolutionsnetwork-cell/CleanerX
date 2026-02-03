package com.cleanerx.app.main.ui.settings

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.preference.Preference
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.MainDirections
import com.cleanerx.app.R
import com.cleanerx.app.common.BuildConfigWrap
import com.cleanerx.app.common.SdmSeLinks
import com.cleanerx.app.common.datastore.PreferenceScreenData
import com.cleanerx.app.common.getColorForAttr
import com.cleanerx.app.common.observe2
import com.cleanerx.app.common.preferences.Preference2
import com.cleanerx.app.common.preferences.tintIcon
import com.cleanerx.app.common.uix.PreferenceFragment2
import com.cleanerx.app.main.core.GeneralSettings
import com.cleanerx.app.setup.SetupScreenOptions
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class SettingsIndexFragment : PreferenceFragment2() {

    @Inject lateinit var backupManager: BackupManager
    @Inject lateinit var generalSettings: GeneralSettings
    override val settings: PreferenceScreenData
        get() = generalSettings
    override val preferenceFile: Int = R.xml.preferences_index

    private val vm: SettingsViewModel by viewModels()

//    private val sponsorPref: Preference
//        get() = findPreference("core.sponsor.development")!!
    private val setupPref: Preference
        get() = findPreference("setup.show.forced")!!
//    private val changelogPref: Preference2
//        get() = findPreference("core.changelog")!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        vm.state.observe2(this) { state ->
//            sponsorPref.isVisible = BuildConfigWrap.FLAVOR == BuildConfigWrap.Flavor.FOSS && !state.isPro
            setupPref.tintIcon(
                requireContext().getColorForAttr(
                    if (state.setupDone) androidx.appcompat.R.attr.colorControlNormal
                    else com.google.android.material.R.attr.colorTertiary
                )
            )
        }

        vm.events.observe2(this) { event ->
            when (event) {
                is SettingEvents.ShowVersionInfo -> Snackbar.make(requireView(), event.info, Snackbar.LENGTH_INDEFINITE)
                    .setAction(com.cleanerx.app.common.R.string.general_copy_action) { vm.copyVersionInfos() }
                    .setTextMaxLines(20)
                    .show()
            }
        }
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onPreferencesCreated() {
        // Backup preferences
        findPreference<Preference>("backup_create")?.setOnPreferenceClickListener {
            createBackup()
            true
        }

        findPreference<Preference>("backup_restore")?.setOnPreferenceClickListener {
            showRestoreDialog()
            true
        }

        findPreference<Preference>("exclusions.list.show")!!.setOnPreferenceClickListener {
            SettingsFragmentDirections.actionSettingsContainerFragmentToExclusionsListFragment().navigate()
            true
        }

        setupPref.setOnPreferenceClickListener {
            MainDirections.goToSetup(options = SetupScreenOptions(showCompleted = true)).navigate()
            true
        }

//        changelogPref.apply {
//            summary = BuildConfigWrap.VERSION_DESCRIPTION
//            this.setOnLongClickListener {
//                vm.showVersionInfos()
//                true
//            }
//        }
        findPreference<Preference>("core.privacy")!!.setOnPreferenceClickListener {
            vm.openWebsite(SdmSeLinks.PRIVACY_POLICY)
            true
        }
//        sponsorPref.setOnPreferenceClickListener {
//            vm.openUpgradeWebsite()
//            true
//        }

        findPreference<Preference>("history")!!.setOnPreferenceClickListener {
            MaterialAlertDialogBuilder(requireContext()).apply {
                setMessage(com.cleanerx.app.common.R.string.general_todo_msg)
            }.show()
            true
        }
        super.onPreferencesCreated()
    }

    private fun createBackup() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.backup_create_title)
            .setMessage("This will create a backup of all settings.")
            .setPositiveButton("Create") { _, _ ->
                lifecycleScope.launch {
                    val backupFile = backupManager.createBackup()
                    if (backupFile != null) {
                        Snackbar.make(
                            requireView(),
                            "Backup created: ${backupFile.name}",
                            Snackbar.LENGTH_LONG
                        ).show()
                    } else {
                        Snackbar.make(
                            requireView(),
                            "Backup failed",
                            Snackbar.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showRestoreDialog() {
        val backups = backupManager.getAvailableBackups()

        if (backups.isEmpty()) {
            Snackbar.make(
                requireView(),
                "No backups found",
                Snackbar.LENGTH_SHORT
            ).show()
            return
        }

        val backupNames = backups.map {
            val date = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
                .format(java.util.Date(it.lastModified()))
            "$date (${it.name})"
        }.toTypedArray()

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Select Backup to Restore")
            .setItems(backupNames) { _, which ->
                restoreBackup(backups[which])
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun restoreBackup(backupFile: File) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Restore Backup")
            .setMessage("This will overwrite all current settings. Continue?")
            .setPositiveButton("Restore") { _, _ ->
                lifecycleScope.launch {
                    val success = backupManager.restoreBackup(backupFile)
                    if (success) {
                        Snackbar.make(
                            requireView(),
                            "Settings restored successfully!",
                            Snackbar.LENGTH_LONG
                        ).show()
                    } else {
                        Snackbar.make(
                            requireView(),
                            "Restore failed",
                            Snackbar.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}