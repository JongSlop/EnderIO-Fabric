package com.enderio.core.data.model;

import com.google.gson.JsonObject;
import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;
import io.github.fabricators_of_create.porting_lib.models.generators.CustomLoaderBuilder;
import io.github.fabricators_of_create.porting_lib.models.generators.ModelBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;

/**
 * Model builder for Porting Lib's dynamic fluid container (bucket) model.
 */
public class FluidContainerModelBuilder<T extends ModelBuilder<T>> extends CustomLoaderBuilder<T> {
    private Fluid fluid;
    private boolean flipGas;

    public static <T extends ModelBuilder<T>> FluidContainerModelBuilder<T> begin(T parent, ExistingFileHelper existingFileHelper) {
        return new FluidContainerModelBuilder<>(parent, existingFileHelper);
    }

    protected FluidContainerModelBuilder(T parent, ExistingFileHelper existingFileHelper) {
        super(new ResourceLocation("porting_lib", "fluid_container"), parent, existingFileHelper);
    }

    public FluidContainerModelBuilder<T> fluid(Fluid fluid) {
        this.fluid = fluid;
        return this;
    }

    public FluidContainerModelBuilder<T> flipGas(boolean flipGas) {
        this.flipGas = flipGas;
        return this;
    }

    @Override
    public JsonObject toJson(JsonObject json) {
        json = super.toJson(json);
        json.addProperty("fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
        json.addProperty("flip_gas", flipGas);
        return json;
    }
}
