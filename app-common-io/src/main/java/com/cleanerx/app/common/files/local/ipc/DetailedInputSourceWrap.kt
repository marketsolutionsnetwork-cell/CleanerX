package com.cleanerx.app.common.files.local.ipc

import com.cleanerx.app.common.files.local.LocalPath
import com.cleanerx.app.common.files.remoteInputStream
import com.cleanerx.app.common.ipc.RemoteInputStream
import okio.Source

data class DetailedInputSourceWrap(
    val path: LocalPath,
    val input: Source,
    val length: Long = -1
) : DetailedInputSource.Stub() {

    override fun path(): LocalPath = path

    override fun input(): RemoteInputStream = input.remoteInputStream()

    override fun length(): Long = length

}