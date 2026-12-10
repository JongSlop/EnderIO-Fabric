package com.enderio;

import com.enderio.base.data.advancement.EIOAdvancementGenerator;
import com.enderio.base.data.lang.TagTranslations;
import com.enderio.base.data.loot.ChestLootProvider;
import com.tterrag.registrate.providers.ProviderType;
import com.enderio.base.data.loot.EIOLootModifiersProvider;
import com.enderio.base.data.loot.FireCraftingLootProvider;
import com.enderio.base.data.recipe.BlockRecipeProvider;
import com.enderio.base.data.recipe.FilterRecipeProvider;
import com.enderio.base.data.recipe.FireCraftingRecipeProvider;
import com.enderio.base.data.recipe.GlassRecipeProvider;
import com.enderio.base.data.recipe.GrindingBallRecipeProvider;
import com.enderio.base.data.recipe.ItemRecipeProvider;
import com.enderio.base.data.recipe.MaterialRecipeProvider;
import com.enderio.base.data.tags.EIOBlockTagsProvider;
import com.enderio.base.data.tags.EIOEntityTagsProvider;
import com.enderio.base.data.tags.EIOFluidTagsProvider;
import com.enderio.base.data.tags.EIOItemTagsProvider;
import com.enderio.core.data.EnderIODataModule;
import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.Collections;
import java.util.List;

public class EnderIODataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        ExistingFileHelper existingFileHelper = ExistingFileHelper.withResourcesFromArg();
        FabricDataGenerator.Pack pack = generator.createPack();

        // Recipe viewers show tag names; generated from the tag ids.
        EnderIO.registrate().addDataGenerator(ProviderType.LANG, TagTranslations::add);

        // Blockstates, models, lang and loot for everything declared through Registrate (all modules).
        EnderIO.registrate().setupDatagen(pack, existingFileHelper);

        pack.addProvider((FabricDataOutput output) -> new MaterialRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new BlockRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new ItemRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new GrindingBallRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new GlassRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new FireCraftingRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new FilterRecipeProvider(output));
        pack.addProvider((FabricDataOutput output) -> new EIOLootModifiersProvider(output));

        EIOBlockTagsProvider blockTags = pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new EIOBlockTagsProvider(output, registries));
        pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new EIOItemTagsProvider(output, registries, blockTags));
        pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new EIOFluidTagsProvider(output, registries));
        pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new EIOEntityTagsProvider(output, registries));
        pack.addProvider((FabricDataOutput output) -> new EIOAdvancementGenerator(output));
        pack.addProvider((FabricDataOutput output) -> new LootTableProvider(output, Collections.emptySet(),
            List.of(new LootTableProvider.SubProviderEntry(FireCraftingLootProvider::new, LootContextParamSets.EMPTY),
                new LootTableProvider.SubProviderEntry(ChestLootProvider::new, LootContextParamSets.CHEST))));

        for (EnderIODataModule module : FabricLoader.getInstance().getEntrypoints(EnderIODataModule.ENTRYPOINT, EnderIODataModule.class)) {
            module.addProviders(pack, existingFileHelper);
        }
    }
}
