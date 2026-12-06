
package com.backup.utils;

import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;

public class FileUtils {

    // Create a directory if it doesn't exist
    public static void createDirectory(String directoryPath) {

        File directory = new File(directoryPath);

        if (!directory.exists()) {

            if (directory.mkdirs()) {
                System.out.println("Directory created successfully!");
            } else {
                System.out.println("Failed to create directory.");
            }

        } else {
            System.out.println("Directory already exists.");
        }
    }

    // Check whether a file exists
    public static boolean fileExists(String filePath) {

        File file = new File(filePath);

        return file.exists() && file.isFile();
    }

    // Get file size in bytes
    public static long getFileSize(String filePath) {

        File file = new File(filePath);

        if (fileExists(filePath)) {
            return file.length();
        }

        return -1;
    }

    // Delete a file
    public static boolean deleteFile(String filePath) {

        File file = new File(filePath);

        if (fileExists(filePath)) {
            return file.delete();
        }

        return false;
    }

    // Display file information
    public static void displayFileInfo(String filePath) {

        File file = new File(filePath);

        if (fileExists(filePath)) {

            double sizeKB = file.length() / 1024.0;

            DecimalFormat df = new DecimalFormat("#.##");

            System.out.println("\n=== FILE INFORMATION ===");
            System.out.println("File Name: " + file.getName());
            System.out.println("File Path: " + file.getAbsolutePath());
            System.out.println(
                    "File Size: " + df.format(sizeKB) + " KB");
            System.out.println(
                    "Readable: " + file.canRead());
            System.out.println(
                    "Writable: " + file.canWrite());

        } else {
            System.out.println("File does not exist!");
        }
    }
}

