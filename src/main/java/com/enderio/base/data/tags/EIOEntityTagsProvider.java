package com.enderio.base.data.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import com.enderio.EnderIO;
import com.enderio.base.common.tag.EIOTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class EIOEntityTagsProvider extends FabricTagProvider.EntityTypeTagProvider {

    // Fabric datagen rejects two providers with the same name, and several modules add tags for one registry.
    @Override
    public String getName() {
        return "Tags: " + getClass().getName();
    }
    public EIOEntityTagsProvider(FabricDataOutput packOutput, CompletableFuture<HolderLookup.Provider> provider) {
        super(packOutput, provider);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        getOrCreateTagBuilder(EIOTags.EntityTypes.SOUL_VIAL_BLACKLIST).add(EntityType.WARDEN);
    }
}
