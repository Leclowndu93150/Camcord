package com.leclowndu93150.camcord.client;

import com.leclowndu93150.camcord.Camcord;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Camcord.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class CamcordForgeShadersBridge {

    @SubscribeEvent
    public static void onRenderGuiPre(RenderGuiEvent.Pre event) {
        CamcordShaders.onRenderGuiPre(event.getPartialTick());
    }
}
