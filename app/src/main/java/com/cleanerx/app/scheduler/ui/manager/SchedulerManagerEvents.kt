package com.cleanerx.app.scheduler.ui.manager

import android.content.Intent
import com.cleanerx.app.scheduler.core.Schedule

sealed interface SchedulerManagerEvents {
    data class FinalCommandsEdit(val schedule: Schedule) : SchedulerManagerEvents

    data class ShowBatteryOptimizationSettings(val intent: Intent) : SchedulerManagerEvents
}