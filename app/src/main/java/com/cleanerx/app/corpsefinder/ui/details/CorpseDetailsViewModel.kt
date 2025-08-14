package com.cleanerx.app.corpsefinder.ui.details

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.navigation.navArgs
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.corpsefinder.core.Corpse
import com.cleanerx.app.corpsefinder.core.CorpseFinder
import com.cleanerx.app.corpsefinder.core.CorpseIdentifier
import com.cleanerx.app.corpsefinder.core.hasData
import com.cleanerx.app.corpsefinder.core.tasks.CorpseFinderTask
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
class CorpseDetailsViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    corpseFinder: CorpseFinder,
    private val taskManager: TaskManager,
) : ViewModel3(dispatcherProvider = dispatcherProvider) {
    private val args by handle.navArgs<CorpseDetailsFragmentArgs>()
    private var currentTarget: CorpseIdentifier? = null

    init {
        corpseFinder.state
            .map { it.data }
            .filter { !it.hasData }
            .take(1)
            .onEach { popNavStack() }
            .launchInViewModel()

        val start = Instant.now()
        val handledResults = mutableSetOf<String>()
        taskManager.state
            .map { it.getLatestTask(SDMTool.Type.CORPSEFINDER) }
            .filterNotNull()
            .filter { it.completedAt!! > start }
            .onEach { task ->
                val result = task.result as? CorpseFinderTask.Result ?: return@onEach
                if (!handledResults.contains(task.id)) {
                    handledResults.add(task.id)
                    events.postValue(CorpseDetailsEvents.TaskResult(result))
                }
            }
            .launchInViewModel()
    }

    val events = SingleLiveEvent<CorpseDetailsEvents>()

    val state = combine(
        corpseFinder.progress,
        corpseFinder.state
            .map { it.data }
            .filterNotNull()
            .distinctUntilChangedBy { data -> data.corpses.map { it.identifier }.toSet() },
    ) { progress, data ->
        State(
            items = data.corpses
                .sortedByDescending { it.size }
                .toList(),
            target = currentTarget ?: args.corpsePath,
            progress = progress,
        )
    }.asLiveData2()

    data class State(
        val items: List<Corpse>,
        val target: CorpseIdentifier?,
        val progress: Progress.Data?,
    )

    fun updatePage(identifier: CorpseIdentifier) {
        log(TAG) { "updatePage($identifier)" }
        currentTarget = identifier
    }

    companion object {
        private val TAG = logTag("CorpseFinder", "Details", "ViewModel")
    }
}