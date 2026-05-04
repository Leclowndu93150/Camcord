package com.leclowndu93150.camcord.client;

import com.leclowndu93150.camcord.CamcordConfig;
import com.leclowndu93150.camcord.mixin.GameRendererAccessor;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;

import java.util.Set;

public class CamcordShaders {

    private static PostChain bokeh;
    private static PostChain fisheye;
    private static PostChain vhs;
    private static boolean loaded = false;
    private static boolean loadFailed = false;

    private static void load() {
        Minecraft mc = Minecraft.getInstance();
        bokeh = mc.getShaderManager().getPostChain(
            Identifier.fromNamespaceAndPath("camcord", "bokeh"), Set.of(PostChain.MAIN_TARGET_ID));
        fisheye = mc.getShaderManager().getPostChain(
            Identifier.fromNamespaceAndPath("camcord", "fisheye"), Set.of(PostChain.MAIN_TARGET_ID));
        vhs = mc.getShaderManager().getPostChain(
            Identifier.fromNamespaceAndPath("camcord", "vhs"), Set.of(PostChain.MAIN_TARGET_ID));
        loaded = bokeh != null && fisheye != null && vhs != null;
        loadFailed = !loaded;
    }

    public static void init() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (!CamcordConfig.ENABLED) {
                loadFailed = false;
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            if (!loaded && !loadFailed) {
                load();
            }
            if (!loaded) return;

            var resourcePool = ((GameRendererAccessor) mc.gameRenderer).getResourcePool();
            bokeh.process(mc.getMainRenderTarget(), resourcePool);
            fisheye.process(mc.getMainRenderTarget(), resourcePool);
            if (CamcordConfig.BOARDER) vhs.process(mc.getMainRenderTarget(), resourcePool);
        });
    }
}
