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

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static boolean enabled;
    public static boolean boarder;

    static void onLoad(final ModConfigEvent event) {
        enabled = ENABLED.get();
        boarder = BOARDER.get();
    }

    public static void register(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
        modBus.addListener(CamcordConfig::onLoad);
    }
}
