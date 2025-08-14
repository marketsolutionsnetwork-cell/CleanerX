package com.cleanerx.app.exclusion.ui.editor.path

import com.cleanerx.app.exclusion.core.types.Exclusion

sealed class PathEditorEvents {
    data class RemoveConfirmation(val exclusion: Exclusion.Path) : PathEditorEvents()
    data class UnsavedChangesConfirmation(val exclusion: Exclusion.Path) : PathEditorEvents()
}
