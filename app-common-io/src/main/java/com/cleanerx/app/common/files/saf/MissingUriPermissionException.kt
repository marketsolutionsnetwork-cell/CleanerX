package com.cleanerx.app.common.files.saf

import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.ReadException

class MissingUriPermissionException(
    message: String? = "No matching UriPermission",
    path: APath? = null,
    cause: Throwable? = null,
) : ReadException(message = message, cause = cause, path = path)