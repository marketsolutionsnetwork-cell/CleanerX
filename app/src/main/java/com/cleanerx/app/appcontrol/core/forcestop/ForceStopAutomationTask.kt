package com.cleanerx.app.appcontrol.core.forcestop

import com.cleanerx.app.automation.core.AutomationTask
import com.cleanerx.app.common.pkgs.features.InstallId

class ForceStopAutomationTask(
    val targets: List<InstallId>,
) : AutomationTask {

    data class Result(
        val successful: Collection<InstallId>,
        val failed: Collection<InstallId>,
    ) : AutomationTask.Result
}