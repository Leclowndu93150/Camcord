package com.leclowndu93150.camcord;

import com.leclowndu93150.camcord.client.CamcordKeybindings;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("camcord")
public class CamcordForge {

    public CamcordForge() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        CamcordConfig.register(modBus);
        CamcordKeybindings.register(modBus);
    }
}
