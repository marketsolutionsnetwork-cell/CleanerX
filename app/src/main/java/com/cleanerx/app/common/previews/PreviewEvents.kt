package com.cleanerx.app.common.previews

import com.cleanerx.app.common.files.APathLookup

sealed class PreviewEvents {
    data class ConfirmDeletion(val items: Collection<APathLookup<*>>) : PreviewEvents()
}
