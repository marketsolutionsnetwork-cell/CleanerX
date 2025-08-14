package com.cleanerx.app.exclusion.ui.editor.pkg

import android.os.Parcelable
import com.cleanerx.app.common.pkgs.Pkg
import kotlinx.parcelize.Parcelize

@Parcelize
data class PkgExclusionEditorOptions(
    val targetPkgId: Pkg.Id,
) : Parcelable