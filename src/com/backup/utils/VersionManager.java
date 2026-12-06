
package com.backup.utils;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;

public class VersionManager {

    private static final String BACKUP_DIRECTORY = "backups";

    // Generate the next backup version number
    public static int getNextVersion() {

        File directory = new File(BACKUP_DIRECTORY);

        if (!directory.exists()) {
            directory.mkdirs();
        }

        File[] files = directory.listFiles();

        int maxVersion = 0;

        if (files != null) {

            for (File file : files) {

                String name = file.getName();

                if (name.startsWith("backup_v")
                        && name.endsWith(".dat")) {

                    try {

                        String versionText = name.substring(
                                8, name.length() - 4);

                        int version = Integer.parseInt(versionText);

                        maxVersion = Math.max(maxVersion, version);

                    } catch (NumberFormatException e) {
                        // Ignore files with invalid version names
                    }
                }
            }
        }

        return maxVersion + 1;
    }

    // List all available backup versions
    public static void listVersions() {

        File directory = new File(BACKUP_DIRECTORY);

        File[] files = directory.listFiles((dir, name) ->
                name.matches("backup_v\\d+\\.dat"));

        System.out.println("\n=== AVAILABLE BACKUP VERSIONS ===");

        if (files == null || files.length == 0) {
            System.out.println("No backup versions found.");
            return;
        }

        Arrays.sort(files, Comparator.comparingInt(file -> {
            String name = file.getName();
            return Integer.parseInt(
                    name.substring(8, name.length() - 4));
        }));

        for (File file : files) {
            System.out.println(file.getName());
        }
    }
}
