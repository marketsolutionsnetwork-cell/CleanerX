package com.cleanerx.app.systemcleaner.core.filter.custom

import android.content.Context
import dagger.Reusable
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.FileType
import com.cleanerx.app.common.files.segs
import com.cleanerx.app.common.forensics.FileForensics
import com.cleanerx.app.common.forensics.identifyArea
import com.cleanerx.app.common.getQuantityString2
import com.cleanerx.app.common.sieve.SegmentCriterium
import com.cleanerx.app.systemcleaner.ui.customfilter.editor.CustomFilterEditorOptions
import javax.inject.Inject

@Reusable
class EditorOptionsCreator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fileForensics: FileForensics,
) {

    suspend fun createOptions(targets: Set<APathLookup<*>>): CustomFilterEditorOptions {
        log(TAG, VERBOSE) { "Determining options for ${targets.size} targets:\n${targets.joinToString("\n")}" }

        val areaInfos = targets.mapNotNull { target ->
            fileForensics.identifyArea(target).also {
                if (it == null) log(TAG, WARN) { "Failed to determine AreaInfo for $target" }
            }
        }

        val label = areaInfos
            .map { it.prefix }
            .toSet().singleOrNull()
            ?.let {
                val pathPrefix = it.userReadablePath.get(context)
                val itemCount = context.getQuantityString2(
                    com.cleanerx.app.common.R.plurals.result_x_items,
                    targets.size
                )
                "$pathPrefix - $itemCount"
            }

        val targetAreas = areaInfos.map { it.dataArea.type }.toSet()

        val pathCriteria = targets.map {
            when (it.fileType) {
                FileType.DIRECTORY -> SegmentCriterium(
                    it.segments + segs(""),
                    mode = SegmentCriterium.Mode.Start(allowPartial = true),
                )

                FileType.SYMBOLIC_LINK,
                FileType.FILE,
                FileType.UNKNOWN -> SegmentCriterium(
                    it.segments,
                    mode = SegmentCriterium.Mode.Equal(),
                )
            }
        }.toSet()

        return CustomFilterEditorOptions(
            label = label,
            areas = targetAreas,
            pathCriteria = pathCriteria,
            saveAsEnabled = true,
        ).also { log(TAG, INFO) { "Editor options are : $it" } }
    }

    companion object {
        private val TAG = logTag("SystemCleaner", "CustomFilter", "EditorOptions", "Creator")
    }
}