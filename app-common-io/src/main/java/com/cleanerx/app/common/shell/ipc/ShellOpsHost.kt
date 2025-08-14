package com.cleanerx.app.common.shell.ipc

import eu.darken.flowshell.core.cmd.FlowCmd
import eu.darken.flowshell.core.cmd.execute
import com.cleanerx.app.common.coroutine.AppScope
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.ipc.IpcHostModule
import com.cleanerx.app.common.shell.SharedShell
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.plus
import kotlinx.coroutines.runBlocking
import javax.inject.Inject


class ShellOpsHost @Inject constructor(
    @AppScope scope: CoroutineScope,
    dispatcherProvider: DispatcherProvider,
) : ShellOpsConnection.Stub(), IpcHostModule {

    private val sharedShell = SharedShell(TAG, scope + dispatcherProvider.Default)

    override fun execute(cmd: ShellOpsCmd): ShellOpsResult = try {
        runBlocking {
            val result = sharedShell.useRes {
                FlowCmd(cmd.cmds).execute(it)
            }
            ShellOpsResult(
                exitCode = result.exitCode.value,
                output = result.output,
                errors = result.errors
            )
        }
    } catch (e: Exception) {
        log(TAG, ERROR) { "execute(cmd=$cmd) failed." }
        throw e.wrapToPropagate()
    }

    companion object {
        val TAG = logTag("ShellOps", "Service", "Host", Bugs.processTag)
    }

}