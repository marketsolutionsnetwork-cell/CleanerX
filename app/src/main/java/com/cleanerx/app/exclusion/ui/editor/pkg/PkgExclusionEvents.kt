package com.cleanerx.app.exclusion.ui.editor.pkg

import com.cleanerx.app.exclusion.core.types.Exclusion

sealed class PkgExclusionEvents {
    data class RemoveConfirmation(val exclusion: Exclusion.Pkg) : PkgExclusionEvents()
    data class UnsavedChangesConfirmation(val exclusion: Exclusion.Pkg) : PkgExclusionEvents()
}
