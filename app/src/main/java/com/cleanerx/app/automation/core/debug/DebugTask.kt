package com.cleanerx.app.automation.core.debug

import com.cleanerx.app.automation.core.AutomationTask
import java.util.UUID

data class DebugTask(
    val runId: UUID = UUID.randomUUID(),
) : AutomationTask {

    data class Result(val task: DebugTask) : AutomationTask.Result
}