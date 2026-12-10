package xyz.goldendupe.gd_extras.utils;

import com.google.gson.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

public class FileUtils {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    public static void updateFile(File dataFolder, String file) {
        File targetFile = new File(dataFolder, file);

        // Ensure parent directories exist (supports paths like "lang/en_us.json")
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (InputStream resourceStream = FileUtils.class.getClassLoader().getResourceAsStream(file)) {
            if (resourceStream == null) {
                throw new IllegalArgumentException("Resource not found in JAR: " + file);
            }

            // 1. File doesn't exist yet -> copy directly from JAR
            if (!targetFile.exists()) {
                Files.copy(resourceStream, targetFile.toPath());
                return;
            }

            // 2. File exists -> parse both and merge missing keys
            JsonObject defaultJson;
            try (Reader defaultReader = new InputStreamReader(resourceStream, StandardCharsets.UTF_8)) {
                defaultJson = JsonParser.parseReader(defaultReader).getAsJsonObject();
            }

            JsonObject existingJson;
            try (Reader existingReader = Files.newBufferedReader(targetFile.toPath(), StandardCharsets.UTF_8)) {
                JsonElement parsed = JsonParser.parseReader(existingReader);
                existingJson = parsed.isJsonObject() ? parsed.getAsJsonObject() : new JsonObject();
            }

            // Only rewrite the file if at least one key was added
            if (mergeMissingKeys(existingJson, defaultJson)) {
                try (Writer writer = Files.newBufferedWriter(targetFile.toPath(), StandardCharsets.UTF_8)) {
                    GSON.toJson(existingJson, writer);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to copy or update file: " + file, e);
        }
    }

    private static boolean mergeMissingKeys(JsonObject target, JsonObject defaults) {
        boolean updated = false;

        for (Map.Entry<String, JsonElement> entry : defaults.entrySet()) {
            String key = entry.getKey();
            JsonElement defaultValue = entry.getValue();

            if (!target.has(key)) {
                target.add(key, defaultValue.deepCopy());
                updated = true;
            } else if (defaultValue.isJsonObject() && target.get(key).isJsonObject()) {
                if (mergeMissingKeys(target.getAsJsonObject(key), defaultValue.getAsJsonObject())) {
                    updated = true;
                }
            }
        }

        return updated;
    }}
