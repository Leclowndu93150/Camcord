package com.leclowndu93150.camcord.client;

import com.leclowndu93150.camcord.mixin.PostChainAccessor;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix4fStack;
import org.slf4j.Logger;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.nio.charset.StandardCharsets;

public class CamcordShaders {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_CACHED_TARGETS = 4;

    public static boolean enabled = false;
    public static boolean boarder = true;
    public static boolean fisheyeEnabled = true;
    public static boolean bokehEnabled = true;
    public static float fisheyeZoom = 2.0f;
    public static float fisheyeScale = 0.4f;
    public static float fisheyePinch = 1.75f;
    public static float nearPlane = 1.0f;
    public static float farPlane = 100.0f;
    public static float blurAmount = 24.0f;

    public static int renderCalls = 0;
    public static int loadCalls = 0;
    public static int loadFailures = 0;
    public static int mainRenderTargetChanges = 0;
    public static int cachedTargets = 0;

    private static final Map<RenderTarget, ShaderSet> shaderSets = new IdentityHashMap<>();
    private static final List<RenderTarget> targetOrder = new ArrayList<>();
    private static RenderTarget lastMainRenderTarget;
    private static ShaderSet activeShaderSet;

    private static ShaderSet load(Minecraft mc, RenderTarget mainRenderTarget) {
        loadCalls++;
        ShaderSet shaderSet = new ShaderSet(mainRenderTarget);
        ResourceManager resourceManager = new LegacyShaderResourceManager(mc.getResourceManager());
        try {
            shaderSet.shaderBokeh = new PostChain(
                mc.getTextureManager(),
                resourceManager,
                mainRenderTarget,
                ResourceLocation.fromNamespaceAndPath("camcord", "shaders/post/bokeh.json")
            );
            shaderSet.shaderBokeh.resize(mainRenderTarget.viewWidth, mainRenderTarget.viewHeight);
            List<PostPass> bokehPasses = ((PostChainAccessor) shaderSet.shaderBokeh).getPasses();
            for (PostPass pass : bokehPasses) {
                pass.getEffect().setSampler("DepthSampler", mainRenderTarget::getDepthTextureId);
            }

            shaderSet.shaderFisheye = new PostChain(
                mc.getTextureManager(),
                resourceManager,
                mainRenderTarget,
                ResourceLocation.fromNamespaceAndPath("camcord", "shaders/post/fisheye.json")
            );
            shaderSet.shaderFisheye.resize(mainRenderTarget.viewWidth, mainRenderTarget.viewHeight);

            shaderSet.shaderVhs = new PostChain(
                mc.getTextureManager(),
                resourceManager,
                mainRenderTarget,
                ResourceLocation.fromNamespaceAndPath("camcord", "shaders/post/vhs.json")
            );
            shaderSet.shaderVhs.resize(mainRenderTarget.viewWidth, mainRenderTarget.viewHeight);

            shaderSet.width = mainRenderTarget.viewWidth;
            shaderSet.height = mainRenderTarget.viewHeight;
            shaderSet.loaded = true;
            return shaderSet;
        } catch (Exception e) {
            loadFailures++;
            LOGGER.error("[Camcord] Failed to load post shaders", e);
            shaderSet.close();
            return null;
        }
    }

    private static void unloadAll() {
        for (ShaderSet shaderSet : shaderSets.values()) {
            shaderSet.close();
        }
        shaderSets.clear();
        targetOrder.clear();
        activeShaderSet = null;
        cachedTargets = 0;
    }

    public static void onRenderGuiPre(float partialTick) {
        renderCalls++;
        if (!enabled) {
            if (!shaderSets.isEmpty()) {
                unloadAll();
            }
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }

        RenderTarget mainRenderTarget = mc.getMainRenderTarget();
        if (mainRenderTarget != lastMainRenderTarget) {
            lastMainRenderTarget = mainRenderTarget;
            mainRenderTargetChanges++;
        }

        ShaderSet shaderSet = getShaderSet(mc, mainRenderTarget);
        if (shaderSet == null || !shaderSet.loaded) {
            return;
        }
        activeShaderSet = shaderSet;
        updateUniforms(shaderSet);
        RenderSystem.backupProjectionMatrix();
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        try {
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            if (bokehEnabled) {
                shaderSet.shaderBokeh.process(partialTick);
            }
            if (fisheyeEnabled) {
                shaderSet.shaderFisheye.process(partialTick);
            }
            if (boarder) {
                shaderSet.shaderVhs.process(partialTick);
            }
        } finally {
            mainRenderTarget.bindWrite(true);
            modelViewStack.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            RenderSystem.enableDepthTest();
        }
    }

    private static ShaderSet getShaderSet(Minecraft mc, RenderTarget mainRenderTarget) {
        ShaderSet shaderSet = shaderSets.get(mainRenderTarget);
        if (shaderSet != null && (shaderSet.width != mainRenderTarget.viewWidth || shaderSet.height != mainRenderTarget.viewHeight)) {
            shaderSet.close();
            shaderSets.remove(mainRenderTarget);
            targetOrder.remove(mainRenderTarget);
            shaderSet = null;
        }

        if (shaderSet == null) {
            shaderSet = load(mc, mainRenderTarget);
            if (shaderSet == null) {
                return null;
            }
            shaderSets.put(mainRenderTarget, shaderSet);
            targetOrder.add(mainRenderTarget);
            trimShaderSetCache();
        }
        cachedTargets = shaderSets.size();
        return shaderSet;
    }

