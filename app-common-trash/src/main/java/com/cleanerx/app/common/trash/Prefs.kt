package com.cleanerx.app.common.trash

import android.content.Context
import androidx.preference.PreferenceManager

object Prefs {
    private const val KEY_RECYCLE_BIN = "pref_recycle_bin_enabled"

    fun isRecycleBinEnabled(context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context.applicationContext)
        return prefs.getBoolean(KEY_RECYCLE_BIN, false)
    }
}
