package com.cleanerx.app.systemcleaner.core.filter

import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.delete
import com.cleanerx.app.common.files.filterDistinctRoots
import com.cleanerx.app.common.flow.throttleLatest
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.progress.increaseProgress
import com.cleanerx.app.common.progress.updateProgressCount
import com.cleanerx.app.common.progress.updateProgressPrimary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

abstract class BaseSystemCleanerFilter : SystemCleanerFilter {

    private val progressPub = MutableStateFlow<Progress.Data?>(Progress.Data())
    override val progress: Flow<Progress.Data?> = progressPub.throttleLatest(250)

    override fun updateProgress(update: (Progress.Data?) -> Progress.Data?) {
        progressPub.value = update(progressPub.value)
    }

    suspend fun Collection<SystemCleanerFilter.Match>.deleteAll(
        gatewaySwitch: GatewaySwitch
    ) = this
        .map { it as SystemCleanerFilter.Match.Deletion }
        .map { it.lookup }
        .filterDistinctRoots()
        .also { updateProgressCount(Progress.Count.Percent(it.size)) }
        .forEach { targetContent ->
            updateProgressPrimary(targetContent.userReadablePath)
            targetContent.delete(gatewaySwitch, recursive = true)
            increaseProgress()
        }
}