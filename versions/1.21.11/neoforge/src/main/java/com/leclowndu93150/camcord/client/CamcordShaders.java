package com.leclowndu93150.camcord.client;

import com.leclowndu93150.camcord.CamcordConfig;
import com.leclowndu93150.camcord.mixin.GameRendererAccessor;
import com.leclowndu93150.camcord.mixin.PostChainAccessor;
import com.leclowndu93150.camcord.mixin.PostPassAccessor;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.lwjgl.system.MemoryStack;

@OnlyIn(Dist.CLIENT)
public class CamcordShaders {

    private static PostChain bokeh;
    private static PostChain fisheye;
    private static PostChain vhs;
    private static boolean loaded = false;
    private static boolean loadFailed = false;

    private static final List<BokehPass> bokehPasses = new ArrayList<>();
    private static final List<GpuBuffer> fisheyeBuffers = new ArrayList<>();
    private static final float[][] BOKEH_PASS_CONFIGS = {
        {1.0F, 0.0F, 1.0F},
        {0.0F, 1.0F, 0.0F},
        {1.0F, 1.0F, 1.0F},
        {1.0F, -1.0F, 0.0F}
    };
    private static final int BOKEH_BUFFER_SIZE = new Std140SizeCalculator().putVec2().putFloat().putFloat().putFloat().putFloat().get();
    private static final int FISHEYE_BUFFER_SIZE = new Std140SizeCalculator().putFloat().putFloat().putFloat().get();

    private record BokehPass(GpuBuffer buffer, float blurNormalX, float blurNormalY, float firstPass) {}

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
        if (loaded) {
            captureUniformBuffers();
        }
    }

    private static void captureUniformBuffers() {
        bokehPasses.clear();
        fisheyeBuffers.clear();
        int bokehIndex = 0;

        for (PostPass pass : ((PostChainAccessor) bokeh).getPasses()) {
            Map<String, GpuBuffer> uniforms = ((PostPassAccessor) pass).getCustomUniforms();
            GpuBuffer oldBuffer = uniforms.get("BokehConfig");
            if (oldBuffer == null || bokehIndex >= BOKEH_PASS_CONFIGS.length) continue;
            float[] config = BOKEH_PASS_CONFIGS[bokehIndex++];
            GpuBuffer buffer;
            try (MemoryStack stack = MemoryStack.stackPush()) {
                Std140Builder builder = Std140Builder.onStack(stack, BOKEH_BUFFER_SIZE)
                    .putVec2(config[0], config[1])
                    .putFloat(config[2])
                    .putFloat(CamcordConfig.bokehNearPlane)
                    .putFloat(CamcordConfig.bokehFarPlane)
                    .putFloat(CamcordConfig.bokehBlurAmount);
                buffer = RenderSystem.getDevice().createBuffer(
                    () -> "Camcord BokehConfig",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE,
                    builder.get()
                );
            }
            oldBuffer.close();
            uniforms.put("BokehConfig", buffer);
            bokehPasses.add(new BokehPass(buffer, config[0], config[1], config[2]));
        }

        for (PostPass pass : ((PostChainAccessor) fisheye).getPasses()) {
            Map<String, GpuBuffer> uniforms = ((PostPassAccessor) pass).getCustomUniforms();
            GpuBuffer oldBuffer = uniforms.get("FisheyeConfig");
            if (oldBuffer == null) continue;
            GpuBuffer buffer;
            try (MemoryStack stack = MemoryStack.stackPush()) {
                Std140Builder builder = Std140Builder.onStack(stack, FISHEYE_BUFFER_SIZE)
                    .putFloat(CamcordConfig.fisheyeC1)
                    .putFloat(CamcordConfig.fisheyeC2)
                    .putFloat(CamcordConfig.fisheyeZoomFactor);
                buffer = RenderSystem.getDevice().createBuffer(
                    () -> "Camcord FisheyeConfig",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE,
                    builder.get()
                );
            }
            oldBuffer.close();
            uniforms.put("FisheyeConfig", buffer);
            fisheyeBuffers.add(buffer);
        }
    }

    private static void updateUniforms() {
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

        for (BokehPass pass : bokehPasses) {
            try (GpuBuffer.MappedView view = commandEncoder.mapBuffer(pass.buffer(), false, true)) {
                Std140Builder.intoBuffer(view.data())
                    .putVec2(pass.blurNormalX(), pass.blurNormalY())
                    .putFloat(pass.firstPass())
                    .putFloat(CamcordConfig.bokehNearPlane)
                    .putFloat(CamcordConfig.bokehFarPlane)
                    .putFloat(CamcordConfig.bokehBlurAmount);
            }
        }

        for (GpuBuffer buffer : fisheyeBuffers) {
            try (GpuBuffer.MappedView view = commandEncoder.mapBuffer(buffer, false, true)) {
                Std140Builder.intoBuffer(view.data())
                    .putFloat(CamcordConfig.fisheyeC1)
                    .putFloat(CamcordConfig.fisheyeC2)
                    .putFloat(CamcordConfig.fisheyeZoomFactor);
            }
        }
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

        updateUniforms();

        GameRenderer gameRenderer = mc.gameRenderer;
        var resourcePool = ((GameRendererAccessor) gameRenderer).getResourcePool();
        var mainTarget = mc.getMainRenderTarget();
        if (CamcordConfig.bokehEnabled) bokeh.process(mainTarget, resourcePool);
        if (CamcordConfig.fisheyeEnabled) fisheye.process(mainTarget, resourcePool);
        if (CamcordConfig.boarder) {
            vhs.process(mainTarget, resourcePool);
        }
    }

    public static void register(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(CamcordShaders::onRenderGuiPre);
    }
}
