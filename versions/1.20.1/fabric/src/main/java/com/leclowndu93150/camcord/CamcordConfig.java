package com.leclowndu93150.camcord;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.leclowndu93150.camcord.client.CamcordShaders;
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
    public boolean fisheyeEnabled = true;
    public boolean bokehEnabled = true;
    public float fisheyeZoom = 2.0f;
    public float fisheyeScale = 0.4f;
    public float fisheyePinch = 1.75f;
    public float nearPlane = 1.0f;
    public float farPlane = 100.0f;
    public float blurAmount = 24.0f;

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

    public static void sync() {
        CamcordShaders.enabled = INSTANCE.enabled;
        CamcordShaders.boarder = INSTANCE.boarder;
        CamcordShaders.fisheyeEnabled = INSTANCE.fisheyeEnabled;
        CamcordShaders.bokehEnabled = INSTANCE.bokehEnabled;
        CamcordShaders.fisheyeZoom = INSTANCE.fisheyeZoom;
        CamcordShaders.fisheyeScale = INSTANCE.fisheyeScale;
        CamcordShaders.fisheyePinch = INSTANCE.fisheyePinch;
        CamcordShaders.nearPlane = INSTANCE.nearPlane;
        CamcordShaders.farPlane = INSTANCE.farPlane;
        CamcordShaders.blurAmount = INSTANCE.blurAmount;
    }
}
