package com.leclowndu93150.camcord.mixin;

import com.leclowndu93150.camcord.client.CamcordShaders;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;endFrame()V"))
    private void camcord$applyShaders(DeltaTracker deltaTracker, boolean advanceGameTime, CallbackInfo ci) {
        CamcordShaders.applyShaders();
    }
}
