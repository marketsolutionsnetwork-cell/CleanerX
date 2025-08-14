package com.cleanerx.app.systemcleaner.ui.list

import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.main.core.taskmanager.TaskManager
import com.cleanerx.app.systemcleaner.core.SystemCleaner
import com.cleanerx.app.systemcleaner.core.hasData
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerProcessingTask
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import javax.inject.Inject

@HiltViewModel
class SystemCleanerListViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    systemCleaner: SystemCleaner,
    private val taskManager: TaskManager,
) : ViewModel3(dispatcherProvider) {

    init {
        systemCleaner.state
            .map { it.data }
            .filter { !it.hasData }
            .take(1)
            .onEach { popNavStack() }
            .launchInViewModel()
    }

    val events = SingleLiveEvent<SystemCleanerListEvents>()

    val state = combine(
        systemCleaner.state.map { it.data }.filterNotNull(),
        systemCleaner.progress,
    ) { data, progress ->
        val items = data.filterContents
            .sortedByDescending { it.size }
            .map { content ->
                SystemCleanerListRowVH.Item(
                    content = content,
                    onItemClicked = { events.postValue(SystemCleanerListEvents.ConfirmDeletion(listOf(it))) },
                    onDetailsClicked = { showDetails(it) }
                )
            }
        State(
            items = items,
            progress = progress,
        )
    }.asLiveData2()

    fun delete(items: Collection<SystemCleanerListAdapter.Item>, confirmed: Boolean = false) = launch {
        log(TAG, INFO) { "delete(): ${items.size}" }
        if (!confirmed) {
            events.postValue(SystemCleanerListEvents.ConfirmDeletion(items))
            return@launch
        }
        val task = SystemCleanerProcessingTask(targetFilters = items.map { it.content.identifier }.toSet())
        val result = taskManager.submit(task) as SystemCleanerProcessingTask.Result
        log(TAG) { "doDelete(): Result was $result" }
        when (result) {
            is SystemCleanerProcessingTask.Success -> events.postValue(SystemCleanerListEvents.TaskResult(result))
        }
    }

    fun showDetails(item: SystemCleanerListAdapter.Item) = launch {
        log(TAG, INFO) { "showDetails(filterContent=${item.content.identifier})" }
        SystemCleanerListFragmentDirections.actionSystemCleanerListFragmentToSystemCleanerDetailsFragment(
            filterIdentifier = item.content.identifier
        ).navigate()
    }


    data class State(
        val items: List<SystemCleanerListAdapter.Item>,
        val progress: Progress.Data?,
    )

    companion object {
        private val TAG = logTag("SystemCleaner", "List", "ViewModel")
    }
}