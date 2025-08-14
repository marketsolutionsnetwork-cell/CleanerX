package com.cleanerx.app.common.forensics.csi.source.tools

import dagger.Reusable
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.startsWith
import com.cleanerx.app.common.forensics.AreaInfo
import com.cleanerx.app.common.forensics.Owner
import com.cleanerx.app.common.pkgs.PkgRepo
import com.cleanerx.app.common.pkgs.features.SourceAvailable
import com.cleanerx.app.common.pkgs.get
import javax.inject.Inject


@Reusable
class SimilarityFilter @Inject constructor(
    private val pkgRepo: PkgRepo,
) {

    suspend fun filterFalsePositives(areaInfo: AreaInfo, toCheck: Collection<Owner>): Collection<Owner> {
        // com.mxtech.ffmpeg.x86-3 || com.mxtech.ffmpeg.x86-tmEGrx2zM5CeRFI72KWLSA==
        val firstDirName = areaInfo.prefixFreeSegments.first()
        val firstDirPath = areaInfo.prefix.child(firstDirName)

        val firstDirHyphenPath = run {
            val hyphenPos = firstDirName.indexOf('-')
            var firstDirNameHyphen = firstDirName
            if (hyphenPos != -1 && hyphenPos + 1 <= firstDirName.length) {
                // com.mxtech.ffmpeg.x86-
                firstDirNameHyphen = firstDirName.substring(0, hyphenPos + 1)
            }
            areaInfo.prefix.child(firstDirNameHyphen)
        }

        // https://github.com/d4rken/sdmaid-public/issues/996
        // Do we have an owner that could falsely match this, despite not using it?
        return toCheck.filter { candidate ->

            val userHandle = areaInfo.userHandle
            val sourceDir = pkgRepo.get(candidate.pkgId, userHandle)
                ?.let { it as? SourceAvailable }
                ?.sourceDir ?: return@filter true

            if (sourceDir.startsWith(firstDirHyphenPath) && !sourceDir.startsWith(firstDirPath)) {
                // /data/app/some.pkg-3 starts with /data/app/some.pkg- but not with /data/app/some.pkg-2
                log(TAG) { "False positive. Removing $candidate, it's the owner of $sourceDir, not $areaInfo" }
                false
            } else {
                true
            }
        }
    }

    companion object {
        val TAG: String = logTag("CSI", "App", "Tools", "SimilarityCheck")
    }
}