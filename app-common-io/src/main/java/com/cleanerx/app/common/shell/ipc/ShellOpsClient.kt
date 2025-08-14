package com.cleanerx.app.common.shell.ipc

import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.ipc.IpcClientModule
import kotlinx.coroutines.withContext

class ShellOpsClient @AssistedInject constructor(
    @Assisted private val connection: ShellOpsConnection,
    private val dispatcherProvider: DispatcherProvider,
) : IpcClientModule {

    suspend fun execute(cmd: ShellOpsCmd): ShellOpsResult = try {
        withContext(dispatcherProvider.IO) {
            connection.execute(cmd)
        }
    } catch (e: Exception) {
        throw e.refineException().also {
            log(TAG, ERROR) { "execute($cmd) failed: ${it.asLog()}" }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(connection: ShellOpsConnection): ShellOpsClient
    }

    companion object {
        val TAG = logTag("ShellOps", "Service", "Client")
    }
}