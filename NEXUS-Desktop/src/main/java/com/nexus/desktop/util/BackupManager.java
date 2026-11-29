package com.nexus.desktop.util;

import com.nexus.desktop.model.BackupSnapshot;

import java.io.File;
import java.io.IOException;

public class BackupManager {

    public static File createSnapshot(BackupSnapshot snapshot, String destinationDir) throws IOException {
        File dir = new File(destinationDir != null ? destinationDir : "backups");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String fileName = "nexus_snapshot_" + System.currentTimeMillis() + ".nexus";
        File targetFile = new File(dir, fileName);
        BinaryBackup.createBackup(snapshot, targetFile);
        return targetFile;
    }

    public static BackupSnapshot loadSnapshot(File file) throws IOException, ClassNotFoundException {
        BackupSnapshot snapshot = BinaryBackup.readBackup(file);
        if (!BinaryBackup.validateBackup(snapshot)) {
            throw new IOException("Snapshot integrity verification failed. Checksum mismatch or corrupted binary payload.");
        }
        return snapshot;
    }
}
