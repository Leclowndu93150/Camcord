package com.leclowndu93150.camcord.client;

import com.leclowndu93150.camcord.CamcordConfig;
import com.leclowndu93150.camcord.mixin.GameRendererAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Set;

@OnlyIn(Dist.CLIENT)
public class CamcordShaders {

    private static PostChain bokeh;
    private static PostChain fisheye;
    private static PostChain vhs;
    private static boolean loaded = false;
    private static boolean loadFailed = false;

    private static void load() {
        Minecraft mc = Minecraft.getInstance();
        bokeh = mc.getShaderManager().getPostChain(
            Identifier.fromNamespaceAndPath("camcord", "bokeh"),
            Set.of(PostChain.MAIN_TARGET_ID)
        );
        fisheye = mc.getShaderManager().getPostChain(
            Identifier.fromNamespaceAndPath("camcord", "fisheye"),
            Set.of(PostChain.MAIN_TARGET_ID)
        );
        vhs = mc.getShaderManager().getPostChain(
            Identifier.fromNamespaceAndPath("camcord", "vhs"),
            Set.of(PostChain.MAIN_TARGET_ID)
        );
        loaded = bokeh != null && fisheye != null && vhs != null;
        loadFailed = !loaded;
    }

    private static void onRenderGuiPre(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (!CamcordConfig.enabled) {
            loadFailed = false;
            return;
        }
        if (mc.level == null) return;
        if (!loaded && !loadFailed) {
            load();
        }
        if (!loaded) return;
        GameRenderer gameRenderer = mc.gameRenderer;
        var resourcePool = ((GameRendererAccessor) gameRenderer).getResourcePool();
        var mainTarget = mc.getMainRenderTarget();
        bokeh.process(mainTarget, resourcePool);
        fisheye.process(mainTarget, resourcePool);
        if (CamcordConfig.boarder) {
            vhs.process(mainTarget, resourcePool);
        }
    }

    public static void register(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(CamcordShaders::onRenderGuiPre);
    }
}
