package com.leclowndu93150.camcord;

import com.leclowndu93150.camcord.client.CamcordShaders;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public class CamcordConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED = BUILDER
        .comment("Toggles Camcord shader")
        .define("enabled", false);

    public static final ModConfigSpec.BooleanValue BOARDER = BUILDER
        .comment("Toggles VHS border on Camcord shader")
        .define("boarder", true);

    public static final ModConfigSpec.BooleanValue FISHEYE_ENABLED = BUILDER
        .comment("Toggles fisheye effect")
        .define("fisheyeEnabled", true);

    public static final ModConfigSpec.BooleanValue BOKEH_ENABLED = BUILDER
        .comment("Toggles bokeh depth-of-field effect")
        .define("bokehEnabled", true);

    public static final ModConfigSpec.DoubleValue FISHEYE_ZOOM = BUILDER
        .comment("Fisheye distortion amount")
        .defineInRange("fisheyeZoom", 2.0, 0.0, 16.0);

    public static final ModConfigSpec.DoubleValue FISHEYE_SCALE = BUILDER
        .comment("Fisheye distortion scale")
        .defineInRange("fisheyeScale", 0.4, 0.0, 16.0);

    public static final ModConfigSpec.DoubleValue FISHEYE_PINCH = BUILDER
        .comment("Fisheye zoom/pinch factor")
        .defineInRange("fisheyePinch", 1.75, 0.0, 16.0);

    public static final ModConfigSpec.DoubleValue NEAR_PLANE = BUILDER
        .comment("Bokeh near plane")
        .defineInRange("nearPlane", 1.0, 0.0, 1000.0);

    public static final ModConfigSpec.DoubleValue FAR_PLANE = BUILDER
        .comment("Bokeh far plane")
        .defineInRange("farPlane", 100.0, 0.0, 10000.0);

    public static final ModConfigSpec.DoubleValue BLUR_AMOUNT = BUILDER
        .comment("Bokeh blur amount")
        .defineInRange("blurAmount", 24.0, 0.0, 256.0);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static boolean enabled;
    public static boolean boarder;

    public static void register(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
        modBus.addListener(CamcordConfig::onLoad);
    }

    public static void onLoad(ModConfigEvent event) {
        sync();
    }

    public static void sync() {
        enabled = ENABLED.get();
        boarder = BOARDER.get();
        CamcordShaders.enabled = enabled;
        CamcordShaders.boarder = boarder;
        CamcordShaders.fisheyeEnabled = FISHEYE_ENABLED.get();
        CamcordShaders.bokehEnabled = BOKEH_ENABLED.get();
        CamcordShaders.fisheyeZoom = FISHEYE_ZOOM.get().floatValue();
        CamcordShaders.fisheyeScale = FISHEYE_SCALE.get().floatValue();
        CamcordShaders.fisheyePinch = FISHEYE_PINCH.get().floatValue();
        CamcordShaders.nearPlane = NEAR_PLANE.get().floatValue();
        CamcordShaders.farPlane = FAR_PLANE.get().floatValue();
        CamcordShaders.blurAmount = BLUR_AMOUNT.get().floatValue();
    }
}
