package com.cleanerx.app.appcontrol.core.uninstall

import com.cleanerx.app.common.pkgs.features.InstallId
import okio.IOException

open class UninstallException @JvmOverloads constructor(
    message: String? = null,
    installId: InstallId? = null,
    cause: Throwable? = null,
) : IOException(message ?: "Failed to uninstall $installId", cause)