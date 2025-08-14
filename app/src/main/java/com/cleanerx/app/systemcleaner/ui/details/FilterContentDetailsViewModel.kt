package com.cleanerx.app.systemcleaner.ui.details

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.navigation.navArgs
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.main.core.SDMTool
import com.cleanerx.app.main.core.taskmanager.TaskManager
import com.cleanerx.app.main.core.taskmanager.getLatestTask
import com.cleanerx.app.systemcleaner.core.FilterContent
import com.cleanerx.app.systemcleaner.core.SystemCleaner
import com.cleanerx.app.systemcleaner.core.filter.FilterIdentifier
import com.cleanerx.app.systemcleaner.core.hasData
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerTask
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
class FilterContentDetailsViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    systemCleaner: SystemCleaner,
    private val taskManager: TaskManager,
) : ViewModel3(dispatcherProvider = dispatcherProvider) {
    private val args by handle.navArgs<FilterContentDetailsFragmentArgs>()
    private var currentTarget: FilterIdentifier? = null

    init {
        systemCleaner.state
            .map { it.data }
            .filter { !it.hasData }
            .take(1)
            .onEach {
                popNavStack()
            }
            .launchInViewModel()

        val start = Instant.now()
        val handledResults = mutableSetOf<String>()
        taskManager.state
            .map { it.getLatestTask(SDMTool.Type.SYSTEMCLEANER) }
            .filterNotNull()
            .filter { it.completedAt!! > start }
            .onEach { task ->
                val result = task.result as? SystemCleanerTask.Result ?: return@onEach
                if (!handledResults.contains(task.id)) {
                    handledResults.add(task.id)
                    events.postValue(FilterContentDetailsEvents.TaskResult(result))
                }
            }
            .launchInViewModel()
    }

    val events = SingleLiveEvent<FilterContentDetailsEvents>()

    val state = combine(
        systemCleaner.progress,
        systemCleaner.state
            .map { it.data }
            .filterNotNull()
            .distinctUntilChangedBy { data ->
                data.filterContents.map { it.identifier }.toSet()
            },
    ) { progress, data ->
        State(
            items = data.filterContents.sortedByDescending { it.size },
            target = currentTarget ?: args.filterIdentifier,
            progress = progress,
        )
    }.asLiveData2()

    data class State(
        val items: List<FilterContent>,
        val target: FilterIdentifier?,
        val progress: Progress.Data?,
    )

    fun updatePage(identifier: FilterIdentifier) {
        log(TAG) { "updatePage($identifier)" }
        currentTarget = identifier
    }

    companion object {
        private val TAG = logTag("SystemCleaner", "Details", "ViewModel")
    }
}