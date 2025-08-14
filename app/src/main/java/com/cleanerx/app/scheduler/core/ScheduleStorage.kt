package com.cleanerx.app.scheduler.core

import android.content.Context
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.adapter
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.serialization.SerializedStorage
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleStorage @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    @ApplicationContext private val context: Context,
    private val moshi: Moshi,
) : SerializedStorage<Set<Schedule>>(dispatcherProvider, TAG) {

    override val provideBackupPath: () -> File = {
        val baseDir = File(context.filesDir, "scheduler")
        File(baseDir, "schedules")
    }

    override val provideBackupFileName: () -> String = { "schedules-v1" }

    override val provideAdapter: () -> JsonAdapter<Set<Schedule>> = { moshi.adapter<Set<Schedule>>() }

    companion object {
        private val TAG = logTag("Scheduler", "Storage")
    }
}