package com.cleanerx.app.appcontrol.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.Moshi
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.common.datastore.PreferenceScreenData
import com.cleanerx.app.common.datastore.PreferenceStoreMapper
import com.cleanerx.app.common.datastore.createValue
import com.cleanerx.app.common.debug.logging.logTag
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class AppControlSettings @Inject constructor(
    @ApplicationContext private val context: Context,
    moshi: Moshi,
) : PreferenceScreenData {

    private val Context.dataStore by preferencesDataStore(name = "settings_appcontrol")

    override val dataStore: DataStore<Preferences>
        get() = context.dataStore

    val listSort = dataStore.createValue("list.sort.settings", SortSettings(), moshi)
    val listFilter = dataStore.createValue("list.filter.settings", FilterSettings(), moshi)
    val ackSizeSortCaveat = dataStore.createValue("list.filter.sizesort.caveat.ack", false)
    val moduleSizingEnabled = dataStore.createValue("module.sizing.enabled", true)
    val moduleActivityEnabled = dataStore.createValue("module.activity.enabled", true)

    override val mapper = PreferenceStoreMapper(
        moduleSizingEnabled,
        moduleActivityEnabled
    )

    companion object {
        internal val TAG = logTag("AppControl", "Settings")
    }
}