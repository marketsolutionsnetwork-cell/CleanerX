package com.cleanerx.app.common.previews.item

import android.os.Parcelable
import com.cleanerx.app.common.files.APath
import kotlinx.parcelize.Parcelize

@Parcelize
data class PreviewItem(
    val path: APath,
) : Parcelable
