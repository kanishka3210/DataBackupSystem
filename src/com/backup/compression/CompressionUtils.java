
package com.backup.compression;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class CompressionUtils {

    // Compress a file using GZIP
    public static void compressFile(
            String sourceFile, String compressedFile)
            throws IOException {

        try (
            FileInputStream fis =
                    new FileInputStream(sourceFile);

            FileOutputStream fos =
                    new FileOutputStream(compressedFile);

            GZIPOutputStream gzip =
                    new GZIPOutputStream(fos)
        ) {

            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = fis.read(buffer)) != -1) {
                gzip.write(buffer, 0, bytesRead);
            }
        }

        System.out.println("File compressed successfully!");
    }

    // Decompress a GZIP file
    public static void decompressFile(
            String compressedFile, String outputFile)
            throws IOException {

        try (
            FileInputStream fis =
                    new FileInputStream(compressedFile);

            GZIPInputStream gzip =
                    new GZIPInputStream(fis);

            FileOutputStream fos =
                    new FileOutputStream(outputFile)
        ) {

            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = gzip.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }

        System.out.println("File decompressed successfully!");
    }
}

