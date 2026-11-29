package com.nexus.desktop.util;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileExportUtil {
    private static final DateTimeFormatter FILE_TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static File getDefaultExportFile(String prefix, String extension) {
        String ts = LocalDateTime.now().format(FILE_TS_FORMAT);
        File exportDir = new File("exports");
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }
        return new File(exportDir, prefix + "_" + ts + "." + extension);
    }

    public static File getDefaultBackupFile(String prefix) {
        String ts = LocalDateTime.now().format(FILE_TS_FORMAT);
        File backupDir = new File("backups");
        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }
        return new File(backupDir, prefix + "_" + ts + ".nexus");
    }
}
