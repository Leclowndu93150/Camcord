package com.leclowndu93150.camcord.client;

import com.leclowndu93150.camcord.CamcordConfig;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = "camcord", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class CamcordKeybindings {
    public static final KeyMapping TOGGLE_SHADER = new KeyMapping(
            "camcord.keybinding.toggle",
            GLFW.GLFW_KEY_F7,
            "camcord.keybinding.category"
    );

    public static void register(IEventBus modBus) {
        modBus.addListener(CamcordKeybindings::onRegisterKeyMappings);
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_SHADER);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (TOGGLE_SHADER.consumeClick()) {
            CamcordConfig.ENABLED.set(!CamcordConfig.ENABLED.get());
            CamcordConfig.SPEC.save();
            CamcordConfig.sync();
            CamcordShaders.enabled = CamcordConfig.enabled;
        }
    }
}
