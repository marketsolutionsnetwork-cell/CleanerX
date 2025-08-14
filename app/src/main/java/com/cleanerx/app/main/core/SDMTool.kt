package com.cleanerx.app.main.core

import android.os.Parcelable
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.sharedresource.HasSharedResource
import kotlinx.coroutines.flow.Flow

interface SDMTool : Progress.Host, Progress.Client, HasSharedResource<Any> {

    val type: Type

    val state: Flow<State>

    interface State

    suspend fun submit(task: Task): Task.Result

    interface Task : Parcelable {
        val type: Type

        interface Result : Parcelable {
            val type: Type

            val primaryInfo: CaString
            val secondaryInfo: CaString? get() = null
        }
    }

    // If you rename any of these, check mapping for ROOM DB
    enum class Type {
        CORPSEFINDER,
        SYSTEMCLEANER,
        APPCLEANER,
        APPCONTROL,
        ANALYZER,
        DEDUPLICATOR,
    }
}