package com.cleanerx.app.common.ipc

import java.io.IOException

class UnwrappedIPCException(
    message: String
) : IOException(message)