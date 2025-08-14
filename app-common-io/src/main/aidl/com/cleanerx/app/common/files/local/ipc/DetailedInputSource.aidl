package com.cleanerx.app.common.files.local.ipc;

import com.cleanerx.app.common.ipc.RemoteInputStream;
import com.cleanerx.app.common.files.local.LocalPath;

interface DetailedInputSource {
    LocalPath path();
    long length();
    RemoteInputStream input();
}