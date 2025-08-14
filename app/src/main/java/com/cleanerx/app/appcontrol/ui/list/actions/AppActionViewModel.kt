package com.cleanerx.app.appcontrol.ui.list.actions

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.MainDirections
import com.cleanerx.app.appcontrol.core.AppControl
import com.cleanerx.app.appcontrol.core.AppInfo
import com.cleanerx.app.appcontrol.core.createGooglePlayIntent
import com.cleanerx.app.appcontrol.core.createSystemSettingsIntent
import com.cleanerx.app.appcontrol.core.export.AppExportTask
import com.cleanerx.app.appcontrol.core.forcestop.ForceStopTask
import com.cleanerx.app.appcontrol.core.toggle.AppControlToggleTask
import com.cleanerx.app.appcontrol.core.uninstall.UninstallException
import com.cleanerx.app.appcontrol.core.uninstall.UninstallTask
import com.cleanerx.app.appcontrol.ui.list.actions.items.AppStoreActionVH
import com.cleanerx.app.appcontrol.ui.list.actions.items.ExcludeActionVH
import com.cleanerx.app.appcontrol.ui.list.actions.items.ExportActionVH
import com.cleanerx.app.appcontrol.ui.list.actions.items.ForceStopActionVH
import com.cleanerx.app.appcontrol.ui.list.actions.items.InfoSizeVH
import com.cleanerx.app.appcontrol.ui.list.actions.items.InfoUsageVH
import com.cleanerx.app.appcontrol.ui.list.actions.items.LaunchActionVH
import com.cleanerx.app.appcontrol.ui.list.actions.items.SystemSettingsActionVH
import com.cleanerx.app.appcontrol.ui.list.actions.items.ToggleActionVH
import com.cleanerx.app.appcontrol.ui.list.actions.items.UninstallActionVH
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.navigation.navArgs
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.features.InstallDetails
import com.cleanerx.app.common.pkgs.getLaunchIntent
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.exclusion.core.ExclusionManager
import com.cleanerx.app.exclusion.core.current
import com.cleanerx.app.exclusion.core.save
import com.cleanerx.app.exclusion.core.types.Exclusion
import com.cleanerx.app.exclusion.core.types.PkgExclusion
import com.cleanerx.app.main.core.taskmanager.TaskManager
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import javax.inject.Inject


