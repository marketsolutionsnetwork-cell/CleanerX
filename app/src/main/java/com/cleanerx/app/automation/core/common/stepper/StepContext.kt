package com.cleanerx.app.automation.core.common.stepper

import com.cleanerx.app.automation.core.specs.AutomationExplorer

data class StepContext(
    val hostContext: AutomationExplorer.Context,
    val tag: String,
    val stepAttempts: Int,
) : AutomationExplorer.Context by hostContext