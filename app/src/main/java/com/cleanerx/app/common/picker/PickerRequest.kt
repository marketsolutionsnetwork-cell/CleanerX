package com.cleanerx.app.common.picker

import android.os.Parcelable
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.files.APath
import kotlinx.parcelize.Parcelize

@Parcelize
data class PickerRequest(
    val requestKey: String,
    val mode: PickMode,
    val allowedAreas: Set<DataArea.Type> = emptySet(),
    val selectedPaths: List<APath> = emptyList(),
) : Parcelable {
    enum class PickMode {
        DIR, DIRS
    }
}