@HiltViewModel
class AppActionViewModel @Inject constructor(
    handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    @ApplicationContext private val context: Context,
    appControl: AppControl,
    private val taskManager: TaskManager,
    private val exclusionManager: ExclusionManager,
) : ViewModel3(dispatcherProvider) {

    private val navArgs by handle.navArgs<AppActionDialogArgs>()
    private val pkgId: Pkg.Id = navArgs.pkgId

    init {
        appControl.state
            .map { state -> state.data?.apps?.singleOrNull { it.pkg.id == pkgId } }
            .filter { it == null }
            .take(1)
            .onEach {
                log(TAG) { "App data for $pkgId is no longer available" }
                popNavStack()
            }
            .launchInViewModel()
    }

    val events = SingleLiveEvent<AppActionEvents>()

    val state = combineTransform(
        appControl.state.mapNotNull { state -> state.data?.apps?.singleOrNull { it.pkg.id == pkgId } },
        appControl.state,
        exclusionManager.exclusions,
        appControl.progress,
    ) { appInfo, state, _, progress ->
        val baseState = State(
            appInfo = appInfo,
            progress = progress ?: Progress.Data(),
        )
        emit(baseState)

        val sizeAction = appInfo.sizes?.let {
            InfoSizeVH.Item(
                appInfo,
                onClicked = {
                    // TODO nicer target than this?
                    val intent = Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        errorEvents.postValue(e)
                    }
                }
            )
        }

        val usageAction = InfoUsageVH.Item(
            appInfo,
            onClicked = {
                try {
                    try {
                        val wellBeing = Intent().apply {
                            component = ComponentName(
                                "com.google.android.apps.wellbeing",
                                "com.google.android.apps.wellbeing.settings.TopLevelSettingsActivity"
                            )
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(wellBeing)
                    } catch (e: ActivityNotFoundException) {
                        val fallback = appInfo.createSystemSettingsIntent(context)
                        context.startActivity(fallback)
                    }
                } catch (e: Exception) {
                    errorEvents.postValue(e)
                }
            }
        )

        val launchAction = appInfo.pkg.id.getLaunchIntent(context)
            ?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            ?.let { intent ->
                LaunchActionVH.Item(
                    appInfo = appInfo,
                    onLaunch = {
                        try {
                            context.startActivity(intent)
                        } catch (e: ActivityNotFoundException) {
                            errorEvents.postValue(e)
                        } catch (e: SecurityException) {
                            errorEvents.postValue(e)
                        }
                    }
                )
            }

        val forceStopAction = if (state.canForceStop && appInfo.canBeStopped) {
            ForceStopActionVH.Item(
                appInfo = appInfo,
                onForceStop = {
                    launch {
                        val result = taskManager.submit(ForceStopTask(setOf(appInfo.installId))) as ForceStopTask.Result
                        events.postValue(AppActionEvents.ShowResult(result))
                    }
                }
            )
        } else {
            null
        }

        val systemSettingsAction = SystemSettingsActionVH.Item(
            appInfo = appInfo,
            onSettings = {
                val intent = it.createSystemSettingsIntent(context)
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    log(TAG, ERROR) { "Launching system settings intent failed: ${e.asLog()}" }
                    errorEvents.postValue(e)
                }
            }
        )

        val existingExclusion = exclusionManager
            .current()
            .filterIsInstance<Exclusion.Pkg>()
            .firstOrNull { it.match(appInfo.id) }

        val excludeAction = ExcludeActionVH.Item(
            appInfo = appInfo,
            exclusion = existingExclusion,
            onExclude = {
                launch {
                    if (existingExclusion != null) {
                        MainDirections.goToPkgExclusionEditor(
                            exclusionId = existingExclusion.id,
                            initial = null,
                        ).navigate()
                    } else {
                        val newExcl = PkgExclusion(pkgId = appInfo.id)
                        exclusionManager.save(newExcl)
                    }
                }
            },
        )

        val appStoreAction = (appInfo.pkg as? InstallDetails)
            ?.takeIf { it.installerInfo.installer != null }
            ?.let {
                AppStoreActionVH.Item(
                    appInfo = appInfo,
                    onAppStore = { info ->
                        val intent = info.createGooglePlayIntent(context)
                        context.startActivity(intent)
                    }
                )
            }

        val uninstallAction = if (appInfo.canBeDeleted) {
            UninstallActionVH.Item(
                appInfo = appInfo,
                onItemClicked = { info ->
                    val task = UninstallTask(setOf(info.installId))
                    launch {
                        val result = taskManager.submit(task) as UninstallTask.Result
                        if (result.failed.isNotEmpty()) throw UninstallException(installId = result.failed.first())
                        else events.postValue(AppActionEvents.ShowResult(result))
                    }
                }
            )
        } else {
            null
        }

        val disableAction = if (state.canToggle && appInfo.canBeToggled) {
            ToggleActionVH.Item(
                appInfo = appInfo,
                onToggle = {
                    val task = AppControlToggleTask(setOf(appInfo.installId))
                    launch {
                        val result = taskManager.submit(task) as AppControlToggleTask.Result
                        events.postValue(AppActionEvents.ShowResult(result))
                    }
                }
            )
        } else {
            null
        }

        val exportaction = if (appInfo.canBeExported) {
            ExportActionVH.Item(
                appInfo = appInfo,
                onBackup = {
                    events.postValue(AppActionEvents.SelectExportPath(it, Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)))
                }
            )
        } else {
            null
        }

        val finalState = baseState.copy(
            actions = listOfNotNull(
                sizeAction,
                usageAction,
                launchAction,
                forceStopAction,
                systemSettingsAction,
                appStoreAction,
                excludeAction,
                disableAction,
                uninstallAction,
                exportaction,
            ),
            progress = progress,
        )
        emit(finalState)
    }
        .asLiveData2()

    fun exportApp(saveDir: Uri?) = launch {
        if (saveDir == null) {
            log(TAG, WARN) { "Export failed, no path picked" }
            return@launch
        }
        log(TAG) { "exportApp($saveDir)" }

        val result = taskManager.submit(
            AppExportTask(
                targets = setOf(state.value!!.appInfo.installId),
                savePath = saveDir,
            )
        ) as AppExportTask.Result

        events.postValue(AppActionEvents.ShowResult(result))
    }

    data class State(
        val appInfo: AppInfo,
        val progress: Progress.Data?,
        val actions: List<AppActionAdapter.Item>? = null,
    )

    companion object {
        private val TAG = logTag("AppControl", "Action", "Dialog", "ViewModel")
    }
}