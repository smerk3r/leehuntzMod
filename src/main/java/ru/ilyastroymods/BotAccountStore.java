package ru.ilyastroymods;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;

final class BotAccountStore {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("ilyastroymods")
            .resolve("bot-accounts.properties");
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final Properties ACCOUNTS = new Properties();
    private static boolean loaded;

    private BotAccountStore() {
    }

    static synchronized String getOrCreate(String server, String username) {
        load();
        String key = Base64.getUrlEncoder().withoutPadding().encodeToString(
                (server.toLowerCase() + "|" + username.toLowerCase()).getBytes(StandardCharsets.UTF_8)
        );

        String password = ACCOUNTS.getProperty(key);
        if (password != null && !password.isBlank()) {
            return password;
        }

        password = generatePassword();
        ACCOUNTS.setProperty(key, password);
        save();
        return password;
    }

    private static String generatePassword() {
        StringBuilder result = new StringBuilder(24);
        for (int i = 0; i < 24; i++) {
            result.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return result.toString();
    }

    private static void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        if (!Files.exists(FILE)) {
            return;
        }
        try (InputStream input = Files.newInputStream(FILE)) {
            ACCOUNTS.load(input);
        } catch (IOException exception) {
            System.err.println("[ilyastroymods] Не удалось загрузить локальные данные аккаунтов: "
                    + exception.getMessage());
        }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                ACCOUNTS.store(output, "Local bot account credentials. Do not share this file.");
            }
            try {
                Files.setPosixFilePermissions(FILE, java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
            } catch (UnsupportedOperationException ignored) {
                // Windows uses the folder's current-user ACL.
            }
        } catch (IOException exception) {
            System.err.println("[ilyastroymods] Не удалось сохранить локальные данные аккаунтов: "
                    + exception.getMessage());
        }
    }
}
