package com.cleanerx.app.common.root.service;

import com.cleanerx.app.common.files.local.ipc.FileOpsConnection;
import com.cleanerx.app.common.pkgs.pkgops.ipc.PkgOpsConnection;
import com.cleanerx.app.common.shell.ipc.ShellOpsConnection;

interface RootServiceConnection {
    String checkBase();

    FileOpsConnection getFileOps();

    PkgOpsConnection getPkgOps();

    ShellOpsConnection getShellOps();
}