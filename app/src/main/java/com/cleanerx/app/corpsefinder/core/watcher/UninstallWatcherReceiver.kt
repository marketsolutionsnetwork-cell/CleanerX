package com.cleanerx.app.corpsefinder.core.watcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.appcontrol.core.AppControl
import com.cleanerx.app.common.coroutine.AppScope
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.pkgs.toPkgId
import com.cleanerx.app.corpsefinder.core.CorpseFinderSettings
import com.cleanerx.app.corpsefinder.core.tasks.UninstallWatcherTask
import com.cleanerx.app.main.core.taskmanager.TaskManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class UninstallWatcherReceiver : BroadcastReceiver() {

    @Inject @AppScope lateinit var appScope: CoroutineScope
    @Inject lateinit var taskManager: TaskManager
    @Inject lateinit var corpseFinderSettings: CorpseFinderSettings

    override fun onReceive(context: Context, intent: Intent) {
        log(TAG) { "onReceive($context,$intent)" }
        if (intent.action != Intent.ACTION_PACKAGE_FULLY_REMOVED) {
            log(TAG, ERROR) { "Unknown intent: $intent" }
            return
        }

        val uri = intent.data
        val pkg = uri?.schemeSpecificPart?.toPkgId()
        if (pkg == null) {
            log(TAG, ERROR) { "Package data was null" }
            return
        }

        log(TAG, INFO) { "$pkg was uninstalled" }

        if (AppControl.lastUninstalledPkg == pkg) {
            log(TAG, INFO) { "We uninstall this app, but let's still do our thing :)" }
        }

        val asyncPi = goAsync()

        Bugs.leaveBreadCrumb("Uninstall event")

        appScope.launch {
            if (!corpseFinderSettings.isWatcherEnabled.value()) {
                log(TAG, WARN) { "Uninstall watcher is disabled in settings, skipping." }
                return@launch
            }

            val task = UninstallWatcherTask(
                target = pkg,
                autoDelete = corpseFinderSettings.isWatcherAutoDeleteEnabled.value()
            )
            try {
                log(TAG) { "Submitting task: $task" }
                taskManager.submit(task)
            } catch (e: Exception) {
                log(TAG, ERROR) { "Uninstall task ($task) failed: ${e.asLog()}" }
            }
        }

        appScope.launch {
            delay(3000)
            log(TAG) { "Finished watcher trigger" }
            asyncPi.finish()
        }
    }

    companion object {
        internal val TAG = logTag("CorpseFinder", "Watcher", "Uninstall", "Receiver")
    }
}
