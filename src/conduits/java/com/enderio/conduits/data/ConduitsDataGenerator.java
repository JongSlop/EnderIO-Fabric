package com.enderio.conduits.data;

import com.enderio.conduits.data.recipe.ConduitRecipes;
import com.enderio.conduits.data.recipe.RedstoneFilterRecipes;
import com.enderio.core.data.EnderIODataModule;
import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class ConduitsDataGenerator implements EnderIODataModule {
    @Override
    public void addProviders(FabricDataGenerator.Pack pack, ExistingFileHelper existingFileHelper) {
        pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new ConduitTagProvider(output, registries));
        pack.addProvider((FabricDataOutput output) -> new ConduitRecipes(output));
        pack.addProvider((FabricDataOutput output) -> new RedstoneFilterRecipes(output));
    }
}
