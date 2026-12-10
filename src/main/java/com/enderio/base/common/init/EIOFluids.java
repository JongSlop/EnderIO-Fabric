package com.enderio.base.common.init;

import com.enderio.core.data.model.FluidContainerModelBuilder;
import com.tterrag.registrate.fabric.SimpleFlowableFluid;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributeHandler;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import com.enderio.EnderIO;
import com.enderio.base.common.tag.EIOTags;
import com.tterrag.registrate.Registrate;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateItemModelProvider;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import io.github.fabricators_of_create.porting_lib.models.generators.item.ItemModelBuilder;

// TODO: Fluid behaviours and some cleaning. https://github.com/SleepyTrousers/EnderIO-Rewrite/issues/34

// TODO: Registrate tint color support, it was some reason omitted in my original PR

@SuppressWarnings("unused")
public class EIOFluids {
    private static final Registrate REGISTRATE = EnderIO.registrate();

    public static final FluidEntry<? extends SimpleFlowableFluid> NUTRIENT_DISTILLATION = fluid("nutrient_distillation")
        .fluidAttributes(() -> new Attributes(1500, 3000, 300, 0))
        .register();

    public static final FluidEntry<? extends SimpleFlowableFluid> DEW_OF_THE_VOID = fluid("dew_of_the_void")
        .fluidAttributes(() -> new Attributes(200, 1000, 175, 0))
        .lang("Fluid of the Void")
        .register();

    public static final FluidEntry<? extends SimpleFlowableFluid> VAPOR_OF_LEVITY = gasFluid("vapor_of_levity")
        .fluidAttributes(() -> new Attributes(-10, 100, 5, 0))
        .register();

    public static final FluidEntry<? extends SimpleFlowableFluid> HOOTCH = fluid("hootch")
        .fluidAttributes(() -> new Attributes(900, 1000, 300, 0))
        .register();

    public static final FluidEntry<? extends SimpleFlowableFluid> ROCKET_FUEL = fluid("rocket_fuel")
        .fluidAttributes(() -> new Attributes(900, 1000, 300, 0))
        .register();

    public static final FluidEntry<? extends SimpleFlowableFluid> FIRE_WATER = fluid("fire_water")
        .fluidAttributes(() -> new Attributes(900, 1000, 2000, 0))
        .register();

    public static final FluidEntry<? extends SimpleFlowableFluid> XP_JUICE = fluid("xp_juice")
        .fluidAttributes(() -> new Attributes(800, 1500, 300, 10))
        .lang("XP Juice")
        .tag(EIOTags.Fluids.EXPERIENCE)
        .register();

    public static final FluidEntry<? extends SimpleFlowableFluid> LIQUID_SUNSHINE = fluid("liquid_sunshine")
        .fluidAttributes(() -> new Attributes(200, 400, 300, 0))
        .register();

    public static final FluidEntry<? extends SimpleFlowableFluid> CLOUD_SEED = fluid("cloud_seed")
        .fluidAttributes(() -> new Attributes(500, 800, 300, 0))
        .register();

    public static final FluidEntry<? extends SimpleFlowableFluid> CLOUD_SEED_CONCENTRATED = fluid("cloud_seed_concentrated")
        .fluidAttributes(() -> new Attributes(1000, 1200, 300, 0))
        .register();

    private static FluidBuilder<? extends SimpleFlowableFluid, Registrate> fluid(String name) {
        return baseFluid(name)
            .bucket()
            .model(EIOFluids::bucketModel)
            .tab(EIOCreativeTabs.MAIN)
            .build();
    }

    private static FluidBuilder<? extends SimpleFlowableFluid, Registrate> gasFluid(String name) {
        return baseFluid(name)
            .bucket()
            .model((ctx, prov) -> bucketModel(ctx, prov).flipGas(true))
            .tab(EIOCreativeTabs.MAIN)
            .build();
    }

    private static FluidBuilder<? extends SimpleFlowableFluid, Registrate> baseFluid(String name) {
        var thing = REGISTRATE.fluid(name, EnderIO.loc("block/fluid_" + name + "_still"),
            EnderIO.loc("block/fluid_" + name + "_flowing"));
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            thing.renderType(() -> RenderType::translucent);
        }
        return thing.source(SimpleFlowableFluid.Source::new)
            .block()
            .build();
    }

    private static FluidContainerModelBuilder<ItemModelBuilder> bucketModel(DataGenContext<Item, BucketItem> ctx, RegistrateItemModelProvider prov) {
        // Porting Lib ships the forge:item/bucket parent and the fluid container loader.
        return prov
            .withExistingParent(ctx.getName(), new ResourceLocation("forge", "item/bucket"))
            .customLoader(FluidContainerModelBuilder::begin)
            .fluid(ctx.get().content);
    }

    /**
     * What Forge's FluidType properties described: density below zero means a gas.
     */
    private record Attributes(int density, int viscosity, int temperature, int lightLevel) implements FluidVariantAttributeHandler {
        @Override
        public int getLuminance(FluidVariant variant) {
            return lightLevel;
        }

        @Override
        public int getTemperature(FluidVariant variant) {
            return temperature;
        }

        @Override
        public int getViscosity(FluidVariant variant, @Nullable Level world) {
            return viscosity;
        }

        @Override
        public boolean isLighterThanAir(FluidVariant variant) {
            return density < 0;
        }
    }

    public static void register() {}
}
