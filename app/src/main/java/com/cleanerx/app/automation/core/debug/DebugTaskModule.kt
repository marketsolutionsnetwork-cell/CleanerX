package com.cleanerx.app.automation.core.debug

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import dagger.Binds
import dagger.Module
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.automation.core.AutomationHost
import com.cleanerx.app.automation.core.AutomationModule
import com.cleanerx.app.automation.core.AutomationTask
import com.cleanerx.app.automation.core.common.crawl
import com.cleanerx.app.automation.core.waitForWindowRoot
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.funnel.IPCFunnel
import com.cleanerx.app.common.progress.updateProgressPrimary
import com.cleanerx.app.common.progress.updateProgressSecondary
import com.cleanerx.app.main.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class DebugTaskModule @AssistedInject constructor(
    @Assisted automationHost: AutomationHost,
    @Assisted private val moduleScope: CoroutineScope,
    val ipcFunnel: IPCFunnel
) : AutomationModule(automationHost) {

    override suspend fun process(task: AutomationTask): AutomationTask.Result {
        log(TAG) { "process(): $task" }
        updateProgressPrimary("Debug: Accessibility service")
        updateProgressSecondary("Setting host options...")
        host.changeOptions {
            AutomationHost.Options(
                showOverlay = false,
                passthrough = true,
                controlPanelTitle = caString { "Debug module is active" },
                accessibilityServiceInfo = AccessibilityServiceInfo().apply {
                    flags = AccessibilityServiceInfo.DEFAULT or
                            AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                            AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
                    eventTypes = AccessibilityEvent.TYPES_ALL_MASK
                    feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
                },
            )
        }

        log(TAG) { "process(): Host options adjusted" }
        val ccTask = task as DebugTask
        val startTime = System.currentTimeMillis()

        updateProgressSecondary("Listening to events...")
        val eventJob = host.events
            .onEach {
                log(TAG, VERBOSE) { "Event: $it" }
                val crawled = host.waitForWindowRoot().crawl().toList()
                crawled.forEach { log(TAG, VERBOSE) { it.infoShort } }
                updateProgressSecondary("Event: ${it.event.eventType} (depth: ${crawled.last().level})")
            }
            .onEach {
//                host.waitForWindowRoot().crawl()
//                    .map { it.node }
//                    .filter { it.textContainsAny(listOf("Storage")) }
//                    .forEach { node ->
//                        fun AccessibilityNodeInfo.getPanePosition(
//                            margin: Int = 50
//                        ): String {
//                            val metrics = service.resources.displayMetrics
//                            val screenMidX = metrics.widthPixels / 2
//
//                            val nodeBounds = Rect()
//                            getBoundsInScreen(nodeBounds)
//
//                            return when {
//                                nodeBounds.right < screenMidX - margin -> "left"
//                                nodeBounds.left > screenMidX + margin -> "right"
//                                else -> "full"
//                            }
//                        }
//
//                        val paneInfo = node.getPanePosition()
//                        log(TAG) { "ACS-DEBUG: ${node.text} is $paneInfo" }
//                    }
            }
            .launchIn(moduleScope)

        eventJob.join()

        updateProgressSecondary("Finished!")
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = flags or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)

        log(TAG) { "Debugtask finished in ${System.currentTimeMillis() - startTime}ms" }
        return DebugTask.Result(ccTask)
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): AutomationModule.Factory
    }

    @AssistedFactory
    interface Factory : AutomationModule.Factory {
        override fun isResponsible(task: AutomationTask): Boolean = task is DebugTask

        override fun create(host: AutomationHost, moduleScope: CoroutineScope): DebugTaskModule
    }

    companion object {
        val TAG: String = logTag("Automation", "DebugModule")
    }
}