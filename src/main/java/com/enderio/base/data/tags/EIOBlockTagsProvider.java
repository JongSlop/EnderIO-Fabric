package com.enderio.base.data.tags;

import com.enderio.EnderIO;
import com.enderio.base.common.tag.EIOTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import io.github.fabricators_of_create.porting_lib.tags.Tags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class EIOBlockTagsProvider extends FabricTagProvider.BlockTagProvider {

    // Fabric datagen rejects two providers with the same name, and several modules add tags for one registry.
    @Override
    public String getName() {
        return "Tags: " + getClass().getName();
    }

    public EIOBlockTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        getOrCreateTagBuilder(Tags.Blocks.STORAGE_BLOCKS)
            .forceAddTag(EIOTags.Blocks.BLOCKS_CONDUCTIVE_ALLOY)
            .forceAddTag(EIOTags.Blocks.BLOCKS_COPPER_ALLOY)
            .forceAddTag(EIOTags.Blocks.BLOCKS_DARK_STEEL)
            .forceAddTag(EIOTags.Blocks.BLOCKS_END_STEEL)
            .forceAddTag(EIOTags.Blocks.BLOCKS_ENERGETIC_ALLOY)
            .forceAddTag(EIOTags.Blocks.BLOCKS_PULSATING_ALLOY)
            .forceAddTag(EIOTags.Blocks.BLOCKS_REDSTONE_ALLOY)
            .forceAddTag(EIOTags.Blocks.BLOCKS_SOULARIUM)
            .forceAddTag(EIOTags.Blocks.BLOCKS_VIBRANT_ALLOY);
    }
}
