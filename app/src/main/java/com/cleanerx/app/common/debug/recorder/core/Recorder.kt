package com.cleanerx.app.common.debug.recorder.core

import com.cleanerx.app.common.debug.logging.FileLogger
import com.cleanerx.app.common.debug.logging.Logging
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import javax.inject.Inject

class Recorder @Inject constructor() {
    private val mutex = Mutex()
    private var fileLogger: FileLogger? = null

    private var path: File? = null

    suspend fun start(baseDir: File) = mutex.withLock {
        if (fileLogger != null) return@withLock
        path = File(baseDir, "core.log")
        fileLogger = FileLogger(path!!)
        fileLogger?.let {
            it.start()
            Logging.install(it)
            log(TAG, INFO) { "Now logging to file!" }
        }
    }

    suspend fun stop() = mutex.withLock {
        fileLogger?.let {
            log(TAG, INFO) { "Stopping file-logger-tree: $it" }
            Logging.remove(it)
            it.stop()
            fileLogger = null
            this.path = null
        }
    }

    companion object {
        internal val TAG = logTag("Debug", "Log", "com.cleanerx.app.common.debug.recording.core.Recorder")
    }

}