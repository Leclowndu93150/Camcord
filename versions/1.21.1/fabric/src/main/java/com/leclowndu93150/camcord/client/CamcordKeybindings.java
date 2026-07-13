package com.leclowndu93150.camcord.client;

import com.leclowndu93150.camcord.CamcordConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class CamcordKeybindings {

    public static final KeyMapping TOGGLE_SHADER = KeyBindingHelper.registerKeyBinding(
        new KeyMapping("camcord.keybinding.toggle", GLFW.GLFW_KEY_F7, "camcord.keybinding.category")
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
