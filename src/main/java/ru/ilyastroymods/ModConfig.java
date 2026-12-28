package ru.ilyastroymods;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ModConfig {
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("ilyastroymods.properties");

    public static boolean autoSprint = true;
    public static boolean fastPlace = true;
    public static boolean fastBreak = true;
    public static int botCount = 3;
    public static int botIntervalSeconds = 2;
    public static String botName = "Nick";

    private ModConfig() {
    }

    public static void load() {
        Properties properties = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream input = Files.newInputStream(FILE)) {
                properties.load(input);
            } catch (IOException exception) {
                System.err.println("[ilyastroymods] Не удалось прочитать конфигурацию: " + exception.getMessage());
            }
        }

        autoSprint = Boolean.parseBoolean(properties.getProperty("autoSprint", "true"));
        fastPlace = Boolean.parseBoolean(properties.getProperty("fastPlace", "true"));
        fastBreak = Boolean.parseBoolean(properties.getProperty("fastBreak", "true"));
        botCount = parseInt(properties.getProperty("botCount"), 3, 1, LocalNpcManager.MAX_BOTS);
        botIntervalSeconds = parseInt(properties.getProperty("botIntervalSeconds"), 2, 1, 10);
        botName = sanitizeName(properties.getProperty("botName", "Nick"));
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("autoSprint", Boolean.toString(autoSprint));
        properties.setProperty("fastPlace", Boolean.toString(fastPlace));
        properties.setProperty("fastBreak", Boolean.toString(fastBreak));
        properties.setProperty("botCount", Integer.toString(botCount));
        properties.setProperty("botIntervalSeconds", Integer.toString(botIntervalSeconds));
        properties.setProperty("botName", sanitizeName(botName));

        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "ilyastroymods settings");
            }
        } catch (IOException exception) {
            System.err.println("[ilyastroymods] Не удалось сохранить конфигурацию: " + exception.getMessage());
        }
    }

    public static int parseInt(String value, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(value)));
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    public static String sanitizeName(String name) {
        String clean = name == null ? "" : name.replaceAll("[^A-Za-z0-9_]", "");
        if (clean.isBlank()) {
            clean = "Nick";
        }
        return clean.substring(0, Math.min(12, clean.length()));
    }
}