    private static void trimShaderSetCache() {
        Iterator<RenderTarget> iterator = targetOrder.iterator();
        while (shaderSets.size() > MAX_CACHED_TARGETS && iterator.hasNext()) {
            RenderTarget renderTarget = iterator.next();
            if (renderTarget == lastMainRenderTarget) {
                continue;
            }
            ShaderSet shaderSet = shaderSets.remove(renderTarget);
            if (shaderSet != null) {
                shaderSet.close();
            }
            iterator.remove();
        }
        cachedTargets = shaderSets.size();
    }

    private static void updateUniforms(ShaderSet shaderSet) {
        List<PostPass> bokehPasses = ((PostChainAccessor) shaderSet.shaderBokeh).getPasses();
        for (PostPass pass : bokehPasses) {
            pass.getEffect().safeGetUniform("nearPlane").set(nearPlane);
            pass.getEffect().safeGetUniform("farPlane").set(farPlane);
            pass.getEffect().safeGetUniform("blurAmount").set(blurAmount);
        }

        List<PostPass> fisheyePasses = ((PostChainAccessor) shaderSet.shaderFisheye).getPasses();
        for (PostPass pass : fisheyePasses) {
            pass.getEffect().safeGetUniform("C1").set(fisheyeZoom);
            pass.getEffect().safeGetUniform("C2").set(fisheyeScale);
            pass.getEffect().safeGetUniform("zoomFactor").set(fisheyePinch);
        }
    }

    private static class ShaderSet {
        private final RenderTarget renderTarget;
        private PostChain shaderBokeh;
        private PostChain shaderFisheye;
        private PostChain shaderVhs;
        private boolean loaded;
        private int width;
        private int height;

        private ShaderSet(RenderTarget renderTarget) {
            this.renderTarget = renderTarget;
        }

        private void close() {
            if (shaderBokeh != null) {
                shaderBokeh.close();
                shaderBokeh = null;
            }
            if (shaderFisheye != null) {
                shaderFisheye.close();
                shaderFisheye = null;
            }
            if (shaderVhs != null) {
                shaderVhs.close();
                shaderVhs = null;
            }
            if (this == activeShaderSet) {
                activeShaderSet = null;
            }
            loaded = false;
        }
    }

    private static class LegacyShaderResourceManager implements ResourceManager {
        private final ResourceManager delegate;

        private LegacyShaderResourceManager(ResourceManager delegate) {
            this.delegate = delegate;
        }

        @Override
        public Optional<Resource> getResource(ResourceLocation resourceLocation) {
            ResourceLocation resolvedLocation = resolveLocation(resourceLocation);
            Optional<Resource> resource = delegate.getResource(resolvedLocation);
            if (resource.isEmpty()) {
                return resource;
            }
            if (shouldRewrite(resolvedLocation)) {
                return resource.map(this::rewriteResource);
            }
            return resource;
        }

        @Override
        public Set<String> getNamespaces() {
            return delegate.getNamespaces();
        }

        @Override
        public List<Resource> getResourceStack(ResourceLocation resourceLocation) {
            return delegate.getResourceStack(resolveLocation(resourceLocation));
        }

        @Override
        public Map<ResourceLocation, Resource> listResources(String path, Predicate<ResourceLocation> predicate) {
            return delegate.listResources(path, predicate);
        }

        @Override
        public Map<ResourceLocation, List<Resource>> listResourceStacks(String path, Predicate<ResourceLocation> predicate) {
            return delegate.listResourceStacks(path, predicate);
        }

        @Override
        public Stream<PackResources> listPacks() {
            return delegate.listPacks();
        }

        private ResourceLocation resolveLocation(ResourceLocation resourceLocation) {
            String path = resourceLocation.getPath();
            if ("minecraft".equals(resourceLocation.getNamespace()) && isCamcordProgramPath(path)) {
                return ResourceLocation.fromNamespaceAndPath("camcord", path);
            }
            return resourceLocation;
        }

        private boolean shouldRewrite(ResourceLocation resourceLocation) {
            String path = resourceLocation.getPath();
            return "camcord".equals(resourceLocation.getNamespace())
                && path.endsWith(".json")
                && (path.startsWith("shaders/post/") || isCamcordProgramPath(path));
        }

        private boolean isCamcordProgramPath(String path) {
            return path.startsWith("shaders/program/")
                && (path.endsWith("/bokeh.json")
                || path.endsWith("/bokeh_finish.json")
                || path.endsWith("/fisheye.json")
                || path.endsWith("/vhs.json")
                || path.endsWith("/bokeh.fsh")
                || path.endsWith("/bokeh_finish.fsh")
                || path.endsWith("/fisheye.fsh")
                || path.endsWith("/fisheye.vsh")
                || path.endsWith("/vhs.fsh"));
        }

        private Resource rewriteResource(Resource resource) {
            return new Resource(resource.source(), () -> {
                try {
                    String text = new String(resource.open().readAllBytes(), StandardCharsets.UTF_8);
                    String rewritten = text.replace("camcord:", "");
                    return new ByteArrayInputStream(rewritten.getBytes(StandardCharsets.UTF_8));
                } catch (IOException e) {
                    throw e;
                }
            }, resource::metadata);
        }
    }
}
