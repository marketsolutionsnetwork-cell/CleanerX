package com.cleanerx.app.systemcleaner.core.filter

import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.ca.CaDrawable
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.progress.Progress
import kotlin.reflect.KClass

interface SystemCleanerFilter : Progress.Host, Progress.Client {

    val identifier: FilterIdentifier
        get() = this::class.qualifiedName!!

    suspend fun getIcon(): CaDrawable

    suspend fun getLabel(): CaString

    suspend fun getDescription(): CaString

    suspend fun targetAreas(): Set<DataArea.Type>

    suspend fun initialize()

    suspend fun match(item: APathLookup<*>): Match?

    suspend fun process(matches: Collection<Match>)

    interface Match {
        val expectedGain: Long
        val lookup: APathLookup<*>

        val path: APath
            get() = lookup.lookedUp

        data class Deletion(
            override val lookup: APathLookup<*>,
        ) : Match {
            override val expectedGain: Long
                get() = lookup.size
        }
    }

    interface Factory {
        suspend fun isEnabled(): Boolean
        suspend fun create(): SystemCleanerFilter
    }
}

val <T : SystemCleanerFilter> KClass<T>.filterIdentifier: FilterIdentifier
    get() = this.qualifiedName!!
