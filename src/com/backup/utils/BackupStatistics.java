
package com.backup.utils;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;

public class BackupStatistics {

    public static void displayStatistics(String directoryPath) {

        File directory = new File(directoryPath);

        if (!directory.isDirectory()) {
            System.out.println("Backup directory not found.");
            return;
        }

        File[] files = directory.listFiles(File::isFile);

        if (files == null) {
            System.out.println("Unable to read backup directory.");
            return;
        }

        long totalSize = 0;
        long binarySize = 0;
        long compressedSize = 0;
        long csvSize = 0;
        long jsonSize = 0;

        int binaryCount = 0;
        int compressedCount = 0;
        int csvCount = 0;
        int jsonCount = 0;

        long sevenDays = System.currentTimeMillis()
                - 7L * 24 * 60 * 60 * 1000;

        long thirtyDays = System.currentTimeMillis()
                - 30L * 24 * 60 * 60 * 1000;

        int lastSevenDays = 0;
        int lastThirtyDays = 0;

        for (File file : files) {

            long size = file.length();
            totalSize += size;

            String name = file.getName().toLowerCase();

            if (name.endsWith(".dat.gz")) {
                compressedCount++;
                compressedSize += size;

            } else if (name.endsWith(".dat")) {
                binaryCount++;
                binarySize += size;

                if (name.matches("backup_v\\d+\\.dat")) {

                    if (file.lastModified() >= sevenDays) {
                        lastSevenDays++;
                    }

                    if (file.lastModified() >= thirtyDays) {
                        lastThirtyDays++;
                    }
                }

            } else if (name.endsWith(".csv")) {
                csvCount++;
                csvSize += size;

            } else if (name.endsWith(".json")) {
                jsonCount++;
                jsonSize += size;
            }
        }

        System.out.println("\n=== BACKUP STATISTICS ===");

        System.out.println("\n--- Storage Usage ---");
        System.out.printf("Binary files: %.2f KB%n",
                binarySize / 1024.0);
        System.out.printf("Compressed files: %.2f KB%n",
                compressedSize / 1024.0);
        System.out.printf("CSV files: %.2f KB%n",
                csvSize / 1024.0);
        System.out.printf("JSON files: %.2f KB%n",
                jsonSize / 1024.0);
        System.out.printf("Total storage: %.2f KB%n",
                totalSize / 1024.0);

        System.out.println("\n--- File Counts ---");
        System.out.println("Binary: " + binaryCount);
        System.out.println("Compressed: " + compressedCount);
        System.out.println("CSV: " + csvCount);
        System.out.println("JSON: " + jsonCount);

        System.out.println("\n--- Backup Frequency ---");
        System.out.println("Last 7 days: " + lastSevenDays);
        System.out.println("Last 30 days: " + lastThirtyDays);

        double averageSize = binaryCount == 0
                ? 0
                : (double) binarySize / binaryCount;

        System.out.printf(
                "Average binary backup size: %.2f KB%n",
                averageSize / 1024.0);
    }
}
