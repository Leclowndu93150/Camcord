package com.leclowndu93150.camcord.client;

import com.leclowndu93150.camcord.CamcordConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CamcordKeybindings {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
        Identifier.fromNamespaceAndPath("camcord", "keybinding.category")
    );

    public static final KeyMapping TOGGLE_SHADER = KeyBindingHelper.registerKeyBinding(
        new KeyMapping("camcord.keybinding.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F7, CATEGORY)
    );

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (TOGGLE_SHADER.consumeClick()) {
                CamcordConfig cfg = CamcordConfig.getInstance();
                cfg.enabled = !cfg.enabled;
                CamcordConfig.save();
            }
        });
    }
}
