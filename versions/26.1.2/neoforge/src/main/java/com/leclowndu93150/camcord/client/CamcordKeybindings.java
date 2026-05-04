package com.leclowndu93150.camcord.client;

import com.leclowndu93150.camcord.CamcordConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

@OnlyIn(Dist.CLIENT)
public class CamcordKeybindings {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
        Identifier.fromNamespaceAndPath("camcord", "keybinding.category")
    );

    public static final KeyMapping TOGGLE_SHADER = new KeyMapping(
        "camcord.keybinding.toggle", GLFW.GLFW_KEY_F7, CATEGORY
    );

    public static void register(IEventBus modBus) {
        modBus.addListener(CamcordKeybindings::onRegisterKeyMappings);
        NeoForge.EVENT_BUS.addListener(CamcordKeybindings::onClientTickPost);
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(TOGGLE_SHADER);
    }

    private static void onClientTickPost(ClientTickEvent.Post event) {
        if (TOGGLE_SHADER.consumeClick()) {
            CamcordConfig.ENABLED.set(!CamcordConfig.ENABLED.get());
            CamcordConfig.SPEC.save();
            CamcordConfig.enabled = CamcordConfig.ENABLED.get();
        }
    }
}
