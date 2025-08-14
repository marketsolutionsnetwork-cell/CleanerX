package com.cleanerx.app.stats.core

import androidx.annotation.DrawableRes
import com.cleanerx.app.R
import com.cleanerx.app.common.files.APath

interface AffectedPath {
    val reportId: ReportId
    val action: Action
    val path: APath

    enum class Action {
        DELETED,
        ;
    }
}

@get:DrawableRes val AffectedPath.Action.iconRes: Int
    get() = when (this) {
        AffectedPath.Action.DELETED -> R.drawable.ic_delete
    }