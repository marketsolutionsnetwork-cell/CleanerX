package com.cleanerx.app.stats.core

import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.pkgs.Pkg

val ReportDetails.affectedCount: Int?
    get() = (this as? ReportDetails.AffectedCount)?.affectedCount

val ReportDetails.affectedSpace: Long?
    get() = (this as? ReportDetails.AffectedSpace)?.affectedSpace

val ReportDetails.affectedPaths: Collection<APath>?
    get() = (this as? ReportDetails.AffectedPaths)?.affectedPaths

val ReportDetails.affectedPkgs: Map<Pkg.Id, AffectedPkg.Action>?
    get() = (this as? ReportDetails.AffectedPkgs)?.affectedPkgs