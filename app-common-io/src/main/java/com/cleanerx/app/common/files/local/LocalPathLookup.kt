package com.cleanerx.app.common.files.local

import android.os.Parcelable
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.FileType
import kotlinx.parcelize.Parcelize
import java.time.Instant

@Parcelize
data class LocalPathLookup(
    override val lookedUp: LocalPath,
    override val fileType: FileType,
    override val size: Long,
    override val modifiedAt: Instant,
    override val target: LocalPath?
) : APathLookup<LocalPath>, Parcelable