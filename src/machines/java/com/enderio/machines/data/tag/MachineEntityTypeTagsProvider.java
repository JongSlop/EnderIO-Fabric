package com.enderio.machines.data.tag;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import com.enderio.EnderIO;
import com.enderio.machines.common.tag.MachineTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import io.github.fabricators_of_create.porting_lib.tags.Tags;

import java.util.concurrent.CompletableFuture;

public class MachineEntityTypeTagsProvider extends FabricTagProvider.EntityTypeTagProvider {

    // Fabric datagen rejects two providers with the same name, and several modules add tags for one registry.
    @Override
    public String getName() {
        return "Tags: " + getClass().getName();
    }

    public MachineEntityTypeTagsProvider(FabricDataOutput packOutput, CompletableFuture<HolderLookup.Provider> provider) {
        super(packOutput, provider);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        getOrCreateTagBuilder(MachineTags.EntityTypes.SPAWNER_BLACKLIST).addOptionalTag(Tags.EntityTypes.BOSSES).add(EntityType.WARDEN);
    }
}
