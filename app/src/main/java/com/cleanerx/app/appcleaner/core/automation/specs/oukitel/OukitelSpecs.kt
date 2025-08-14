package com.cleanerx.app.appcleaner.core.automation.specs.oukitel

import android.view.accessibility.AccessibilityNodeInfo
import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.R
import com.cleanerx.app.appcleaner.core.automation.errors.NoSettingsWindowException
import com.cleanerx.app.appcleaner.core.automation.specs.AppCleanerSpecGenerator
import com.cleanerx.app.appcleaner.core.automation.specs.StorageEntryFinder
import com.cleanerx.app.appcleaner.core.automation.specs.aosp.AOSPLabels
import com.cleanerx.app.appcleaner.core.automation.specs.defaultFindAndClickClearCache
import com.cleanerx.app.automation.core.common.crawl
import com.cleanerx.app.automation.core.common.isClickyButton
import com.cleanerx.app.automation.core.common.pkgId
import com.cleanerx.app.automation.core.common.stepper.AutomationStep
import com.cleanerx.app.automation.core.common.stepper.StepContext
import com.cleanerx.app.automation.core.common.stepper.Stepper
import com.cleanerx.app.automation.core.common.textMatchesAny
import com.cleanerx.app.automation.core.specs.AutomationExplorer
import com.cleanerx.app.automation.core.specs.AutomationSpec
import com.cleanerx.app.automation.core.specs.defaultFindAndClick
import com.cleanerx.app.automation.core.specs.defaultNodeRecovery
import com.cleanerx.app.automation.core.specs.windowCheck
import com.cleanerx.app.automation.core.specs.windowLauncherDefaultSettings
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.debug.toVisualStrings
import com.cleanerx.app.common.device.DeviceDetective
import com.cleanerx.app.common.device.RomType
import com.cleanerx.app.common.pkgs.features.Installed
import com.cleanerx.app.common.pkgs.toPkgId
import com.cleanerx.app.common.progress.withProgress
import com.cleanerx.app.main.core.GeneralSettings
import javax.inject.Inject

@Reusable
class OukitelSpecs @Inject constructor(
    private val deviceDetective: DeviceDetective,
    private val aospLabels: AOSPLabels,
    private val storageEntryFinder: StorageEntryFinder,
    private val generalSettings: GeneralSettings,
    private val stepper: Stepper,
) : AppCleanerSpecGenerator {

    override val tag: String = TAG

    override suspend fun isResponsible(pkg: Installed): Boolean {
        val romType = generalSettings.romTypeDetection.value()
        if (romType == RomType.OUKITEL) return true
        if (romType != RomType.AUTO) return false

        return deviceDetective.getROMType() == RomType.OUKITEL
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
            val windowCheck: suspend StepContext.() -> AccessibilityNodeInfo = {
                if (stepAttempts >= 1 && pkg.hasNoSettings) {
                    throw NoSettingsWindowException("${pkg.packageName} has no settings window.")
                }
                val candidates = aospLabels.getSettingsTitleDynamic(hostContext)
                windowCheck { _, root ->
                    if (root.pkgId != SETTINGS_PKG) return@windowCheck false
                    root.crawl().map { it.node }.any { it.textMatchesAny(candidates) }
                }()
            }

            val storageEntryLabels =
                aospLabels.getStorageEntryDynamic(this) + aospLabels.getStorageEntryStatic(this)
            log(TAG) { "storageEntryLabels=${storageEntryLabels.toVisualStrings()}" }

            val storageFinder = storageEntryFinder.storageFinderAOSP(storageEntryLabels, pkg)

            val step = AutomationStep(
                source = tag,
                descriptionInternal = "Storage entry for $pkg",
                label = R.string.appcleaner_automation_progress_find_storage.toCaString(storageEntryLabels),
                windowLaunch = windowLauncherDefaultSettings(pkg),
                windowCheck = windowCheck,
                nodeRecovery = defaultNodeRecovery(pkg),
                nodeAction = defaultFindAndClick(finder = storageFinder),
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }

        run {
            val clearCacheButtonLabels =
                aospLabels.getClearCacheDynamic(this) + aospLabels.getClearCacheStatic(this)
            log(TAG) { "clearCacheButtonLabels=${clearCacheButtonLabels.toVisualStrings()}" }

            val windowCheck: suspend StepContext.() -> AccessibilityNodeInfo = {
                windowCheck { _, root ->
                    if (root.pkgId != SETTINGS_PKG) return@windowCheck false
                    root.crawl().map { it.node }.any { it.textMatchesAny(clearCacheButtonLabels) }
                }()
            }

            val step = AutomationStep(
                source = tag,
                descriptionInternal = "Clear cache button for $pkg",
                label = R.string.appcleaner_automation_progress_find_clear_cache.toCaString(clearCacheButtonLabels),
                windowCheck = windowCheck,
                nodeAction = defaultFindAndClickClearCache(isDryRun = Bugs.isDryRun, pkg) {
                    if (!it.isClickyButton()) false else it.textMatchesAny(clearCacheButtonLabels)
                },
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: OukitelSpecs): AppCleanerSpecGenerator
    }

    companion object {
        val SETTINGS_PKG = "com.android.settings".toPkgId()
        val TAG: String = logTag("AppCleaner", "Automation", "OUKITEL", "Specs")
    }

}
