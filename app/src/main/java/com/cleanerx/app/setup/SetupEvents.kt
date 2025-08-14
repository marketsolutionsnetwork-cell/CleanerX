package com.cleanerx.app.setup

import android.content.Intent
import com.cleanerx.app.common.permissions.Permission
import com.cleanerx.app.setup.automation.AutomationSetupModule
import com.cleanerx.app.setup.saf.SAFSetupModule

sealed interface SetupEvents {
    data class SafRequestAccess(
        val item: SAFSetupModule.Result.PathAccess,
    ) : SetupEvents

    data class SafWrongPathError(
        val exception: Exception
    ) : SetupEvents

    data class RuntimePermissionRequests(
        val item: Permission,
    ) : SetupEvents

    data class ConfigureAccessibilityService(
        val item: AutomationSetupModule.Result,
    ) : SetupEvents

    data class ShowOurDetailsPage(
        val intent: Intent,
    ) : SetupEvents
}
