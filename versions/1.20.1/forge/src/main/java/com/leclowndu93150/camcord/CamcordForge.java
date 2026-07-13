package com.leclowndu93150.camcord;

import com.leclowndu93150.camcord.client.CamcordConfigScreenBridge;
import com.leclowndu93150.camcord.client.CamcordKeybindings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("camcord")
public class CamcordForge {

    public CamcordForge() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        CamcordConfig.register(modBus);
        CamcordKeybindings.register(modBus);
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> CamcordConfigScreenBridge::register);
    }
}
