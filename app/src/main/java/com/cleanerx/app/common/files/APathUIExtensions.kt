package com.cleanerx.app.common.files

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.cleanerx.app.R

@get:DrawableRes
val FileType.iconRes: Int
    get() = when (this) {
        FileType.DIRECTORY -> R.drawable.ic_folder
        FileType.SYMBOLIC_LINK -> R.drawable.ic_file_link
        FileType.FILE -> R.drawable.ic_file
        FileType.UNKNOWN -> R.drawable.file_question
    }

@get:StringRes
val FileType.labelRes: Int
    get() = when (this) {
        FileType.DIRECTORY -> com.cleanerx.app.common.R.string.file_type_directory
        FileType.SYMBOLIC_LINK -> com.cleanerx.app.common.R.string.file_type_symbolic_link
        FileType.FILE -> com.cleanerx.app.common.R.string.file_type_file
        FileType.UNKNOWN -> com.cleanerx.app.common.R.string.file_type_unknown
    }