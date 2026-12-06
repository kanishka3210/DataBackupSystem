
package com.backup.io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class CSVHandler {

    // Export data to CSV
    public static void exportToCSV(
            Map<String, Object> data, String filePath)
            throws IOException {

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(filePath))) {

            writer.write("Key,Value,Type");
            writer.newLine();

            for (Map.Entry<String, Object> entry : data.entrySet()) {

                Object value = entry.getValue();

                writer.write(
                    escape(entry.getKey()) + "," +
                    escape(String.valueOf(value)) + "," +
                    value.getClass().getSimpleName()
                );

                writer.newLine();
            }
        }

        System.out.println("CSV exported successfully!");
    }

    // Import data from CSV
    public static Map<String, Object> importFromCSV(
            String filePath) throws IOException {

        Map<String, Object> data = new HashMap<>();

        try (BufferedReader reader =
                new BufferedReader(new FileReader(filePath))) {

            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {

                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] parts = parseCSVLine(line);

                if (parts.length == 3) {

                    String key = parts[0];
                    String value = parts[1];
                    String type = parts[2];

                    Object convertedValue;

                    switch (type) {
                        case "Integer":
                            convertedValue = Integer.parseInt(value);
                            break;

                        case "Double":
                            convertedValue = Double.parseDouble(value);
                            break;

                        case "Boolean":
                            convertedValue = Boolean.parseBoolean(value);
                            break;

                        default:
                            convertedValue = value;
                    }

                    data.put(key, convertedValue);
                }
            }
        }

        System.out.println("CSV imported successfully!");

        return data;
    }

    // Handle commas and quotes in CSV values
    private static String escape(String value) {

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Parse CSV line
    private static String[] parseCSVLine(String line) {

        java.util.List<String> values = new java.util.ArrayList<>();

        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char ch = line.charAt(i);

            if (ch == '"') {

                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    current.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (ch == ',' && !insideQuotes) {

                values.add(current.toString());
                current.setLength(0);

            } else {
                current.append(ch);
            }
        }

        values.add(current.toString());

        return values.toArray(new String[0]);
    }
}

