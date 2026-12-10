package com.enderio.machines.data;

import com.enderio.core.data.EnderIODataModule;
import com.enderio.machines.data.advancements.MachinesAdvancementGenerator;
import com.enderio.machines.data.recipes.AlloyRecipeProvider;
import com.enderio.machines.data.recipes.EnchanterRecipeProvider;
import com.enderio.machines.data.recipes.MachineRecipeProvider;
import com.enderio.machines.data.recipes.PaintingRecipeProvider;
import com.enderio.machines.data.recipes.SagMillRecipeProvider;
import com.enderio.machines.data.recipes.SlicingRecipeProvider;
import com.enderio.machines.data.recipes.SoulBindingRecipeProvider;
import com.enderio.machines.data.recipes.TankRecipeProvider;
import com.enderio.machines.data.souldata.SoulDataProvider;
import com.enderio.machines.data.tag.MachineEntityTypeTagsProvider;
import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class MachinesDataGenerator implements EnderIODataModule {
    @Override
    public void addProviders(FabricDataGenerator.Pack pack, ExistingFileHelper existingFileHelper) {
        pack.addProvider((FabricDataOutput output) -> new MachineRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new AlloyRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new EnchanterRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new SagMillRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new SlicingRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new SoulBindingRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new TankRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new PaintingRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new SoulDataProvider(output));
        pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new MachineEntityTypeTagsProvider(output, registries));
        pack.addProvider((FabricDataOutput output) -> new MachinesAdvancementGenerator(output));
    }
}
