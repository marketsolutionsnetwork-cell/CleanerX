package com.cleanerx.app.automation.core.specs

import android.view.WindowManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import com.cleanerx.app.automation.core.AutomationHost
import com.cleanerx.app.automation.core.errors.AutomationOverlayException
import com.cleanerx.app.automation.core.errors.AutomationTimeoutException
import com.cleanerx.app.automation.core.errors.PlanAbortException
import com.cleanerx.app.common.R
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.flow.throttleLatest
import com.cleanerx.app.common.progress.Progress
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withTimeout


class AutomationExplorer @AssistedInject constructor(
    @Assisted private val host: AutomationHost,
) : Progress.Host, Progress.Client {

    private val progressPub = MutableStateFlow<Progress.Data?>(
        Progress.Data(primary = R.string.general_progress_preparing.toCaString())
    )

    override val progress: Flow<Progress.Data?> = progressPub.throttleLatest(50)

    override fun updateProgress(update: (Progress.Data?) -> Progress.Data?) {
        progressPub.value = update(progressPub.value)
    }

    suspend fun process(spec: AutomationSpec.Explorer) {
        log(TAG) { "process(): ${spec.tag}" }
        val context = object : Context {

            override val progress: Flow<Progress.Data?> = this@AutomationExplorer.progress

            override fun updateProgress(update: (Progress.Data?) -> Progress.Data?) {
                this@AutomationExplorer.updateProgress(update)
            }

            override val host: AutomationHost = this@AutomationExplorer.host

            override fun toString(): String = "AutomationContext(host=$host)"
        }

        log(TAG, VERBOSE) { "Creating plan..." }
        val plan = spec.createPlan()
        log(TAG) { "Plan created: $plan" }

        try {
            withTimeout(spec.executionTimeout.toMillis()) {
                while (currentCoroutineContext().isActive) {
                    try {
                        plan(context)
                        // Success :)
                        return@withTimeout
                    } catch (e: PlanAbortException) {
                        log(TAG, WARN) { "ABORT Plan due to ${e.asLog()}" }
                        throw e
                    } catch (e: Exception) {
                        log(TAG, WARN) { "Plan failed, retrying:\n${e.asLog()}" }
                        delay(300)
                    }
                }
            }
        } catch (e: Exception) {
            when (e) {
                is TimeoutCancellationException -> {
                    log(TAG, WARN) { "Automation timed out: $e" }
                    throw AutomationTimeoutException(e)
                }

                is WindowManager.BadTokenException -> {
                    log(TAG, ERROR) { "Couldn't add overlay: $e" }
                    throw AutomationOverlayException(e)
                }

                else -> throw e
            }
        }
    }

    interface Context : Progress.Host, Progress.Client {

        val host: AutomationHost

        val androidContext: android.content.Context
            get() = host.service
    }

    companion object {
        internal val TAG: String = logTag("Automation", "Explorer")
    }

    @AssistedFactory
    interface Factory {
        fun create(host: AutomationHost): AutomationExplorer
    }
}