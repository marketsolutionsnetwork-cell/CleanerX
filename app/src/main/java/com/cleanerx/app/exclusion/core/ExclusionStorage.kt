package com.cleanerx.app.exclusion.core

import android.content.Context
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.adapter
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.serialization.SerializedStorage
import com.cleanerx.app.exclusion.core.types.Exclusion
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExclusionStorage @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    @ApplicationContext private val context: Context,
    private val moshi: Moshi,
) : SerializedStorage<Set<Exclusion>>(dispatcherProvider, TAG) {

    override val provideBackupPath: () -> File = { File(context.filesDir, "exclusions") }

    override val provideBackupFileName: () -> String = { "exclusions-v1" }

    override val provideAdapter: () -> JsonAdapter<Set<Exclusion>> = { moshi.adapter() }

    companion object {
        private val TAG = logTag("Exclusion", "Storage")
    }
}