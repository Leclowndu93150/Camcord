package com.leclowndu93150.camcord.client;

import com.leclowndu93150.camcord.CamcordConfig;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@OnlyIn(Dist.CLIENT)
public final class CamcordConfigScreenBridge {

    private CamcordConfigScreenBridge() {
    }

    public static void register(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (ignored, parent) -> create(parent));
    }

    private static Screen create(Screen parent) {
        CamcordConfigScreen.Values values = new CamcordConfigScreen.Values(
            CamcordConfig.ENABLED.get(),
            CamcordConfig.BOARDER.get(),
            CamcordConfig.FISHEYE_ENABLED.get(),
            CamcordConfig.BOKEH_ENABLED.get(),
            CamcordConfig.FISHEYE_ZOOM.get().floatValue(),
            CamcordConfig.FISHEYE_SCALE.get().floatValue(),
            CamcordConfig.FISHEYE_PINCH.get().floatValue(),
            CamcordConfig.NEAR_PLANE.get().floatValue(),
            CamcordConfig.FAR_PLANE.get().floatValue(),
            CamcordConfig.BLUR_AMOUNT.get().floatValue()
        );
        return CamcordConfigScreen.create(parent, values, () -> {
            CamcordConfig.ENABLED.set(values.enabled);
            CamcordConfig.BOARDER.set(values.boarder);
            CamcordConfig.FISHEYE_ENABLED.set(values.fisheyeEnabled);
            CamcordConfig.BOKEH_ENABLED.set(values.bokehEnabled);
            CamcordConfig.FISHEYE_ZOOM.set((double) values.fisheyeZoom);
            CamcordConfig.FISHEYE_SCALE.set((double) values.fisheyeScale);
            CamcordConfig.FISHEYE_PINCH.set((double) values.fisheyePinch);
            CamcordConfig.NEAR_PLANE.set((double) values.nearPlane);
            CamcordConfig.FAR_PLANE.set((double) values.farPlane);
            CamcordConfig.BLUR_AMOUNT.set((double) values.blurAmount);
            CamcordConfig.SPEC.save();
            CamcordConfig.sync();
        });
    }
}

