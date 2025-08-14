package com.cleanerx.app.appcleaner.core.automation.specs.funtouchos

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.R
import com.cleanerx.app.appcleaner.core.automation.specs.AppCleanerSpecGenerator
import com.cleanerx.app.appcleaner.core.automation.specs.StorageEntryFinder
import com.cleanerx.app.appcleaner.core.automation.specs.clickClearCache
import com.cleanerx.app.automation.core.common.stepper.AutomationStep
import com.cleanerx.app.automation.core.common.stepper.StepContext
import com.cleanerx.app.automation.core.common.stepper.Stepper
import com.cleanerx.app.automation.core.common.stepper.clickNormal
import com.cleanerx.app.automation.core.common.stepper.findClickableParent
import com.cleanerx.app.automation.core.common.stepper.findNode
import com.cleanerx.app.automation.core.common.textMatchesAny
import com.cleanerx.app.automation.core.specs.AutomationExplorer
import com.cleanerx.app.automation.core.specs.AutomationSpec
import com.cleanerx.app.automation.core.specs.defaultNodeRecovery
import com.cleanerx.app.automation.core.specs.windowCheckDefaultSettings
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
import com.cleanerx.app.common.funnel.IPCFunnel
import com.cleanerx.app.common.hasApiLevel
import com.cleanerx.app.common.pkgs.features.Installed
import com.cleanerx.app.common.pkgs.toPkgId
import com.cleanerx.app.common.progress.withProgress
import com.cleanerx.app.main.core.GeneralSettings
import javax.inject.Inject

@Reusable
class FuntouchOSSpecs @Inject constructor(
    private val ipcFunnel: IPCFunnel,
    private val deviceDetective: DeviceDetective,
    private val funtouchLabels: FuntouchOSLabels,
    private val storageEntryFinder: StorageEntryFinder,
    private val generalSettings: GeneralSettings,
    private val stepper: Stepper,
) : AppCleanerSpecGenerator {

    override val tag: String = TAG

    override suspend fun isResponsible(pkg: Installed): Boolean {
        val romType = generalSettings.romTypeDetection.value()
        if (romType == RomType.FUNTOUCHOS) return true
        if (romType != RomType.AUTO) return false

        return deviceDetective.getROMType() == RomType.FUNTOUCHOS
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
            val storageEntryLabels =
                funtouchLabels.getStorageEntryDynamic(this) + funtouchLabels.getStorageEntryStatic(this)
            log(TAG) { "storageEntryLabels=${storageEntryLabels.toVisualStrings()}" }

            val storageFinder = storageEntryFinder.storageFinderAOSP(storageEntryLabels, pkg)

            val action: suspend StepContext.() -> Boolean = action@{
                val target = storageFinder() ?: return@action false
                val mapped = findClickableParent(
                    maxNesting = when {
                        hasApiLevel(29) -> 4
                        else -> 6
                    },
                    node = target
                ) ?: return@action false
                clickNormal(node = mapped)
            }

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Storage entry for $pkg",
                label = R.string.appcleaner_automation_progress_find_storage.toCaString(storageEntryLabels),
                windowLaunch = windowLauncherDefaultSettings(pkg),
                windowCheck = windowCheckDefaultSettings(SETTINGS_PKG, ipcFunnel, pkg),
                nodeRecovery = defaultNodeRecovery(pkg),
                nodeAction = action,
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }

        run {
            val clearCacheButtonLabels =
                funtouchLabels.getClearCacheDynamic(this) + funtouchLabels.getClearCacheStatic(this)
            log(TAG) { "clearCacheButtonLabels=${clearCacheButtonLabels.toVisualStrings()}" }

            val action: suspend StepContext.() -> Boolean = action@{
                var target = findNode { node ->
                    node.textMatchesAny(clearCacheButtonLabels)
                } ?: return@action false

                if (!target.isClickable) {
                    log(tag) { "'Clear cache' element was not clickable: $target" }
                    target = findClickableParent(node = target) ?: return@action false
                    log(tag) { "Using clickable parent: $target" }
                }

                clickClearCache(isDryRun = Bugs.isDryRun, pkg, node = target)
            }

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Clear cache for $pkg",
                label = R.string.appcleaner_automation_progress_find_clear_cache.toCaString(clearCacheButtonLabels),
                windowCheck = windowCheckDefaultSettings(SETTINGS_PKG, ipcFunnel, pkg),
                nodeAction = action,
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: FuntouchOSSpecs): AppCleanerSpecGenerator
    }

    companion object {
        val SETTINGS_PKG = "com.android.settings".toPkgId()

        val TAG: String = logTag("AppCleaner", "Automation", "FuntouchOS", "Spec")
    }

}
