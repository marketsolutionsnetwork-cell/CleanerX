package com.cleanerx.app.common.shell.ipc;

import com.cleanerx.app.common.shell.ipc.ShellOpsCmd;
import com.cleanerx.app.common.shell.ipc.ShellOpsResult;

interface ShellOpsConnection {

   ShellOpsResult execute(in ShellOpsCmd cmd);

}