
package com.backup.utils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class FileComparisonUtils {

    // Compare two files character by character
    public static boolean compareFiles(
            String firstPath, String secondPath)
            throws IOException {

        File first = new File(firstPath);
        File second = new File(secondPath);

        if (!first.isFile() || !second.isFile()) {
            throw new IOException("Both input files must exist.");
        }

        try (BufferedReader reader1 =
                     new BufferedReader(new FileReader(first));
             BufferedReader reader2 =
                     new BufferedReader(new FileReader(second))) {

            int character1;
            int character2;
            long position = 0;

            while (true) {

                character1 = reader1.read();
                character2 = reader2.read();

                if (character1 != character2) {
                    System.out.println(
                            "Files differ at character position: "
                                    + position);
                    return false;
                }

                if (character1 == -1) {
                    System.out.println("Files are identical.");
                    return true;
                }

                position++;
            }
        }
    }

    // Merge two text files into one output file
    public static void mergeFiles(
            String firstPath,
            String secondPath,
            String outputPath) throws IOException {

        File first = new File(firstPath).getCanonicalFile();
        File second = new File(secondPath).getCanonicalFile();
        File output = new File(outputPath).getCanonicalFile();

        if (!first.isFile() || !second.isFile()) {
            throw new IOException("Input files must exist.");
        }

        if (output.equals(first) || output.equals(second)) {
            throw new IOException(
                    "Output file must be different from input files.");
        }

        try (BufferedReader reader1 =
                     new BufferedReader(new FileReader(first));
             BufferedReader reader2 =
                     new BufferedReader(new FileReader(second));
             BufferedWriter writer =
                     new BufferedWriter(new FileWriter(output))) {

            int lastCharacter = copyContent(reader1, writer);

            if (lastCharacter != -1
                    && lastCharacter != '\n'
                    && lastCharacter != '\r') {
                writer.newLine();
            }

            copyContent(reader2, writer);

            System.out.println("Files merged successfully!");
            System.out.println("Output: " + outputPath);
        }
    }

    private static int copyContent(
            BufferedReader reader,
            BufferedWriter writer) throws IOException {

        int character;
        int lastCharacter = -1;

        while ((character = reader.read()) != -1) {
            writer.write(character);
            lastCharacter = character;
        }

        return lastCharacter;
    }
}
