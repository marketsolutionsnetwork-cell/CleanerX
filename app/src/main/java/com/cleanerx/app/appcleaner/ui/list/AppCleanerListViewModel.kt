package com.cleanerx.app.appcleaner.ui.list

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.MainDirections
import com.cleanerx.app.appcleaner.core.AppCleaner
import com.cleanerx.app.appcleaner.core.hasData
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerProcessingTask
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.common.upgrade.UpgradeRepo
import com.cleanerx.app.common.upgrade.isPro
import com.cleanerx.app.main.core.taskmanager.TaskManager
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import javax.inject.Inject

@HiltViewModel
class AppCleanerListViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val appCleaner: AppCleaner,
    private val taskManager: TaskManager,
    private val upgradeRepo: UpgradeRepo,
) : ViewModel3(dispatcherProvider) {

    init {
        appCleaner.state
            .map { it.data }
            .filter { !it.hasData }
            .take(1)
            .onEach { popNavStack() }
            .launchInViewModel()
    }

    val events = SingleLiveEvent<AppCleanerListEvents>()

    val state = combine(
        appCleaner.state.map { it.data }.filterNotNull(),
        appCleaner.progress,
    ) { data, progress ->
        val items = data.junks
            .sortedByDescending { it.size }
            .map { content ->
                AppCleanerListRowVH.Item(
                    junk = content,
                    onItemClicked = { delete(setOf(it)) },
                    onDetailsClicked = { showDetails(it) }
                )
            }
        State(
            items = items,
            progress = progress,
        )
    }.asLiveData2()

    fun showDetails(item: AppCleanerListAdapter.Item) = launch {
        log(TAG, INFO) { "showDetails(${item.junk.identifier})" }
        AppCleanerListFragmentDirections.actionAppCleanerListFragmentToAppCleanerDetailsFragment2(
            identifier = item.junk.identifier
        ).navigate()
    }

    fun delete(items: Collection<AppCleanerListAdapter.Item>, confirmed: Boolean = false) = launch {
        log(TAG, INFO) { "delete(${items.size})" }
        if (!upgradeRepo.isPro()) {
            MainDirections.goToUpgradeFragment().navigate()
            return@launch
        }
        if (!confirmed) {
            events.postValue(AppCleanerListEvents.ConfirmDeletion(items))
            return@launch
        }
        val task = AppCleanerProcessingTask(targetPkgs = items.map { it.junk.identifier }.toSet())
        val result = taskManager.submit(task) as AppCleanerProcessingTask.Result
        log(TAG) { "delete(): Result was $result" }
        when (result) {
            is AppCleanerProcessingTask.Success -> events.postValue(AppCleanerListEvents.TaskResult(result))
        }
    }

    fun exclude(items: Collection<AppCleanerListAdapter.Item>) = launch {
        log(TAG, INFO) { "exclude(${items.size})" }
        val targets = items.mapNotNull {
            when (it) {
                is AppCleanerListRowVH.Item -> it.junk.identifier
                else -> null
            }
        }.toSet()
        appCleaner.exclude(targets)
        events.postValue(AppCleanerListEvents.ExclusionsCreated(targets.size))
    }

    data class State(
        val items: List<AppCleanerListAdapter.Item>,
        val progress: Progress.Data?,
    )

    companion object {
        private val TAG = logTag("AppCleaner", "List", "ViewModel")
    }
}