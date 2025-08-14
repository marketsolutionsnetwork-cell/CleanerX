package com.cleanerx.app.common.previews

import android.os.Parcelable
import com.cleanerx.app.common.files.APath
import kotlinx.parcelize.Parcelize

@Parcelize
data class PreviewOptions(
    val paths: List<APath>,
    val position: Int = 0,
) : Parcelable {

    constructor(path: APath) : this(paths = listOf(path))

}
