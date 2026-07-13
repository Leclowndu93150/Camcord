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
            CamcordConfig.FISHEYE_C1.get().floatValue(),
            CamcordConfig.FISHEYE_C2.get().floatValue(),
            CamcordConfig.FISHEYE_ZOOM_FACTOR.get().floatValue(),
            CamcordConfig.BOKEH_NEAR_PLANE.get().floatValue(),
            CamcordConfig.BOKEH_FAR_PLANE.get().floatValue(),
            CamcordConfig.BOKEH_BLUR_AMOUNT.get().floatValue()
        );
        return CamcordConfigScreen.create(parent, values, () -> {
            CamcordConfig.ENABLED.set(values.enabled);
            CamcordConfig.BOARDER.set(values.boarder);
            CamcordConfig.FISHEYE_ENABLED.set(values.fisheyeEnabled);
            CamcordConfig.BOKEH_ENABLED.set(values.bokehEnabled);
            CamcordConfig.FISHEYE_C1.set((double) values.fisheyeZoom);
            CamcordConfig.FISHEYE_C2.set((double) values.fisheyeScale);
            CamcordConfig.FISHEYE_ZOOM_FACTOR.set((double) values.fisheyePinch);
            CamcordConfig.BOKEH_NEAR_PLANE.set((double) values.nearPlane);
            CamcordConfig.BOKEH_FAR_PLANE.set((double) values.farPlane);
            CamcordConfig.BOKEH_BLUR_AMOUNT.set((double) values.blurAmount);
            CamcordConfig.SPEC.save();
            CamcordConfig.sync();
        });
    }
}

