package com.nexus.desktop.util;

import com.nexus.desktop.model.BackupSnapshot;

import java.io.*;

/**
 * Handles creation, validation, and reading of binary serialized application snapshots
 * using Java Object Streams (ObjectOutputStream & ObjectInputStream).
 */
public class BinaryBackup {

    public static void createBackup(BackupSnapshot snapshot, File targetFile) throws IOException {
        if (targetFile.getParentFile() != null && !targetFile.getParentFile().exists()) {
            targetFile.getParentFile().mkdirs();
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(targetFile)))) {
            oos.writeObject(snapshot);
            oos.flush();
        }
    }

    public static BackupSnapshot readBackup(File sourceFile) throws IOException, ClassNotFoundException {
        if (!sourceFile.exists()) {
            throw new FileNotFoundException("Backup file does not exist: " + sourceFile.getAbsolutePath());
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(sourceFile)))) {
            Object obj = ois.readObject();
            if (obj instanceof BackupSnapshot) {
                return (BackupSnapshot) obj;
            } else {
                throw new IOException("The selected file is not a valid NEXUS BackupSnapshot object.");
            }
        }
    }

    public static boolean validateBackup(BackupSnapshot snapshot) {
        if (snapshot == null) return false;
        if (snapshot.getJobs() == null || snapshot.getApplications() == null ||
                snapshot.getStudents() == null || snapshot.getCompanies() == null) {
            return false;
        }
        return snapshot.verifyIntegrity();
    }
}
