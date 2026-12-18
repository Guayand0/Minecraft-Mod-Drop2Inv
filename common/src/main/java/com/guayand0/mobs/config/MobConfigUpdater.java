package com.guayand0.mobs.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Adds mob IDs from the bundled defaults when they are absent from mobs.json. */
public final class MobConfigUpdater {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String[] CATEGORIES = {"passive", "neutral", "hostile"};

    private MobConfigUpdater() {
    }

    public static boolean addMissing(Path configPath) throws IOException {
        JsonObject defaults = readBundledDefaults();
        boolean configExists = Files.exists(configPath);
        JsonObject config = configExists
                ? parseObject(Files.readString(configPath, StandardCharsets.UTF_8), "mobs.json")
                : new JsonObject();

        Map<String, JsonArray> categoryArrays = new LinkedHashMap<>();
        Set<String> existingMobIds = new HashSet<>();
        boolean changed = !configExists;

        for (String category : CATEGORIES) {
            JsonElement currentValue = config.get(category);
            JsonArray currentArray;

            if (currentValue == null || currentValue.isJsonNull()) {
                currentArray = new JsonArray();
                config.add(category, currentArray);
                changed = true;
            } else if (currentValue.isJsonArray()) {
                currentArray = currentValue.getAsJsonArray();
            } else {
                throw new IOException("Category '" + category + "' in mobs.json must be an array.");
            }

            categoryArrays.put(category, currentArray);
            collectExistingIds(currentArray, existingMobIds);
        }

        for (String category : CATEGORIES) {
            JsonArray defaultsArray = requireArray(defaults, category, "mobs.default.json");
            JsonArray currentArray = categoryArrays.get(category);

            for (JsonElement entry : defaultsArray) {
                if (!entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()) {
                    throw new IOException("Category '" + category + "' in mobs.default.json must contain only mob IDs.");
                }

                String mobId = entry.getAsString();
                if (existingMobIds.add(mobId)) {
                    currentArray.add(mobId);
                    changed = true;
                }
            }
        }

        if (changed) {
            Path parent = configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(configPath, GSON.toJson(config), StandardCharsets.UTF_8);
        }

        return changed;
    }

    private static JsonObject readBundledDefaults() throws IOException {
        try (InputStream input = MobConfigUpdater.class.getClassLoader().getResourceAsStream("mobs.default.json")) {
            if (input == null) {
                throw new IOException("Bundled resource mobs.default.json was not found.");
            }
            return parseObject(new String(input.readAllBytes(), StandardCharsets.UTF_8), "mobs.default.json");
        }
    }

    private static JsonObject parseObject(String json, String name) throws IOException {
        try {
            JsonElement parsed = JsonParser.parseString(json);
            if (parsed.isJsonObject()) {
                return parsed.getAsJsonObject();
            }
        } catch (RuntimeException e) {
            throw new IOException("Could not parse " + name + ".", e);
        }
        throw new IOException(name + " must contain a JSON object.");
    }

    private static JsonArray requireArray(JsonObject object, String category, String sourceName) throws IOException {
        JsonElement value = object.get(category);
        if (value != null && value.isJsonArray()) {
            return value.getAsJsonArray();
        }
        throw new IOException("Category '" + category + "' in " + sourceName + " must be an array.");
    }

    private static void collectExistingIds(JsonArray category, Set<String> existingMobIds) {
        for (JsonElement entry : category) {
            if (entry.isJsonPrimitive() && entry.getAsJsonPrimitive().isString()) {
                existingMobIds.add(entry.getAsString());
            }
        }
    }
}
