package com.cleanerx.app.appcleaner.core.automation.specs

import com.cleanerx.app.automation.core.specs.AutomationSpec
import com.cleanerx.app.automation.core.specs.SpecGenerator
import com.cleanerx.app.common.pkgs.features.Installed

interface AppCleanerSpecGenerator : SpecGenerator {

    suspend fun getClearCache(pkg: Installed): AutomationSpec
}