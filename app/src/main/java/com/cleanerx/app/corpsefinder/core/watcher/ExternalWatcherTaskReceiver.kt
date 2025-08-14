package com.cleanerx.app.corpsefinder.core.watcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.common.coroutine.AppScope
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.corpsefinder.core.CorpseFinderSettings
import com.cleanerx.app.corpsefinder.core.tasks.UninstallWatcherTask
import com.cleanerx.app.main.core.taskmanager.TaskManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ExternalWatcherTaskReceiver : BroadcastReceiver() {

    @Inject @AppScope lateinit var appScope: CoroutineScope
    @Inject lateinit var taskManager: TaskManager
    @Inject lateinit var corpseFinderSettings: CorpseFinderSettings
    @Inject lateinit var uninstallWatcherNotifications: UninstallWatcherNotifications

    override fun onReceive(context: Context, intent: Intent) {
        log(TAG) { "onReceive($context,$intent)" }
        if (intent.action != TASK_INTENT) {
            log(TAG, ERROR) { "Unknown intent: $intent" }
            return
        }

        val externalTask = intent.getParcelableExtra<ExternalWatcherTask>(EXTRA_TASK)

        if (externalTask == null) {
            log(TAG, WARN) { "Task was NULL: $intent ($context)" }
            return
        } else {
            log(TAG, INFO) { "Received task is $externalTask" }
        }

        val asyncPi = goAsync()

        Bugs.leaveBreadCrumb("Watcher task event")

        appScope.launch {
            uninstallWatcherNotifications.clearNotifications()

            val internalTask = when (externalTask) {
                is ExternalWatcherTask.Delete -> UninstallWatcherTask(
                    target = externalTask.target,
                    autoDelete = true
                )
            }

            try {
                log(TAG) { "Submitting task: $internalTask" }
                taskManager.submit(internalTask)
            } catch (e: Exception) {
                log(TAG, ERROR) { "Uninstall task ($internalTask) failed: ${e.asLog()}" }
            }
        }

        appScope.launch {
            delay(3000)
            log(TAG) { "Finished watcher trigger" }
            asyncPi.finish()
        }
    }

    companion object {
        const val EXTRA_TASK = "corpsefinder.watcher.uninstall.task"
        const val TASK_INTENT = "corpsefinder.watcher.uninstall.intent.NEW_TASK"
        internal val TAG = logTag("CorpseFinder", "Watcher", "Task", "Receiver")
    }
}
