package com.nopush.optimizer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.nopush.optimizer.NoPushOptimizer;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Loads / saves {@link NoPushConfig} as JSON. Writes are atomic so a crash can't corrupt the file. */
public final class ConfigManager {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("nopush-optimizer.json");

    private static NoPushConfig config = new NoPushConfig();

    private ConfigManager() {
    }

    public static NoPushConfig get() {
        return config;
    }

    public static void load() {
        if (Files.notExists(PATH)) {
            config = new NoPushConfig();
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
            NoPushConfig loaded = GSON.fromJson(reader, NoPushConfig.class);
            config = loaded != null ? loaded : new NoPushConfig();
            config.sanitize();
        } catch (IOException | JsonParseException e) {
            NoPushOptimizer.LOGGER.error("Config is broken, backing it up and resetting to defaults", e);
            backupBroken();
            config = new NoPushConfig();
        }
        save(); // writes back any newly added fields
    }

    public static void save() {
        Path tmp = PATH.resolveSibling(PATH.getFileName() + ".tmp");
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
            try {
                Files.move(tmp, PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            NoPushOptimizer.LOGGER.error("Could not save config to {}", PATH, e);
        }
    }

    private static void backupBroken() {
        try {
            Files.move(PATH, PATH.resolveSibling(PATH.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            NoPushOptimizer.LOGGER.warn("Could not back up broken config", e);
        }
    }
}
