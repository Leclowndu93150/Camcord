package com.leclowndu93150.camcord;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public class CamcordConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Enable camcord effects")
            .define("enabled", false);
    public static final ModConfigSpec.BooleanValue BOARDER = BUILDER
            .comment("Enable VHS border effect")
            .define("boarder", true);
    public static final ModConfigSpec.BooleanValue FISHEYE_ENABLED = BUILDER
            .comment("Enable fisheye effect")
            .define("fisheyeEnabled", true);
    public static final ModConfigSpec.BooleanValue BOKEH_ENABLED = BUILDER
            .comment("Enable bokeh depth-of-field effect")
            .define("bokehEnabled", true);
    public static final ModConfigSpec.DoubleValue FISHEYE_C1 = BUILDER
            .comment("Fisheye distortion amount")
            .defineInRange("fisheyeC1", 2.0, 0.0, 16.0);
    public static final ModConfigSpec.DoubleValue FISHEYE_C2 = BUILDER
            .comment("Fisheye distortion scale")
            .defineInRange("fisheyeC2", 0.4, 0.0, 16.0);
    public static final ModConfigSpec.DoubleValue FISHEYE_ZOOM_FACTOR = BUILDER
            .comment("Fisheye zoom/pinch factor")
            .defineInRange("fisheyeZoomFactor", 1.75, 0.0, 16.0);
    public static final ModConfigSpec.DoubleValue BOKEH_NEAR_PLANE = BUILDER
            .comment("Bokeh near plane")
            .defineInRange("bokehNearPlane", 1.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue BOKEH_FAR_PLANE = BUILDER
            .comment("Bokeh far plane")
            .defineInRange("bokehFarPlane", 100.0, 0.0, 10000.0);
    public static final ModConfigSpec.DoubleValue BOKEH_BLUR_AMOUNT = BUILDER
            .comment("Bokeh blur amount")
            .defineInRange("bokehBlurAmount", 24.0, 0.0, 256.0);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static boolean enabled;
    public static boolean boarder;
    public static boolean fisheyeEnabled;
    public static boolean bokehEnabled;
    public static float fisheyeC1;
    public static float fisheyeC2;
    public static float fisheyeZoomFactor;
    public static float bokehNearPlane;
    public static float bokehFarPlane;
    public static float bokehBlurAmount;

    static void onLoad(final ModConfigEvent event) {
        sync();
    }

    public static void sync() {
        enabled = ENABLED.get();
        boarder = BOARDER.get();
        fisheyeEnabled = FISHEYE_ENABLED.get();
        bokehEnabled = BOKEH_ENABLED.get();
        fisheyeC1 = FISHEYE_C1.get().floatValue();
        fisheyeC2 = FISHEYE_C2.get().floatValue();
        fisheyeZoomFactor = FISHEYE_ZOOM_FACTOR.get().floatValue();
        bokehNearPlane = BOKEH_NEAR_PLANE.get().floatValue();
        bokehFarPlane = BOKEH_FAR_PLANE.get().floatValue();
        bokehBlurAmount = BOKEH_BLUR_AMOUNT.get().floatValue();
    }

    public static void register(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
        modBus.addListener(CamcordConfig::onLoad);
    }
}
