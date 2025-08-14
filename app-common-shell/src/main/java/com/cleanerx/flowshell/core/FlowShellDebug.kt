package eu.darken.flowshell.core

import com.cleanerx.app.common.debug.Bugs

object FlowShellDebug {
    var isDebug: Boolean = Bugs.isTrace
    internal var tag = "SDMSE:FS"
}