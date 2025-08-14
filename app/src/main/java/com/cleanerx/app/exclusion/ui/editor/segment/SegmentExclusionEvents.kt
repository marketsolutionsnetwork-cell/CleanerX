package com.cleanerx.app.exclusion.ui.editor.segment

import com.cleanerx.app.exclusion.core.types.SegmentExclusion

sealed class SegmentExclusionEvents {
    data class RemoveConfirmation(val exclusion: SegmentExclusion) : SegmentExclusionEvents()
    data class UnsavedChangesConfirmation(val exclusion: SegmentExclusion) : SegmentExclusionEvents()
}
