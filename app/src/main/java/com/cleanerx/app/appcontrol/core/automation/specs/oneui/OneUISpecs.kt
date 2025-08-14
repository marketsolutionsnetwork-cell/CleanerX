package com.cleanerx.app.appcontrol.core.automation.specs.oneui

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.R
import com.cleanerx.app.appcontrol.core.automation.specs.AppControlSpecGenerator
import com.cleanerx.app.appcontrol.core.automation.specs.aosp.AOSPSpecs
import com.cleanerx.app.automation.core.common.crawl
import com.cleanerx.app.automation.core.common.pkgId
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
import com.cleanerx.app.automation.core.specs.windowCheck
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
import com.cleanerx.app.common.pkgs.features.Installed
import com.cleanerx.app.common.pkgs.toPkgId
import com.cleanerx.app.common.progress.withProgress
import com.cleanerx.app.main.core.GeneralSettings
import javax.inject.Inject

@Reusable
class OneUISpecs @Inject constructor(
    private val ipcFunnel: IPCFunnel,
    private val deviceDetective: DeviceDetective,
    private val oneUILabels: OneUILabels,
    private val generalSettings: GeneralSettings,
    private val stepper: Stepper,
) : AppControlSpecGenerator {

    override val tag: String = TAG

    override suspend fun isResponsible(pkg: Installed): Boolean {
        val romType = generalSettings.romTypeDetection.value()
        if (romType == RomType.ONEUI) return true
        if (romType != RomType.AUTO) return false

        return deviceDetective.getROMType() == RomType.ONEUI
    }

    override suspend fun getForceStop(pkg: Installed): AutomationSpec = object : AutomationSpec.Explorer {
        override val tag: String = TAG
        override suspend fun createPlan(): suspend AutomationExplorer.Context.() -> Unit = {
            mainPlan(pkg)
        }
    }

    private val mainPlan: suspend AutomationExplorer.Context.(Installed) -> Unit = plan@{ pkg ->
        log(TAG, INFO) { "Executing plan for ${pkg.installId} with context $this" }

        val forceStopLabels = oneUILabels.getForceStopButtonDynamic(this)
        var wasDisabled = false

        run {
            val action: suspend StepContext.() -> Boolean = action@{
                val target = findNode { it.textMatchesAny(forceStopLabels) } ?: return@action false
                val mapped = findClickableParent(includeSelf = true, node = target) ?: return@action false
                if (mapped.isEnabled) {
                    clickNormal(node = mapped)
                } else {
                    wasDisabled = true
                    true
                }
            }

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Force stop button for $pkg",
                label = R.string.appcontrol_automation_progress_find_force_stop.toCaString(forceStopLabels),
                windowLaunch = windowLauncherDefaultSettings(pkg),
                windowCheck = windowCheckDefaultSettings(SETTINGS_PKG, ipcFunnel, pkg),
                nodeRecovery = defaultNodeRecovery(pkg),
                nodeAction = action,
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }

        if (wasDisabled) {
            log(AOSPSpecs.TAG) { "Force stop button was disabled, app is already stopped." }
            return@plan
        }

        run {
            val titleLbl = oneUILabels.getForceStopDialogTitleDynamic(this) + forceStopLabels.map { "$it?" }
            val okLbl = oneUILabels.getForceStopDialogOkDynamic(this)
            val cancelLbl = oneUILabels.getForceStopDialogCancelDynamic(this)

            val windowCheck = windowCheck { _, root ->
                if (root.pkgId != SETTINGS_PKG) return@windowCheck false
                root.crawl().map { it.node }.any { subNode -> subNode.textMatchesAny(titleLbl) }
            }

            val action: suspend StepContext.() -> Boolean = action@{
                val target = findNode {
                    when (Bugs.isDryRun) {
                        true -> it.textMatchesAny(cancelLbl)
                        false -> it.textMatchesAny(okLbl)
                    }
                } ?: return@action false
                val mapped = findClickableParent(includeSelf = true, node = target) ?: return@action false
                clickNormal(node = mapped)
            }

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Confirm force stop for $pkg",
                label = R.string.appcleaner_automation_progress_find_ok_confirmation.toCaString(titleLbl + okLbl),
                windowCheck = windowCheck,
                nodeAction = action,
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: OneUISpecs): AppControlSpecGenerator
    }

    companion object {
        val SETTINGS_PKG = "com.android.settings".toPkgId()

        val TAG: String = logTag("AppControl", "Automation", "Samsung", "Specs")
    }

}
