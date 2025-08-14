package com.cleanerx.app.deduplicator.ui.details

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.navigation.navArgs
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.deduplicator.core.Deduplicator
import com.cleanerx.app.deduplicator.core.Duplicate
import com.cleanerx.app.deduplicator.core.hasData
import com.cleanerx.app.deduplicator.core.tasks.DeduplicatorTask
import com.cleanerx.app.main.core.SDMTool
import com.cleanerx.app.main.core.taskmanager.TaskManager
import com.cleanerx.app.main.core.taskmanager.getLatestTask
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class DeduplicatorDetailsViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    deduplicator: Deduplicator,
    private val taskManager: TaskManager,
) : ViewModel3(dispatcherProvider = dispatcherProvider) {
    private val args by handle.navArgs<DeduplicatorDetailsFragmentArgs>()
    private var currentTarget: Duplicate.Cluster.Id? = null

    init {
        deduplicator.state
            .map { it.data }
            .filter { !it.hasData }
            .take(1)
            .onEach { popNavStack() }
            .launchInViewModel()

        val start = Instant.now()
        val handledResults = mutableSetOf<String>()
        taskManager.state
            .map { it.getLatestTask(SDMTool.Type.DEDUPLICATOR) }
            .filterNotNull()
            .filter { it.completedAt!! > start }
            .onEach { task ->
                val result = task.result as? DeduplicatorTask.Result ?: return@onEach
                if (!handledResults.contains(task.id)) {
                    handledResults.add(task.id)
                    events.postValue(DeduplicatorDetailsEvents.TaskResult(result))
                }
            }
            .launchInViewModel()
    }

    val events = SingleLiveEvent<DeduplicatorDetailsEvents>()

    val state = combine(
        deduplicator.progress,
        deduplicator.state
            .map { it.data }
            .filterNotNull()
            .distinctUntilChangedBy { data -> data.clusters.map { it.identifier }.toSet() },
    ) { progress, data ->
        val sortedClusters = data.clusters
            .sortedByDescending { it.averageSize }
        State(
            items = sortedClusters,
            target = currentTarget ?: args.identifier,
            progress = progress,
        )
    }.asLiveData2()

    data class State(
        val items: List<Duplicate.Cluster>,
        val target: Duplicate.Cluster.Id?,
        val progress: Progress.Data?,
    )

    fun updatePage(identifier: Duplicate.Cluster.Id) {
        log(TAG) { "updatePage($identifier)" }
        currentTarget = identifier
    }

    companion object {
        private val TAG = logTag("Deduplicator", "Details", "ViewModel")
    }
}