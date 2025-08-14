package com.cleanerx.app.appcleaner.core.automation.specs.hyperos

import android.content.Context
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.content.pm.PackageInfoCompat
import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.R
import com.cleanerx.app.appcleaner.core.automation.errors.NoSettingsWindowException
import com.cleanerx.app.appcleaner.core.automation.specs.AppCleanerSpecGenerator
import com.cleanerx.app.appcleaner.core.automation.specs.StorageEntryFinder
import com.cleanerx.app.appcleaner.core.automation.specs.aosp.AOSPLabels
import com.cleanerx.app.appcleaner.core.automation.specs.defaultFindAndClickClearCache
import com.cleanerx.app.automation.core.AutomationService
import com.cleanerx.app.automation.core.animation.AnimationState
import com.cleanerx.app.automation.core.animation.AnimationTool
import com.cleanerx.app.automation.core.common.crawl
import com.cleanerx.app.automation.core.common.idContains
import com.cleanerx.app.automation.core.common.idMatches
import com.cleanerx.app.automation.core.common.isClickyButton
import com.cleanerx.app.automation.core.common.isTextView
import com.cleanerx.app.automation.core.common.pkgId
import com.cleanerx.app.automation.core.common.stepper.AutomationStep
import com.cleanerx.app.automation.core.common.stepper.StepContext
import com.cleanerx.app.automation.core.common.stepper.Stepper
import com.cleanerx.app.automation.core.common.stepper.clickGesture
import com.cleanerx.app.automation.core.common.stepper.clickNormal
import com.cleanerx.app.automation.core.common.stepper.findClickableParent
import com.cleanerx.app.automation.core.common.stepper.findNode
import com.cleanerx.app.automation.core.common.textEndsWithAny
import com.cleanerx.app.automation.core.common.textMatchesAny
import com.cleanerx.app.automation.core.errors.DisabledTargetException
import com.cleanerx.app.automation.core.errors.PlanAbortException
import com.cleanerx.app.automation.core.errors.StepAbortException
import com.cleanerx.app.automation.core.specs.AutomationExplorer
import com.cleanerx.app.automation.core.specs.AutomationSpec
import com.cleanerx.app.automation.core.specs.checkIdentifiers
import com.cleanerx.app.automation.core.specs.defaultFindAndClick
import com.cleanerx.app.automation.core.specs.defaultNodeRecovery
import com.cleanerx.app.automation.core.specs.windowCheck
import com.cleanerx.app.automation.core.specs.windowCheckDefaultSettings
import com.cleanerx.app.automation.core.specs.windowLauncherDefaultSettings
import com.cleanerx.app.automation.core.waitForWindowRoot
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.Bugs.isDryRun
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.debug.toVisualStrings
import com.cleanerx.app.common.device.DeviceDetective
import com.cleanerx.app.common.device.RomType
import com.cleanerx.app.common.deviceadmin.DeviceAdminManager
import com.cleanerx.app.common.funnel.IPCFunnel
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.features.Installed
import com.cleanerx.app.common.pkgs.getPackageInfo2
import com.cleanerx.app.common.pkgs.toPkgId
import com.cleanerx.app.common.progress.withProgress
import com.cleanerx.app.main.core.GeneralSettings
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject


