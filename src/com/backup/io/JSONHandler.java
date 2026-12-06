package com.backup.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** JSON import/export backed by Google's Gson library. */
public final class JSONHandler {
    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>() { }.getType();
    private static final Gson GSON = new GsonBuilder()
            .serializeNulls()
            .disableHtmlEscaping()
            .setPrettyPrinting()
            .create();

    private JSONHandler() { }

    public static void exportToJSON(Map<String, Object> data, String filePath) throws IOException {
        if (data == null) throw new IOException("Data cannot be null.");
        if (filePath == null || filePath.trim().isEmpty()) throw new IOException("File path cannot be empty.");
        try {
            String json = GSON.toJson(data, MAP_TYPE);
            Files.writeString(Path.of(filePath), json + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            throw new IOException("Unable to export JSON.", e);
        }
        System.out.println("JSON exported successfully!");
    }

    public static Map<String, Object> importFromJSON(String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) throw new IOException("File path cannot be empty.");
        String json = Files.readString(Path.of(filePath), StandardCharsets.UTF_8);
        try {
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) throw new IOException("JSON must contain an object.");
            return decodeObject(root.getAsJsonObject());
        } catch (RuntimeException e) {
            throw new IOException("Invalid JSON object.", e);
        }
    }

    private static Map<String, Object> decodeObject(JsonObject object) {
        Map<String, Object> result = new LinkedHashMap<>();
        object.entrySet().forEach(entry -> result.put(entry.getKey(), decode(entry.getValue())));
        return result;
    }

    private static Object decode(JsonElement element) {
        if (element == null || element.isJsonNull()) return null;
        if (element.isJsonObject()) return decodeObject(element.getAsJsonObject());
        if (element.isJsonArray()) {
            List<Object> result = new ArrayList<>();
            JsonArray array = element.getAsJsonArray();
            array.forEach(item -> result.add(decode(item)));
            return result;
        }
        if (element.getAsJsonPrimitive().isBoolean()) return element.getAsBoolean();
        if (element.getAsJsonPrimitive().isString()) return element.getAsString();
        try {
            return element.getAsBigDecimal().intValueExact();
        } catch (ArithmeticException ignored) { }
        try {
            return element.getAsBigDecimal().longValueExact();
        } catch (ArithmeticException ignored) { }
        return element.getAsDouble();
    }
}