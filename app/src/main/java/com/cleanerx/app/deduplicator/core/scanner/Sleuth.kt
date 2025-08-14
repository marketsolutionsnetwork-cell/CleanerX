package com.cleanerx.app.deduplicator.core.scanner

import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.deduplicator.core.Duplicate
import kotlinx.coroutines.flow.Flow

interface Sleuth : Progress.Host, Progress.Client {

    suspend fun investigate(searchFlow: Flow<APathLookup<*>>): Set<Duplicate.Group>

    interface Factory {
        suspend fun create(): Sleuth
    }
}