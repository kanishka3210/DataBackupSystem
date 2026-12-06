
package com.backup.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class BackupMaintenanceUtils {

    private static final String CONFIG_DIRECTORY = "config";
    private static final String CONFIG_FILE =
            "config/backup.properties";

    // Save backup configuration
    public static void saveConfiguration(
            String backupDirectory,
            int retentionDays,
            boolean compressionEnabled) throws IOException {

        if (backupDirectory == null
                || backupDirectory.trim().isEmpty()
                || retentionDays <= 0) {
            throw new IllegalArgumentException(
                    "Invalid backup configuration.");
        }

        Files.createDirectories(Path.of(CONFIG_DIRECTORY));

        Properties properties = new Properties();

        properties.setProperty(
                "backup.directory", backupDirectory);

        properties.setProperty(
                "backup.retention.days",
                String.valueOf(retentionDays));

        properties.setProperty(
                "backup.compression.enabled",
                String.valueOf(compressionEnabled));

        try (FileOutputStream output =
                     new FileOutputStream(CONFIG_FILE)) {

            properties.store(
                    output, "Data Backup System Configuration");
        }

        System.out.println("Configuration saved successfully!");
    }

    // Load backup configuration
    public static Properties loadConfiguration()
            throws IOException {

        Properties properties = new Properties();

        File file = new File(CONFIG_FILE);

        if (!file.isFile()) {
            throw new IOException(
                    "Configuration file not found: " + CONFIG_FILE);
        }

        try (FileInputStream input =
                     new FileInputStream(file)) {

            properties.load(input);
        }

        return properties;
    }

    // Delete old versioned backups from a specified directory
    public static int cleanupOldBackups(
            String directoryPath, int keepDays)
            throws IOException {

        if (directoryPath == null
                || directoryPath.trim().isEmpty()
                || keepDays <= 0) {
            throw new IllegalArgumentException(
                    "Invalid directory or retention period.");
        }

        File directory = new File(directoryPath);

        if (!directory.isDirectory()) {
            throw new IOException(
                    "Backup directory does not exist.");
        }

        File[] files = directory.listFiles((dir, name) ->
                name.matches("backup_v\\d+\\.dat"));

        if (files == null) {
            throw new IOException(
                    "Unable to read backup directory.");
        }

        long cutoffTime = System.currentTimeMillis()
                - (keepDays * 24L * 60 * 60 * 1000);

        int deletedCount = 0;

        for (File file : files) {

            if (file.lastModified() < cutoffTime) {

                if (file.delete()) {
                    System.out.println(
                            "Deleted old backup: "
                                    + file.getName());

                    deletedCount++;
                } else {
                    System.out.println(
                            "Could not delete: "
                                    + file.getName());
                }
            }
        }

        System.out.println(
                "Cleanup completed. Files deleted: "
                        + deletedCount);

        return deletedCount;
    }
}
