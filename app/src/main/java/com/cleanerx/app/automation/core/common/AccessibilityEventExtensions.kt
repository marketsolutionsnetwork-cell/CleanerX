package com.cleanerx.app.automation.core.common

import android.view.accessibility.AccessibilityNodeInfo
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.toPkgId

val AccessibilityNodeInfo.pkgId: Pkg.Id get() = packageName.toString().toPkgId()