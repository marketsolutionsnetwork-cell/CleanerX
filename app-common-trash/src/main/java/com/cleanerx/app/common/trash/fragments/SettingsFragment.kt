package com.cleanerx.app.common.trash.fragments

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import com.cleanerx.app.common.trash.R

class SettingsFragment : PreferenceFragmentCompat() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)

        // find the switch and set a confirmation when enabling for first time (optional)
        val recyclePref = findPreference<SwitchPreferenceCompat>("pref_recycle_bin_enabled")
        recyclePref?.setOnPreferenceChangeListener { preference, newValue ->
            val enabled = newValue as? Boolean ?: false
            if (enabled) {
                // optional: show a warning/confirmation dialog when enabling
                AlertDialog.Builder(requireContext())
                    .setTitle("Enable Recycle Bin?")
                    .setMessage("When enabled, deleted files are moved to the app's Trash folder and will take additional storage until permanently deleted after 24 hours. Proceed?")
                    .setPositiveButton("Yes") { dialog, _ ->
                        // actually commit the preference
                        (preference as SwitchPreferenceCompat).isChecked = true
                        dialog.dismiss()
                    }
                    .setNegativeButton("No") { dialog, _ ->
                        // keep it disabled
                        (preference as SwitchPreferenceCompat).isChecked = false
                        dialog.dismiss()
                    }
                // Return false so the pref change won't be automatically persisted until we set isChecked above
                return@setOnPreferenceChangeListener false
            }
            // if disabling or no confirmation wanted, allow change
            true
        }
    }
}
