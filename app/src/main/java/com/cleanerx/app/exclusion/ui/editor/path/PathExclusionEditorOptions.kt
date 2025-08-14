package com.cleanerx.app.exclusion.ui.editor.path

import android.os.Parcelable
import com.cleanerx.app.common.files.APath
import kotlinx.parcelize.Parcelize

@Parcelize
data class PathExclusionEditorOptions(
    val targetPath: APath
) : Parcelable