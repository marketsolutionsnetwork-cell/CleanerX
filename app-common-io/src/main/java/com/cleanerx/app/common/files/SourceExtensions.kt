package com.cleanerx.app.common.files

import com.cleanerx.app.common.ipc.RemoteInputStream
import com.cleanerx.app.common.ipc.remoteInputStream
import okio.Source
import okio.buffer
import java.io.InputStream

fun Source.inputStream(): InputStream {
    return buffer().inputStream()
}

fun Source.remoteInputStream(): RemoteInputStream {
    return inputStream().remoteInputStream()
}