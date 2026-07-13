package com.leclowndu93150.camcord.client;

import com.leclowndu93150.camcord.CamcordConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class CamcordModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            CamcordConfig config = CamcordConfig.getInstance();
            CamcordConfigScreen.Values values = new CamcordConfigScreen.Values(
                config.enabled,
                config.boarder,
                config.fisheyeEnabled,
                config.bokehEnabled,
                config.fisheyeZoom,
                config.fisheyeScale,
                config.fisheyePinch,
                config.nearPlane,
                config.farPlane,
                config.blurAmount
            );
            return CamcordConfigScreen.create(parent, values, () -> {
                config.enabled = values.enabled;
                config.boarder = values.boarder;
                config.fisheyeEnabled = values.fisheyeEnabled;
                config.bokehEnabled = values.bokehEnabled;
                config.fisheyeZoom = values.fisheyeZoom;
                config.fisheyeScale = values.fisheyeScale;
                config.fisheyePinch = values.fisheyePinch;
                config.nearPlane = values.nearPlane;
                config.farPlane = values.farPlane;
                config.blurAmount = values.blurAmount;
                CamcordConfig.save();
            });
        };
    }
}

