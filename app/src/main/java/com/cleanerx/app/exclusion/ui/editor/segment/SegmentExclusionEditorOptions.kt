package com.cleanerx.app.exclusion.ui.editor.segment

import android.os.Parcelable
import com.cleanerx.app.common.files.Segments
import kotlinx.parcelize.Parcelize

@Parcelize
data class SegmentExclusionEditorOptions(
    val targetSegments: Segments? = null,
) : Parcelable