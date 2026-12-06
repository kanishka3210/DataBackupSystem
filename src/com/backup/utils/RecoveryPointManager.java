
package com.backup.utils;

import com.backup.data.BackupData;
import com.backup.io.BackupManager;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class RecoveryPointManager {

    private static final String BACKUP_DIRECTORY = "backups";

    // Create a new recovery point
    public static String createRecoveryPoint(
            String description,
            Map<String, Object> data) throws IOException {

        System.out.println("\n=== CREATING RECOVERY POINT ===");

        String path = BackupManager.createVersionedBackup(
                description, data);

        System.out.println("Recovery point created: " + path);

        return path;
    }

    // Display all available recovery points
    public static void listRecoveryPoints() {

        System.out.println("\n=== AVAILABLE RECOVERY POINTS ===");

        BackupManager.listBackups();
    }

    // Restore a selected recovery point
    public static BackupData restoreRecoveryPoint(int version)
            throws IOException, ClassNotFoundException {

        System.out.println(
                "\n=== RESTORING RECOVERY POINT ===");

        return BackupManager.restoreVersion(version);
    }

    // Delete a selected recovery point
    public static void deleteRecoveryPoint(int version)
            throws IOException {

        if (version <= 0) {
            throw new IllegalArgumentException(
                    "Version must be greater than zero.");
        }

        File backupFile = new File(
                BACKUP_DIRECTORY
                        + "/backup_v" + version + ".dat");

        if (!backupFile.isFile()) {
            throw new IOException(
                    "Recovery point not found: " + version);
        }

        if (!backupFile.delete()) {
            throw new IOException(
                    "Unable to delete recovery point: " + version);
        }

        System.out.println(
                "Recovery point " + version
                        + " deleted successfully.");
    }
}
