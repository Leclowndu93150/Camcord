package com.leclowndu93150.camcord;

import com.leclowndu93150.camcord.client.CamcordShaders;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

public class CamcordConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Toggles Camcord shader")
            .define("enabled", false);

    public static final ForgeConfigSpec.BooleanValue BOARDER = BUILDER
            .comment("Toggles VHS border on Camcord shader")
            .define("boarder", true);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    public static boolean enabled;
    public static boolean boarder;

    public static void register(IEventBus modBus) {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SPEC);
        modBus.register(CamcordConfig.class);
    }

    @SubscribeEvent
    public static void onLoad(ModConfigEvent event) {
        sync();
    }

    public static void sync() {
        enabled = ENABLED.get();
        boarder = BOARDER.get();
        CamcordShaders.enabled = enabled;
        CamcordShaders.boarder = boarder;
    }
}
