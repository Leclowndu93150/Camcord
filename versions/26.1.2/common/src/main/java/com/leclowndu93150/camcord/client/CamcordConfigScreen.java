package com.leclowndu93150.camcord.client;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class CamcordConfigScreen {

    private CamcordConfigScreen() {
    }

    public static Screen create(Screen parent, Values values, Runnable save) {
        return YetAnotherConfigLib.createBuilder()
            .title(Component.translatable("camcord.config.title"))
            .category(ConfigCategory.createBuilder()
                .name(Component.translatable("camcord.config.category.general"))
                .option(booleanOption("enabled", false, () -> values.enabled, value -> values.enabled = value))
                .option(booleanOption("boarder", true, () -> values.boarder, value -> values.boarder = value))
                .build())
            .category(ConfigCategory.createBuilder()
                .name(Component.translatable("camcord.config.category.bokeh"))
                .option(booleanOption("bokehEnabled", true, () -> values.bokehEnabled, value -> values.bokehEnabled = value))
                .option(floatOption("nearPlane", 1.0F, 0.0F, 1000.0F, 0.1F, () -> values.nearPlane, value -> values.nearPlane = value))
                .option(floatOption("farPlane", 100.0F, 0.0F, 10000.0F, 1.0F, () -> values.farPlane, value -> values.farPlane = value))
                .option(floatOption("blurAmount", 24.0F, 0.0F, 256.0F, 1.0F, () -> values.blurAmount, value -> values.blurAmount = value))
                .build())
            .category(ConfigCategory.createBuilder()
                .name(Component.translatable("camcord.config.category.fisheye"))
                .option(booleanOption("fisheyeEnabled", true, () -> values.fisheyeEnabled, value -> values.fisheyeEnabled = value))
                .option(floatOption("fisheyeZoom", 2.0F, 0.0F, 16.0F, 0.05F, () -> values.fisheyeZoom, value -> values.fisheyeZoom = value))
                .option(floatOption("fisheyeScale", 0.4F, 0.0F, 16.0F, 0.05F, () -> values.fisheyeScale, value -> values.fisheyeScale = value))
                .option(floatOption("fisheyePinch", 1.75F, 0.0F, 16.0F, 0.05F, () -> values.fisheyePinch, value -> values.fisheyePinch = value))
                .build())
            .save(save)
            .build()
            .generateScreen(parent);
    }

    private static Option<Boolean> booleanOption(
        String key,
        boolean defaultValue,
        Supplier<Boolean> getter,
        Consumer<Boolean> setter
    ) {
        return Option.<Boolean>createBuilder()
            .name(Component.translatable("camcord.config.option." + key))
            .binding(defaultValue, getter, setter)
            .controller(BooleanControllerBuilder::create)
            .build();
    }

    private static Option<Float> floatOption(
        String key,
        float defaultValue,
        float min,
        float max,
        float step,
        Supplier<Float> getter,
        Consumer<Float> setter
    ) {
        return Option.<Float>createBuilder()
            .name(Component.translatable("camcord.config.option." + key))
            .binding(defaultValue, getter, setter)
            .controller(option -> FloatSliderControllerBuilder.create(option).range(min, max).step(step))
            .build();
    }

    public static final class Values {
        public boolean enabled;
        public boolean boarder;
        public boolean fisheyeEnabled;
        public boolean bokehEnabled;
        public float fisheyeZoom;
        public float fisheyeScale;
        public float fisheyePinch;
        public float nearPlane;
        public float farPlane;
        public float blurAmount;

        public Values(
            boolean enabled,
            boolean boarder,
            boolean fisheyeEnabled,
            boolean bokehEnabled,
            float fisheyeZoom,
            float fisheyeScale,
            float fisheyePinch,
            float nearPlane,
            float farPlane,
            float blurAmount
        ) {
            this.enabled = enabled;
            this.boarder = boarder;
            this.fisheyeEnabled = fisheyeEnabled;
            this.bokehEnabled = bokehEnabled;
            this.fisheyeZoom = fisheyeZoom;
            this.fisheyeScale = fisheyeScale;
            this.fisheyePinch = fisheyePinch;
            this.nearPlane = nearPlane;
            this.farPlane = farPlane;
            this.blurAmount = blurAmount;
        }
    }
}

