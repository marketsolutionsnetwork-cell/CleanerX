package com.cleanerx.app.common.adb;

import com.cleanerx.app.common.files.local.ipc.FileOpsConnection;
import com.cleanerx.app.common.pkgs.pkgops.ipc.PkgOpsConnection;
import com.cleanerx.app.common.shell.ipc.ShellOpsConnection;

interface AdbServiceConnection {
    String checkBase();

    FileOpsConnection getFileOps();

    PkgOpsConnection getPkgOps();

    ShellOpsConnection getShellOps();
}