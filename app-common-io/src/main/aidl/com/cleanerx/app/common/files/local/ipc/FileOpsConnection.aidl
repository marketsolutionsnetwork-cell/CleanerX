package com.cleanerx.app.common.files.local.ipc;

import com.cleanerx.app.common.ipc.RemoteFileHandle;
import com.cleanerx.app.common.ipc.RemoteInputStream;
import com.cleanerx.app.common.ipc.RemoteOutputStream;
import com.cleanerx.app.common.files.local.LocalPath;
import com.cleanerx.app.common.files.local.LocalPathLookup;
import com.cleanerx.app.common.files.local.LocalPathLookupExtended;
import com.cleanerx.app.common.files.Ownership;
import com.cleanerx.app.common.files.Permissions;

interface FileOpsConnection {

    RemoteFileHandle file(in LocalPath path, boolean readWrite);

    boolean mkdirs(in LocalPath path);
    boolean createNewFile(in LocalPath path);

    boolean canRead(in LocalPath path);
    boolean canWrite(in LocalPath path);

    boolean exists(in LocalPath path);

    boolean delete(in LocalPath path, boolean recursive, boolean dryRun);

    RemoteInputStream listFilesStream(in LocalPath path);

    LocalPathLookup lookUp(in LocalPath path);
    RemoteInputStream lookupFilesStream(in LocalPath path);

    LocalPathLookupExtended lookUpExtended(in LocalPath path);
    List<LocalPathLookupExtended> lookupFilesExtended(in LocalPath path);
    RemoteInputStream lookupFilesExtendedStream(in LocalPath path);

    RemoteInputStream walkStream(in LocalPath path, in List<String> pathDoesNotContain);

    long du(in LocalPath path);

    boolean createSymlink(in LocalPath linkPath, in LocalPath targetPath);

    boolean setModifiedAt(in LocalPath path, in long modifiedAt);

    boolean setPermissions(in LocalPath path, in Permissions permissions);

    boolean setOwnership(in LocalPath path, in Ownership ownership);
}