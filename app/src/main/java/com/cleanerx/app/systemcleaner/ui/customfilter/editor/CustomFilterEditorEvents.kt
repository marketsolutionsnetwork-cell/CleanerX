package com.cleanerx.app.systemcleaner.ui.customfilter.editor

import com.cleanerx.app.systemcleaner.core.filter.custom.CustomFilterConfig

sealed class CustomFilterEditorEvents {
    data class RemoveConfirmation(val config: CustomFilterConfig) : CustomFilterEditorEvents()
    data class UnsavedChangesConfirmation(val config: CustomFilterConfig) : CustomFilterEditorEvents()
}
