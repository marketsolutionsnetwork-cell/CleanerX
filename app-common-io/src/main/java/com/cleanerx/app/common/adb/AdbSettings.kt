package com.cleanerx.app.common.adb

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.common.datastore.PreferenceScreenData
import com.cleanerx.app.common.datastore.PreferenceStoreMapper
import com.cleanerx.app.common.datastore.createValue
import com.cleanerx.app.common.debug.logging.logTag
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdbSettings @Inject constructor(
    @ApplicationContext private val context: Context,
) : PreferenceScreenData {

    private val Context.dataStore by preferencesDataStore(name = "settings_shizuku")

    override val dataStore: DataStore<Preferences>
        get() = context.dataStore

    val useShizuku = dataStore.createValue("core.shizuku.enabled", null as Boolean?)

    val useAdb = useShizuku

    override val mapper = PreferenceStoreMapper(
        useShizuku
    )

    companion object {
        internal val TAG = logTag("ADB", "Settings")
    }
}