package com.leclowndu93150.camcord;

import com.leclowndu93150.camcord.client.CamcordKeybindings;
import net.fabricmc.api.ClientModInitializer;

public class CamcordFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        CamcordConfig.load();
        CamcordKeybindings.init();
    }
}
