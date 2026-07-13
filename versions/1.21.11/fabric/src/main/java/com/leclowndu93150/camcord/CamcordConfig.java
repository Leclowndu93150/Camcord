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
    public boolean fisheyeEnabled = true;
    public boolean bokehEnabled = true;
    public float fisheyeC1 = 2.0f;
    public float fisheyeC2 = 0.4f;
    public float fisheyeZoomFactor = 1.75f;
    public float bokehNearPlane = 1.0f;
    public float bokehFarPlane = 100.0f;
    public float bokehBlurAmount = 24.0f;

    public static boolean ENABLED;
    public static boolean BOARDER;
    public static boolean FISHEYE_ENABLED;
    public static boolean BOKEH_ENABLED;
    public static float FISHEYE_C1;
    public static float FISHEYE_C2;
    public static float FISHEYE_ZOOM_FACTOR;
    public static float BOKEH_NEAR_PLANE;
    public static float BOKEH_FAR_PLANE;
    public static float BOKEH_BLUR_AMOUNT;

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
        FISHEYE_ENABLED = INSTANCE.fisheyeEnabled;
        BOKEH_ENABLED = INSTANCE.bokehEnabled;
        FISHEYE_C1 = INSTANCE.fisheyeC1;
        FISHEYE_C2 = INSTANCE.fisheyeC2;
        FISHEYE_ZOOM_FACTOR = INSTANCE.fisheyeZoomFactor;
        BOKEH_NEAR_PLANE = INSTANCE.bokehNearPlane;
        BOKEH_FAR_PLANE = INSTANCE.bokehFarPlane;
        BOKEH_BLUR_AMOUNT = INSTANCE.bokehBlurAmount;
    }
}
