package com.cleanerx.app.automation.core.errors

open class InvalidSystemStateException(
    message: String,
) : PlanAbortException(message)
