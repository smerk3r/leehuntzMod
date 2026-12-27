package ru.leehuntz.mod;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Small, crash-safe client configuration stored in the user's config folder. */
public final class ModConfig {
    private static final Properties VALUES = new Properties();
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("leehuntzmod.properties");

    public static boolean autoSprint = true;
    public static boolean fastPlace = true;
    public static boolean fastBreak = true;
    public static boolean fastThrow = true;
    public static boolean wallCulling = true;
    public static boolean reduceParticles = false;
    public static boolean staticClouds = false;

    private ModConfig() {
    }

    public static void load() {
        if (Files.isRegularFile(FILE)) {
            try (InputStream input = Files.newInputStream(FILE)) {
                VALUES.load(input);
            } catch (IOException exception) {
                System.err.println("[LeeHuntz] Could not read config: " + exception.getMessage());
            }
        }

        autoSprint = readBoolean("autoSprint", true);
        fastPlace = readBoolean("fastPlace", true);
        fastBreak = readBoolean("fastBreak", true);
        fastThrow = readBoolean("fastThrow", true);
        wallCulling = readBoolean("wallCulling", true);
        reduceParticles = readBoolean("reduceParticles", false);
        staticClouds = readBoolean("staticClouds", false);
    }

    private static boolean readBoolean(String key, boolean fallback) {
        String value = VALUES.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value);
    }

    public static void save() {
        VALUES.setProperty("autoSprint", Boolean.toString(autoSprint));
        VALUES.setProperty("fastPlace", Boolean.toString(fastPlace));
        VALUES.setProperty("fastBreak", Boolean.toString(fastBreak));
        VALUES.setProperty("fastThrow", Boolean.toString(fastThrow));
        VALUES.setProperty("wallCulling", Boolean.toString(wallCulling));
        VALUES.setProperty("reduceParticles", Boolean.toString(reduceParticles));
        VALUES.setProperty("staticClouds", Boolean.toString(staticClouds));

        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                VALUES.store(output, "LeeHuntz Mod client settings");
            }
        } catch (IOException exception) {
            System.err.println("[LeeHuntz] Could not save config: " + exception.getMessage());
        }
    }

    public static void toggle(String feature) {
        switch (feature) {
            case "autoSprint" -> autoSprint = !autoSprint;
            case "fastPlace" -> fastPlace = !fastPlace;
            case "fastBreak" -> fastBreak = !fastBreak;
            case "fastThrow" -> fastThrow = !fastThrow;
            case "wallCulling" -> wallCulling = !wallCulling;
            case "reduceParticles" -> reduceParticles = !reduceParticles;
            case "staticClouds" -> staticClouds = !staticClouds;
            default -> {
                return;
            }
        }
        save();
    }
}
