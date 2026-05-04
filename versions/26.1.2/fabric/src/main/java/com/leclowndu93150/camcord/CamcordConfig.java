package com.leclowndu93150.camcord;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class CamcordConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("camcord.json");
    private static CamcordConfig INSTANCE = new CamcordConfig();

    public boolean enabled = false;
    public boolean boarder = true;

    public static boolean ENABLED;
    public static boolean BOARDER;

    public static CamcordConfig getInstance() {
        return INSTANCE;
    }

    public static void load() {
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH)) {
                INSTANCE = GSON.fromJson(reader, CamcordConfig.class);
            } catch (IOException e) {
                INSTANCE = new CamcordConfig();
            }
        }
        sync();
    }

    public static void save() {
        sync();
        try (Writer writer = Files.newBufferedWriter(PATH)) {
            GSON.toJson(INSTANCE, writer);
        } catch (IOException ignored) {
        }
    }

    private static void sync() {
        ENABLED = INSTANCE.enabled;
        BOARDER = INSTANCE.boarder;
    }
}
