package com.enderio.conduits.common.tag;

import net.minecraft.core.registries.Registries;
import com.enderio.EnderIO;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ConduitTags {

    public void init() {
        Items.init();
        Blocks.init();
    }

    public static class Items {

        private static void init() {}

        // ae2
        public static final TagKey<Item> COVERED_DENSE_CABLE = TagKey.create(Registries.ITEM, new ResourceLocation("ae2:covered_dense_cable"));
        public static final TagKey<Item> COVERED_CABLE = TagKey.create(Registries.ITEM, new ResourceLocation("ae2:covered_cable"));
        public static final TagKey<Item> GLASS_CABLE = TagKey.create(Registries.ITEM, new ResourceLocation("ae2:glass_cable"));
    }

    public static class Blocks {

        private static void init() {}

        public static final TagKey<Block> REDSTONE_CONNECTABLE = TagKey.create(Registries.BLOCK, EnderIO.loc("redstone_connectable"));
        public static final TagKey<Block> ENERGY_CABLE = TagKey.create(Registries.BLOCK, EnderIO.loc("energy_cable"));
        public static final TagKey<Block> RELOCATION_NOT_SUPPORTED = TagKey.create(Registries.BLOCK, new ResourceLocation("c", "relocation_not_supported"));
    }
}
