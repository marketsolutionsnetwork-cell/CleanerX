package com.cleanerx.app.analyzer.ui.storage.content

import android.content.Intent
import com.cleanerx.app.analyzer.core.content.ContentItem

sealed class ContentItemEvents {
    data class ShowNoAccessHint(val item: ContentItem) : ContentItemEvents()
    data class ExclusionsCreated(val items: List<ContentItem>) : ContentItemEvents()
    data class ContentDeleted(val count: Int, val freedSpace: Long) : ContentItemEvents()
    data class OpenContent(val intent: Intent) : ContentItemEvents()
}
