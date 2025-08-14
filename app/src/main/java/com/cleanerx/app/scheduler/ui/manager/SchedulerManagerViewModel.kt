package com.cleanerx.app.scheduler.ui.manager

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.MainDirections
import com.cleanerx.app.R
import com.cleanerx.app.common.BatteryHelper
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.adb.AdbManager
import com.cleanerx.app.common.adb.canUseAdbNow
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.datastore.valueBlocking
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.hasApiLevel
import com.cleanerx.app.common.root.RootManager
import com.cleanerx.app.common.root.canUseRootNow
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.common.upgrade.UpgradeRepo
import com.cleanerx.app.common.upgrade.isPro
import com.cleanerx.app.main.core.taskmanager.TaskManager
import com.cleanerx.app.scheduler.core.Schedule
import com.cleanerx.app.scheduler.core.ScheduleId
import com.cleanerx.app.scheduler.core.SchedulerManager
import com.cleanerx.app.scheduler.core.SchedulerSettings
import com.cleanerx.app.scheduler.ui.manager.items.AlarmHintRowVH
import com.cleanerx.app.scheduler.ui.manager.items.BatteryHintRowVH
import com.cleanerx.app.scheduler.ui.manager.items.ScheduleRowVH
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.take
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.util.UUID
import javax.inject.Inject

@SuppressLint("StaticFieldLeak")
@HiltViewModel
class SchedulerManagerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    taskManager: TaskManager,
    private val schedulerManager: SchedulerManager,
    private val settings: SchedulerSettings,
    private val upgradeRepo: UpgradeRepo,
    private val rootManager: RootManager,
    private val adbManager: AdbManager,
    private val batteryHelper: BatteryHelper,
) : ViewModel3(dispatcherProvider = dispatcherProvider) {

    val events = SingleLiveEvent<SchedulerManagerEvents>()

    private val showBatteryOptimizationHint = combine(
        batteryHelper.isIgnoringBatteryOptimizations,
        settings.hintBatteryDismissed.flow,
    ) { isIgnoring, isDismissed ->
        !isDismissed && !isIgnoring
    }

    init {
        schedulerManager.state
            .take(1)
            .onEach {
                if (it.schedules.isNotEmpty()) return@onEach
                if (settings.createdDefaultEntry.value()) return@onEach

                val defaultEntry = Schedule(
                    id = UUID.randomUUID().toString(),
                    label = context.getString(R.string.scheduler_schedule_default_name),
                )
                schedulerManager.saveSchedule(defaultEntry)
                settings.createdDefaultEntry.value(true)
            }
            .launchInViewModel()

        launch {
            if (batteryHelper.isIgnoringBatteryOptimizations.first() && settings.hintBatteryDismissed.value()) {
                log(TAG) { "Resetting hintBatteryDismissed to false" }
                settings.hintBatteryDismissed.value(false)
            }
        }
    }

    val items = combine(
        schedulerManager.state,
        taskManager.state,
        showBatteryOptimizationHint,
    ) { schedulerState, _, showBatteryHint ->
        val items = mutableListOf<SchedulerAdapter.Item>()

        if (hasApiLevel(31) && showBatteryHint && schedulerState.schedules.any { it.isEnabled }) {
            BatteryHintRowVH.Item(
                onFix = {
                    events.postValue(
                        SchedulerManagerEvents.ShowBatteryOptimizationSettings(batteryHelper.createIntent())
                    )
                },
                onDismiss = { settings.hintBatteryDismissed.valueBlocking = true }
            ).apply { items.add(this) }
        }

        val showCommands = rootManager.canUseRootNow() || adbManager.canUseAdbNow()

        schedulerState.schedules.map { schedule ->
            ScheduleRowVH.Item(
                schedule = schedule,
                onEdit = {
                    SchedulerManagerFragmentDirections.actionSchedulerManagerFragmentToScheduleItemDialog(
                        scheduleId = schedule.id
                    ).navigate()
                },
                onToggle = {
                    launch {
                        if (upgradeRepo.isPro()) {
                            schedulerManager.saveSchedule(
                                schedule.copy(scheduledAt = if (!schedule.isEnabled) Instant.now() else null)
                            )
                        } else {
                            MainDirections.goToUpgradeFragment().navigate()
                        }
                    }
                },
                onRemove = {
                    launch { schedulerManager.removeSchedule(schedule.id) }
                },
                onToggleCorpseFinder = {
                    launch {
                        schedulerManager.saveSchedule(schedule.copy(useCorpseFinder = !schedule.useCorpseFinder))
                    }
                },
                onToggleSystemCleaner = {
                    launch {
                        schedulerManager.saveSchedule(schedule.copy(useSystemCleaner = !schedule.useSystemCleaner))
                    }
                },
                onToggleAppCleaner = {
                    launch {
                        schedulerManager.saveSchedule(schedule.copy(useAppCleaner = !schedule.useAppCleaner))
                    }
                },
                onEditFinalCommands = {
                    events.postValue(SchedulerManagerEvents.FinalCommandsEdit(schedule))
                },
                showCommands = showCommands,
            )
        }.run { items.addAll(this) }

        if (schedulerState.schedules.any { it.isEnabled }) {
            AlarmHintRowVH.Item(
                schedulerState
            ).apply { items.add(this) }
        }

        State(
            listItems = items,
        )
    }
        .onStart { emit(State()) }
        .asLiveData2()

    fun createNew() {
        log(TAG) { "createNew()" }
        SchedulerManagerFragmentDirections.actionSchedulerManagerFragmentToScheduleItemDialog(
            scheduleId = UUID.randomUUID().toString()
        ).navigate()
    }

    fun debugSchedule() = launch {
        log(TAG) { "debugSchedule()" }
        val id = UUID.randomUUID().toString()
        val now = LocalTime.now().plusMinutes(1)
        val testSchedule = Schedule(
            id = id,
            label = "Test Schedule $id",
            hour = now.hour,
            minute = now.minute,
            repeatInterval = Duration.ofDays(1),
            scheduledAt = Instant.now(),
        )
        schedulerManager.saveSchedule(testSchedule)
    }

    fun updateCommandsAfterSchedule(id: ScheduleId, rawCmdInput: String) = launch {
        log(TAG) { "updateCommandsAfterSchedule($id,$rawCmdInput)" }
        val cmds = rawCmdInput
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        log(TAG, INFO) { "New commands to execute after schedule: $cmds" }
        val updatedSchedule = schedulerManager.getSchedule(id)!!.copy(commandsAfterSchedule = cmds)
        schedulerManager.saveSchedule(updatedSchedule)
    }

    data class State(
        val listItems: List<SchedulerAdapter.Item>? = null,
    )

    companion object {
        private val TAG = logTag("Scheduler", "Manager", "ViewModel")
    }
}