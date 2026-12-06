package com.backup;

import com.backup.compression.CompressionUtils;
import com.backup.data.BackupData;
import com.backup.io.BackupManager;
import com.backup.io.CSVHandler;
import com.backup.io.JSONHandler;
import com.backup.utils.BackupMaintenanceUtils;
import com.backup.utils.BackupStatistics;
import com.backup.utils.FileUtils;
import com.backup.utils.RecoveryPointManager;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class Main {
    public static void main(String[] args) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("users_count", 1500);
            data.put("database_size", 2450.75);
            data.put("status", true);
            data.put("database_name", "StudentDB");

            BackupData backup = new BackupData("First Database Backup", data);
            backup.saveToBinaryFile("backups/demo_test_backup.dat");
            BackupData restored = BackupData.restoreFromBinaryFile("backups/demo_test_backup.dat");
            System.out.println("\n=== BINARY RESTORATION ===\n" + restored);

            CSVHandler.exportToCSV(backup.getData(), "backups/demo_test_backup.csv");
            Map<String, Object> importedData = CSVHandler.importFromCSV("backups/demo_test_backup.csv");
            System.out.println("\n=== CSV IMPORTED DATA ===");
            importedData.forEach((key, value) -> System.out.println(key + " = " + value + " (" + value.getClass().getSimpleName() + ")"));

            JSONHandler.exportToJSON(data, "backups/demo_test_backup.json");
            Map<String, Object> jsonImportedData = JSONHandler.importFromJSON("backups/demo_test_backup.json");
            System.out.println("\n=== JSON IMPORTED DATA ===");
            jsonImportedData.forEach((key, value) -> System.out.println(key + " = " + value + " (" + (value == null ? "null" : value.getClass().getSimpleName()) + ")"));

            CompressionUtils.compressFile("backups/demo_test_backup.dat", "backups/demo_test_backup.dat.gz");
            CompressionUtils.decompressFile("backups/demo_test_backup.dat.gz", "backups/demo_test_backup_restored.dat");
            BackupData decompressedBackup = BackupData.restoreFromBinaryFile("backups/demo_test_backup_restored.dat");
            System.out.println("\n=== GZIP RESTORATION ===\n" + decompressedBackup);

            System.out.println("\n=== VERSION MANAGEMENT ===");
            BackupManager.createVersionedBackup("Version 1 Backup", data);
            data.put("users_count", 2000);
            data.put("database_name", "UpdatedStudentDB");
            BackupManager.createVersionedBackup("Version 2 Backup", data);
            RecoveryPointManager.listRecoveryPoints();
            System.out.println("\n=== RESTORED RECOVERY POINT 1 ===\n" + RecoveryPointManager.restoreRecoveryPoint(1));

            System.out.println("\n=== FILE MANAGEMENT ===");
            String backupPath = "backups/demo_test_backup.dat";
            System.out.println("Backup exists: " + FileUtils.fileExists(backupPath));
            System.out.println("Backup size: " + FileUtils.getFileSize(backupPath) + " bytes");
            FileUtils.displayFileInfo(backupPath);

            System.out.println("\n=== MAINTENANCE CONFIGURATION ===");
            Properties configuration = BackupMaintenanceUtils.loadConfiguration();
            System.out.println("Backup directory: " + configuration.getProperty("backup.directory"));
            System.out.println("Retention days: " + configuration.getProperty("backup.retention.days"));
            System.out.println("Compression enabled: " + configuration.getProperty("backup.compression.enabled"));
            System.out.println("Automatic cleanup was not run.");

            BackupStatistics.displayStatistics(configuration.getProperty("backup.directory", "backups"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}