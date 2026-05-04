package com.leclowndu93150.camcord.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;

public class CamcordShadersBridge {

    public static void register(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(CamcordShadersBridge::onRenderGuiPre);
    }

    private static void onRenderGuiPre(RenderGuiEvent.Pre event) {
        CamcordShaders.onRenderGuiPre(event.getPartialTick().getGameTimeDeltaPartialTick(false));
    }
}