@Reusable
class HyperOsSpecs @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ipcFunnel: IPCFunnel,
    private val deviceDetective: DeviceDetective,
    private val hyperOsLabels: HyperOsLabels,
    private val aospLabels: AOSPLabels,
    private val deviceAdminManager: DeviceAdminManager,
    private val storageEntryFinder: StorageEntryFinder,
    private val generalSettings: GeneralSettings,
    private val stepper: Stepper,
    private val animationTool: AnimationTool,
) : AppCleanerSpecGenerator {

    override val tag: String = TAG

    override suspend fun isResponsible(pkg: Installed): Boolean {
        val romType = generalSettings.romTypeDetection.value()
        if (romType == RomType.HYPEROS) return true
        if (romType != RomType.AUTO) return false

        return deviceDetective.getROMType() == RomType.HYPEROS
    }

    override suspend fun getClearCache(pkg: Installed): AutomationSpec = object : AutomationSpec.Explorer {
        override val tag: String = TAG
        override suspend fun createPlan(): suspend AutomationExplorer.Context.() -> Unit = {
            mainPlan(pkg)
        }
    }

    private val mainPlan: suspend AutomationExplorer.Context.(Installed) -> Unit = plan@{ pkg ->
        log(TAG, INFO) { "Executing plan for ${pkg.installId} with context $this" }

        var windowPkg: Pkg.Id? = null

        val windowCheck: suspend StepContext.() -> AccessibilityNodeInfo = {
            if (stepAttempts >= 1 && pkg.hasNoSettings) {
                throw NoSettingsWindowException("${pkg.packageName} has no settings window.")
            }
            // Wait for correct base window
            host.events
                .map { it.event }
                .filter { event -> event.pkgId == SETTINGS_PKG_HYPEROS || event.pkgId == SETTINGS_PKG_AOSP }
                .mapNotNull { host.windowRoot() }
                .first { root ->
                    when {
                        root.pkgId == SETTINGS_PKG_HYPEROS && checkIdentifiers(ipcFunnel, pkg)(root) -> {
                            windowPkg = SETTINGS_PKG_HYPEROS
                            true
                        }

                        root.pkgId == SETTINGS_PKG_AOSP && checkIdentifiers(ipcFunnel, pkg)(root) -> {
                            windowPkg = SETTINGS_PKG_AOSP
                            true
                        }

                        else -> {
                            log(TAG) { "Unknown window: ${root.pkgId}" }
                            false
                        }
                    }
                }
        }

        val step = AutomationStep(
            source = TAG,
            descriptionInternal = "Storage entry (main plan) for $pkg",
            label = R.string.appcleaner_automation_progress_find_storage.toCaString(""),
            windowLaunch = windowLauncherDefaultSettings(pkg),
            windowCheck = windowCheck,
        )
        stepper.withProgress(this) { process(this@plan, step) }

        log(TAG) { "Launched window pkg was $windowPkg" }
        when (windowPkg) {
            SETTINGS_PKG_AOSP -> settingsPlan(pkg)
            SETTINGS_PKG_HYPEROS -> securityCenterPlan(pkg)
            else -> throw IllegalStateException("Unknown window: $windowPkg")
        }
    }

    private val settingsPlan: suspend AutomationExplorer.Context.(Installed) -> Unit = plan@{ pkg ->
        log(TAG, INFO) { "Executing AOSP settings plan for ${pkg.installId} with context $this" }

        run {
            val storageEntryLabels =
                aospLabels.getStorageEntryDynamic(this) + aospLabels.getStorageEntryStatic(this)

            val storageFinder = storageEntryFinder.storageFinderAOSP(storageEntryLabels, pkg)

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Storage entry (settings plan) for $pkg",
                label = R.string.appcleaner_automation_progress_find_storage.toCaString(storageEntryLabels),
                nodeRecovery = defaultNodeRecovery(pkg),
                nodeAction = defaultFindAndClick(finder = storageFinder),
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }

        run {
            val clearCacheButtonLabels =
                aospLabels.getClearCacheDynamic(this) + aospLabels.getClearCacheStatic(this)

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Clear cache (settings plan) for $pkg",
                label = R.string.appcleaner_automation_progress_find_clear_cache.toCaString(clearCacheButtonLabels),
                nodeAction = defaultFindAndClickClearCache(isDryRun = isDryRun, pkg) {
                    if (!it.isClickyButton()) false else it.textMatchesAny(clearCacheButtonLabels)
                },
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }
    }

    private val securityCenterPlan: suspend AutomationExplorer.Context.(Installed) -> Unit = plan@{ pkg ->
        log(TAG, INFO) { "Executing MIUI security center plan for ${pkg.installId} with context $this" }

        val clearDataLabels = hyperOsLabels.getClearDataButtonLabels(this)
        log(TAG) { "clearDataLabels=${clearDataLabels.toVisualStrings()}" }
        val clearCacheLabels = hyperOsLabels.getClearCacheButtonLabels(this)
        log(TAG) { "clearCacheLabels=${clearCacheLabels.toVisualStrings()}" }
        val dialogTitles = hyperOsLabels.getDialogTitles(this)
        log(TAG) { "clearCacheLabels=${clearCacheLabels.toVisualStrings()}" }
        val manageSpaceLabels = hyperOsLabels.getManageSpaceButtonLabels(this)
        log(TAG) { "manageSpaceLabels=${manageSpaceLabels.toVisualStrings()}" }

        var useAlternativeStep = deviceAdminManager.getDeviceAdmins().contains(pkg.id).also {
            if (it) log(TAG) { "${pkg.id} is a device admin, using alternative step directly." }
        }

        if (!useAlternativeStep) {
            val action: suspend StepContext.() -> Boolean = action@{
                val clearDataTarget = findNode { it.isTextView() && it.textMatchesAny(clearDataLabels) }

                if (clearDataTarget == null) {
                    findNode { it.isTextView() && it.textMatchesAny(clearCacheLabels) }?.let {
                        useAlternativeStep = true
                        throw StepAbortException("Got 'Clear cache' instead of 'Clear data' skip the action dialog step.")
                    }

                    findNode { it.isTextView() && it.textMatchesAny(manageSpaceLabels) }?.let {
                        if (pkg.applicationInfo?.manageSpaceActivityName != null) {
                            throw PlanAbortException(
                                message = "Got 'Manage space'. App has no cache, skipping.",
                                treatAsSuccess = true,
                            )
                        }
                    }

                    return@action false
                }

                val mapped = findClickableParent(node = clearDataTarget) ?: return@action false
                try {
                    clickNormal(node = mapped)
                } catch (e: DisabledTargetException) {
                    throw when {
                        isSecurityCenterMissingPermission(context, SETTINGS_PKG_HYPEROS, TAG) -> {
                            log(TAG, WARN) { "`com.miui.securitycenter` is missing permissions: $e" }
                            SecurityCenterMissingPermissionException()
                        }

                        else -> e
                    }
                }
            }

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Clear data button (security center plan) for $pkg",
                label = R.string.appcleaner_automation_progress_find_clear_data.toCaString(clearDataLabels),
                windowCheck = windowCheckDefaultSettings(SETTINGS_PKG_HYPEROS, ipcFunnel, pkg),
                nodeRecovery = defaultNodeRecovery(pkg),
                nodeAction = action,
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }

        if (useAlternativeStep) {
            val alternativeStep = AutomationStep(
                source = TAG,
                descriptionInternal = "Clear cache button (alternative security center plan) for $pkg",
                label = R.string.appcleaner_automation_progress_find_clear_cache.toCaString(clearCacheLabels),
                windowCheck = windowCheckDefaultSettings(SETTINGS_PKG_HYPEROS, ipcFunnel, pkg),
                nodeAction = defaultFindAndClick(
                    finder = {
                        findNode { it.isTextView() && it.textMatchesAny(clearCacheLabels) }
                    }
                ),
            )
            stepper.withProgress(this) { process(this@plan, alternativeStep) }
        } else {
            // This may be skipped when HyperOS just shows a 'Clear cache' option

            // Clear data
            // -> Clear data
            // -> Clear cache
            // -> Cancel

            val windowCheck: suspend StepContext.() -> AccessibilityNodeInfo = {
                // Wait till the dialog is shown
                host.events.first { _ ->
                    val root = host.windowRoot() ?: return@first false
                    if (root.pkgId != SETTINGS_PKG_HYPEROS) return@first false
                    root.crawl().map { it.node }.any { it.idContains("id/alertTitle") }
                }
                log(TAG) { "Settling-Check:  Got the right window, now waiting for dialog to settle..." }
                val noAnimations: Boolean = animationTool.getState() == AnimationState.DISABLED
                if (noAnimations) log(TAG) { "Settling-Check: Animations are disabled, using short debounce." }

                // Now we have to make sure the BottomSheetDialog animation is settled
                val settledTargetPosition = host.events
                    .mapNotNull { host.windowRoot() }
                    .mapNotNull { root ->
                        val rect = Rect()
                        (host.service as AutomationService).windowRoot()?.getBoundsInScreen(rect)
                        log(TAG) { "Settling-Check0: Window Root: $rect" }
                        root.crawl().map { it.node }.singleOrNull {
                            it.textMatchesAny(clearCacheLabels)
                        }
                    }
                    .map { Rect().apply { it.getBoundsInScreen(this) } }
                    .onEach { log(TAG) { "Settling-Check1: $it" } }
                    .distinctUntilChanged()
                    .onEach { log(TAG) { "Settling-Check2: $it" } }
                    .debounce(if (noAnimations) 100 else 500)
                    .onEach { log(TAG) { "Settling-Check3: $it" } }
                    .first()
                log(TAG) { "Settling-Check: Target has settled on $settledTargetPosition" }
                host.waitForWindowRoot()
            }

            val settingsPkgInfo = androidContext.packageManager.getPackageInfo2(SETTINGS_PKG_HYPEROS)
            val versionCode = settingsPkgInfo?.let { PackageInfoCompat.getLongVersionCode(it) }
            val versionName = settingsPkgInfo?.versionName

            /**
             * First it was a clickable TextView
             * Then an unclickable RadioButton
             * Now it is usually an unclickable TextView, wtf Xiaomi
             */
            val action: suspend StepContext.() -> Boolean = action@{
                var needsClickGesture = false
                val target = findNode { node ->
                    if (!node.textMatchesAny(clearCacheLabels)) return@findNode false
                    needsClickGesture = !node.isClickable
                    log(TAG) { "needsClickGesture=$needsClickGesture Version is $versionName ($versionCode)" }
                    true
                }
                if (target == null) return@action false
                when {
                    needsClickGesture -> clickGesture(node = target)
                    else -> clickNormal(node = target)
                }
            }

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Clear cache button (security center plan) for $pkg",
                label = R.string.appcleaner_automation_progress_find_clear_cache.toCaString(clearCacheLabels),
                windowCheck = windowCheck,
                nodeAction = action,
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }

        // Clear cache?
        // -> Cancel        -> Ok
        run {
            val windowCheck = windowCheck { event, root ->
                if (root.pkgId != SETTINGS_PKG_HYPEROS) return@windowCheck false
                return@windowCheck root.crawl().map { it.node }.any { subNode ->
                    // This is required to relax the match on the dialog texts
                    // Otherwise it could detect the clear cache button as match
                    if (!subNode.idContains("id/alertTitle")) return@any false
                    return@any when {
                        subNode.textMatchesAny(dialogTitles) -> true
                        subNode.textMatchesAny(dialogTitles.map { it.replace("?", "") }) -> true
                        subNode.textMatchesAny(dialogTitles.map { "$it?" }) -> true
                        subNode.textEndsWithAny(clearCacheLabels.map { "$it?" }) -> true
                        subNode.textEndsWithAny(clearCacheLabels) -> true
                        else -> false
                    }
                }
            }

            val action: suspend StepContext.() -> Boolean = action@{
                val target = findNode { node ->
                    if (!node.isClickyButton()) false
                    else when (isDryRun) {
                        true -> node.idMatches("android:id/button2")
                        false -> node.idMatches("android:id/button1")
                    }

                } ?: return@action false
                clickNormal(isDryRun = isDryRun, node = target)
            }

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Confirm clear cache (security center plan) for $pkg",
                label = R.string.appcleaner_automation_progress_find_ok_confirmation.toCaString(""),
                windowCheck = windowCheck,
                nodeAction = action,
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: HyperOsSpecs): AppCleanerSpecGenerator
    }

    companion object {
        val TAG: String = logTag("AppCleaner", "Automation", "HyperOS", "Specs")
        private val SETTINGS_PKG_HYPEROS = "com.miui.securitycenter".toPkgId()
        private val SETTINGS_PKG_AOSP = "com.android.settings".toPkgId()

    }
}