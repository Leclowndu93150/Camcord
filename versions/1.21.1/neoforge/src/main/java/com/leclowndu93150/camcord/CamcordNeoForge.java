package com.leclowndu93150.camcord;

import com.leclowndu93150.camcord.client.CamcordConfigScreenBridge;
import com.leclowndu93150.camcord.client.CamcordKeybindings;
import com.leclowndu93150.camcord.client.CamcordShadersBridge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("camcord")
public class CamcordNeoForge {

    public CamcordNeoForge(IEventBus modBus, ModContainer container) {
        CamcordConfig.register(modBus, container);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            CamcordConfigScreenBridge.register(container);
            CamcordKeybindings.register(modBus);
            CamcordShadersBridge.register(modBus);
        }
    }
}
