package com.cleanerx.app.automation.core

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.view.accessibility.AccessibilityNodeInfo
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.device.DeviceDetective
import com.cleanerx.app.common.device.RomType
import com.cleanerx.app.main.ui.MainActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.resume

suspend fun AutomationManager.canUseAcsNow(): Boolean = useAcs.first()

suspend fun AutomationHost.waitForWindowRoot(delayMs: Long = 250): AccessibilityNodeInfo {
    var root: AccessibilityNodeInfo? = null

    while (currentCoroutineContext().isActive) {
        root = windowRoot()
        if (root != null) break

        if (Bugs.isDebug) log(VERBOSE) { "Waiting for windowRoot..." }
        delay(delayMs)
    }

    return root ?: throw CancellationException("Cancelled while waiting for windowRoot")
}

suspend fun AutomationHost.dispatchGesture(gesture: GestureDescription): Boolean =
    suspendCancellableCoroutine { cont ->
        service.dispatchGesture(gesture, object : AccessibilityService.GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                cont.resume(true)
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                cont.resume(false)
            }
        }, null)
    }

suspend fun AutomationModule.finishAutomation(
    // If we aborted due to an exception and the reason is "User has cancelled", then still clean up
    userCancelled: Boolean,
    returnToApp: Boolean,
    deviceDetective: DeviceDetective,
) = withContext(if (userCancelled) NonCancellable else EmptyCoroutineContext) {
    if (returnToApp) {
        log(INFO) { "finishAutomation(...): Returning to Cleanerx" }
        val returnIntern = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION
        }
        context.startActivity(returnIntern)
    } else {
        when (deviceDetective.getROMType()) {
            RomType.ANDROID_TV -> {
                log(INFO) { "finishAutomation(...): Going back via back button" }
                val backAction = host.service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
                log(VERBOSE) { "finishAutomation(...): Back button successful=$backAction" }
            }

            else -> {
                log(INFO) { "finishAutomation(...): Going to home screen" }
                host.service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
            }
        }
    }
}