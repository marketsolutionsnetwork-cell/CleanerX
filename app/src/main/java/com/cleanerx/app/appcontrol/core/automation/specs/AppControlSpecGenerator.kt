package com.cleanerx.app.appcontrol.core.automation.specs

import com.cleanerx.app.automation.core.specs.AutomationSpec
import com.cleanerx.app.automation.core.specs.SpecGenerator
import com.cleanerx.app.common.pkgs.features.Installed

interface AppControlSpecGenerator : SpecGenerator {
    suspend fun getForceStop(pkg: Installed): AutomationSpec
}