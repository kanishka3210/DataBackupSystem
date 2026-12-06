
package com.backup.io;

import com.backup.data.BackupData;
import com.backup.utils.VersionManager;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class BackupManager {

    private static final String BACKUP_DIRECTORY = "backups";

    // Create a new versioned backup
    public static String createVersionedBackup(
            String description, Map<String, Object> data)
            throws IOException {

        File directory = new File(BACKUP_DIRECTORY);

        if (!directory.exists()) {
            directory.mkdirs();
        }

        int version = VersionManager.getNextVersion();

        String filePath = BACKUP_DIRECTORY
                + "/backup_v" + version + ".dat";

        BackupData backup = new BackupData(description, data);

        backup.saveToBinaryFile(filePath);

        System.out.println(
                "Versioned backup created successfully!");

        System.out.println("Backup Version: " + version);
        System.out.println("Backup File: " + filePath);

        return filePath;
    }

    // Restore a selected backup version
    public static BackupData restoreVersion(int version)
            throws IOException, ClassNotFoundException {

        String filePath = BACKUP_DIRECTORY
                + "/backup_v" + version + ".dat";

        File file = new File(filePath);

        if (!file.exists()) {
            throw new IOException(
                    "Backup version " + version + " not found!");
        }

        BackupData backup =
                BackupData.restoreFromBinaryFile(filePath);

        System.out.println(
                "Backup version " + version
                        + " restored successfully!");

        return backup;
    }

    // List available backup versions
    public static void listBackups() {
        VersionManager.listVersions();
    }
}

