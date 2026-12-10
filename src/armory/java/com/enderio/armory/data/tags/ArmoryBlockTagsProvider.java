package com.enderio.armory.data.tags;

import com.enderio.EnderIO;
import com.enderio.armory.common.tag.ArmoryTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ArmoryBlockTagsProvider extends FabricTagProvider.BlockTagProvider {

    // Fabric datagen rejects two providers with the same name, and several modules add tags for one registry.
    @Override
    public String getName() {
        return "Tags: " + getClass().getName();
    }

    public ArmoryBlockTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        getOrCreateTagBuilder(ArmoryTags.Blocks.DARK_STEEL_EXPLODABLE_ALLOW_LIST);
        getOrCreateTagBuilder(ArmoryTags.Blocks.DARK_STEEL_EXPLODABLE_DENY_LIST);
    }
}
