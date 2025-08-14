package com.cleanerx.app.automation.core.errors

import kotlinx.coroutines.CancellationException

class UserCancelledAutomationException : CancellationException("User has cancelled automation")