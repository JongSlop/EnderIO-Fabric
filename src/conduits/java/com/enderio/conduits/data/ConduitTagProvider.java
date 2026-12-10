package com.enderio.conduits.data;

import com.enderio.EnderIO;
import com.enderio.conduits.common.init.ConduitBlocks;
import com.enderio.conduits.common.tag.ConduitTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ConduitTagProvider extends FabricTagProvider.BlockTagProvider {

    // Fabric datagen rejects two providers with the same name, and several modules add tags for one registry.
    @Override
    public String getName() {
        return "Tags: " + getClass().getName();
    }
    public ConduitTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        getOrCreateTagBuilder(ConduitTags.Blocks.REDSTONE_CONNECTABLE)
            .add(Blocks.PISTON, Blocks.STICKY_PISTON, Blocks.REDSTONE_LAMP, Blocks.NOTE_BLOCK, Blocks.DISPENSER, Blocks.DROPPER, Blocks.POWERED_RAIL, Blocks.ACTIVATOR_RAIL, Blocks.MOVING_PISTON)
            .addTags(BlockTags.DOORS, BlockTags.TRAPDOORS, BlockTags.REDSTONE_ORES);
        getOrCreateTagBuilder(ConduitTags.Blocks.ENERGY_CABLE)
            .addOptional(new ResourceLocation("mekanism", "basic_universal_cable"))
            .addOptional(new ResourceLocation("mekanism", "advanced_universal_cable"))
            .addOptional(new ResourceLocation("mekanism", "elite_universal_cable"))
            .addOptional(new ResourceLocation("mekanism", "ultimate_universal_cable"))
            .addOptional(new ResourceLocation("pipez", "energy_pipe"))
            .addOptional(new ResourceLocation("pipez", "universal_pipe"))
            .addOptional(new ResourceLocation("techreborn", "copper_cable"))
            .addOptional(new ResourceLocation("techreborn", "tin_cable"))
            .addOptional(new ResourceLocation("techreborn", "gold_cable"))
            .addOptional(new ResourceLocation("techreborn", "hv_cable"))
            .addOptional(new ResourceLocation("techreborn", "glassfiber_cable"))
            .addOptional(new ResourceLocation("techreborn", "insulated_copper_cable"))
            .addOptional(new ResourceLocation("techreborn", "insulated_gold_cable"))
            .addOptional(new ResourceLocation("techreborn", "insulated_hv_cable"))
            .addOptional(new ResourceLocation("techreborn", "superconductor_cable"));

        getOrCreateTagBuilder(ConduitTags.Blocks.RELOCATION_NOT_SUPPORTED).add(ConduitBlocks.CONDUIT.get());
    }
}
