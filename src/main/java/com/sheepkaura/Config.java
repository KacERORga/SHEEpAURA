package com.sheepkaura;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.*;

/**
 * Simple JSON-based config for SHEEPkAURA.
 * Stored in the Fabric config directory: config/sheepkaura.json
 */
public class Config {
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve("sheepkaura");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("config.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean enabled = false;
    public double radius = 5.0;
    public boolean targetPlayers = true;
    public boolean targetMobs = true;
    public boolean excludePlayersInCreative = true;

    private Config() {
        // defaults
    }

    public static Config getInstance() {
        return Holder.INSTANCE;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_DIR);
            JsonObject obj = new JsonObject();
            obj.addProperty("enabled", enabled);
            obj.addProperty("radius", radius);
            obj.addProperty("targetPlayers", targetPlayers);
            obj.addProperty("targetMobs", targetMobs);
            obj.addProperty("excludePlayersInCreative", excludePlayersInCreative);
            String json = GSON.toJson(obj);
            Files.writeString(CONFIG_FILE, json);
        } catch (IOException e) {
            SHEEPkAURAMod.LOGGER.error("Failed to save SHEEPkAURA config", e);
        }
    }

    public void load() {
        try {
            if (!Files.exists(CONFIG_FILE)) {
                save(); // create defaults
                return;
            }
            String json = Files.readString(CONFIG_FILE);
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            if (obj.has("enabled")) enabled = obj.get("enabled").getAsBoolean();
            if (obj.has("radius")) radius = obj.get("radius").getAsDouble();
            if (obj.has("targetPlayers")) targetPlayers = obj.get("targetPlayers").getAsBoolean();
            if (obj.has("targetMobs")) targetMobs = obj.get("targetMobs").getAsBoolean();
            if (obj.has("excludePlayersInCreative")) excludePlayersInCreative = obj.get("excludePlayersInCreative").getAsBoolean();
        } catch (Exception e) {
            SHEEPkAURAMod.LOGGER.error("Failed to load SHEEPkAURA config, using defaults", e);
        }
    }

    private static class Holder {
        private static final Config INSTANCE = new Config();
    }
}