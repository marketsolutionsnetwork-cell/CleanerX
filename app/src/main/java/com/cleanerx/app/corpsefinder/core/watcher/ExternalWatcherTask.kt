package com.cleanerx.app.corpsefinder.core.watcher

import android.os.Parcelable
import com.cleanerx.app.common.pkgs.Pkg
import kotlinx.parcelize.Parcelize

sealed interface ExternalWatcherTask : Parcelable {
    @Parcelize
    data class Delete(
        val target: Pkg.Id
    ) : ExternalWatcherTask
}