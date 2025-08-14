package com.cleanerx.app.systemcleaner.ui.customfilter.editor

import android.os.Parcelable
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.sieve.NameCriterium
import com.cleanerx.app.common.sieve.SegmentCriterium
import kotlinx.parcelize.Parcelize

@Parcelize
data class CustomFilterEditorOptions(
    val areas: Set<DataArea.Type>? = null,
    val label: String? = null,
    val pathCriteria: Set<SegmentCriterium>? = null,
    val nameCriteria: Set<NameCriterium>? = null,
    val saveAsEnabled: Boolean = false,
) : Parcelable