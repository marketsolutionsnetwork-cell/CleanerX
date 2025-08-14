package com.cleanerx.app.appcleaner.core.automation.specs.lge

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.R
import com.cleanerx.app.appcleaner.core.automation.specs.AppCleanerSpecGenerator
import com.cleanerx.app.appcleaner.core.automation.specs.StorageEntryFinder
import com.cleanerx.app.appcleaner.core.automation.specs.defaultFindAndClickClearCache
import com.cleanerx.app.appcleaner.core.automation.specs.huawei.HuaweiSpecs.Companion.SETTINGS_PKG
import com.cleanerx.app.automation.core.common.isClickyButton
import com.cleanerx.app.automation.core.common.stepper.AutomationStep
import com.cleanerx.app.automation.core.common.stepper.Stepper
import com.cleanerx.app.automation.core.common.textMatchesAny
import com.cleanerx.app.automation.core.specs.AutomationExplorer
import com.cleanerx.app.automation.core.specs.AutomationSpec
import com.cleanerx.app.automation.core.specs.defaultFindAndClick
import com.cleanerx.app.automation.core.specs.defaultNodeRecovery
import com.cleanerx.app.automation.core.specs.windowCheckDefaultSettings
import com.cleanerx.app.automation.core.specs.windowLauncherDefaultSettings
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.device.DeviceDetective
import com.cleanerx.app.common.device.RomType
import com.cleanerx.app.common.funnel.IPCFunnel
import com.cleanerx.app.common.hasApiLevel
import com.cleanerx.app.common.pkgs.features.Installed
import com.cleanerx.app.common.progress.withProgress
import com.cleanerx.app.main.core.GeneralSettings
import javax.inject.Inject

@Reusable
class LGESpecs @Inject constructor(
    ipcFunnel: IPCFunnel,
    private val deviceDetective: DeviceDetective,
    private val lgeLabels: LGELabels,
    private val storageEntryFinder: StorageEntryFinder,
    private val generalSettings: GeneralSettings,
    private val stepper: Stepper,
) : AppCleanerSpecGenerator {

    override val tag = TAG

    override suspend fun isResponsible(pkg: Installed): Boolean {
        val romType = generalSettings.romTypeDetection.value()
        if (romType == RomType.LGUX) return true
        if (romType != RomType.AUTO) return false

        return hasApiLevel(29) && deviceDetective.getROMType() == RomType.LGUX
    }

    override suspend fun getClearCache(pkg: Installed): AutomationSpec = object : AutomationSpec.Explorer {
        override val tag: String = TAG
        override suspend fun createPlan(): suspend AutomationExplorer.Context.() -> Unit = {
            mainPlan(pkg)
        }
    }

    private val mainPlan: suspend AutomationExplorer.Context.(Installed) -> Unit = plan@{ pkg ->
        log(TAG, INFO) { "Executing plan for ${pkg.installId} with context $this" }

        run {
            val storageEntryLabels = lgeLabels.getStorageEntryDynamic(this) + lgeLabels.getStorageEntryLabels(this)
            log(TAG) { "storageEntryLabels=$storageEntryLabels" }

            val storageFinder = storageEntryFinder.storageFinderAOSP(storageEntryLabels, pkg)

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Storage entry for $pkg",
                label = R.string.appcleaner_automation_progress_find_storage.toCaString(storageEntryLabels),
                windowLaunch = windowLauncherDefaultSettings(pkg),
                windowCheck = windowCheckDefaultSettings(SETTINGS_PKG, ipcFunnel, pkg),
                nodeRecovery = defaultNodeRecovery(pkg),
                nodeAction = defaultFindAndClick(finder = storageFinder),
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }

        run {
            val clearCacheButtonLabels = lgeLabels.getClearCacheDynamic(this) + lgeLabels.getClearCacheLabels(this)

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Clear cache for $pkg",
                label = R.string.appcleaner_automation_progress_find_clear_cache.toCaString(clearCacheButtonLabels),
                windowCheck = windowCheckDefaultSettings(SETTINGS_PKG, ipcFunnel, pkg),
                nodeAction = defaultFindAndClickClearCache(isDryRun = Bugs.isDryRun, pkg) {
                    if (!it.isClickyButton()) false else it.textMatchesAny(clearCacheButtonLabels)
                },
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: LGESpecs): AppCleanerSpecGenerator
    }

    companion object {
        val TAG: String = logTag("AppCleaner", "Automation", "LGE", "Specs")
    }
}