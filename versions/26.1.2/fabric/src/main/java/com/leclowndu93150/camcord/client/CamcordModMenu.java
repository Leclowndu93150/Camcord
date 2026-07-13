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
                config.fisheyeC1,
                config.fisheyeC2,
                config.fisheyeZoomFactor,
                config.bokehNearPlane,
                config.bokehFarPlane,
                config.bokehBlurAmount
            );
            return CamcordConfigScreen.create(parent, values, () -> {
                config.enabled = values.enabled;
                config.boarder = values.boarder;
                config.fisheyeEnabled = values.fisheyeEnabled;
                config.bokehEnabled = values.bokehEnabled;
                config.fisheyeC1 = values.fisheyeZoom;
                config.fisheyeC2 = values.fisheyeScale;
                config.fisheyeZoomFactor = values.fisheyePinch;
                config.bokehNearPlane = values.nearPlane;
                config.bokehFarPlane = values.farPlane;
                config.bokehBlurAmount = values.blurAmount;
                CamcordConfig.save();
            });
        };
    }
}

