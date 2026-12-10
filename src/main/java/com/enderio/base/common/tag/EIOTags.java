package com.enderio.base.common.tag;

import com.enderio.EnderIO;
import com.enderio.base.common.block.glass.GlassCollisionPredicate;
import com.enderio.base.common.block.glass.GlassIdentifier;
import com.enderio.base.common.block.glass.GlassLighting;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

import java.util.HashMap;
import java.util.Map;

public class EIOTags {

    public static void register() {
        Items.init();
        Blocks.init();
        Fluids.init();
        EntityTypes.init();
    }

    public static class Items {

        private static void init() {}
    
        public static final TagKey<Item> WRENCH = TagKey.create(Registries.ITEM, new ResourceLocation("c", "wrenches"));
        public static final TagKey<Item> GLIDER = TagKey.create(Registries.ITEM, EnderIO.loc("tools/glider"));

        public static final TagKey<Item> DUSTS_LAPIS = TagKey.create(Registries.ITEM, new ResourceLocation("c", "lapis_dusts"));
        public static final TagKey<Item> DUSTS_COAL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "coal_dusts"));
        public static final TagKey<Item> DUSTS_IRON = TagKey.create(Registries.ITEM, new ResourceLocation("c", "iron_dusts"));
        public static final TagKey<Item> DUSTS_GOLD = TagKey.create(Registries.ITEM, new ResourceLocation("c", "gold_dusts"));
        public static final TagKey<Item> DUSTS_COPPER = TagKey.create(Registries.ITEM, new ResourceLocation("c", "copper_dusts"));
        public static final TagKey<Item> DUSTS_TIN = TagKey.create(Registries.ITEM, new ResourceLocation("c", "tin_dusts"));
        public static final TagKey<Item> DUSTS_ENDER = TagKey.create(Registries.ITEM, new ResourceLocation("c", "ender_pearl_dusts"));
        public static final TagKey<Item> DUSTS_OBSIDIAN = TagKey.create(Registries.ITEM, new ResourceLocation("c", "obsidian_dusts"));
        public static final TagKey<Item> DUSTS_COBALT = TagKey.create(Registries.ITEM, new ResourceLocation("c", "cobalt_dusts"));
        public static final TagKey<Item> DUSTS_QUARTZ = TagKey.create(Registries.ITEM, new ResourceLocation("c", "quartz_dusts"));
        public static final TagKey<Item> DUSTS_SULFUR = TagKey.create(Registries.ITEM, new ResourceLocation("c", "sulfur_dusts"));

        public static final TagKey<Item> DUSTS_GRAINS_OF_INFINITY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "grains_of_infinity_dusts"));
        public static final TagKey<Item> DUSTS_GRAINS_OF_PRESCIENCE = TagKey.create(Registries.ITEM, new ResourceLocation("c", "grains_of_prescience_dusts"));
        public static final TagKey<Item> DUSTS_GRAINS_OF_VIBRANCY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "grains_of_vibrancy_dusts"));
        public static final TagKey<Item> DUSTS_GRAINS_OF_PIZEALLITY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "grains_of_pizeallity_dusts"));
        public static final TagKey<Item> DUSTS_GRAINS_OF_THE_END = TagKey.create(Registries.ITEM, new ResourceLocation("c", "grains_of_the_end_dusts"));

        public static final TagKey<Item> GEMS_PULSATING_CRYSTAL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "pulsating_crystal_gems"));
        public static final TagKey<Item> GEMS_VIBRANT_CRYSTAL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "vibrant_crystal_gems"));
        public static final TagKey<Item> GEMS_ENDER_CRYSTAL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "ender_crystal_gems"));
        public static final TagKey<Item> GEMS_ENTICING_CRYSTAL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "enticing_crystal_gems"));
        public static final TagKey<Item> GEMS_WEATHER_CRYSTAL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "weather_crystal_gems"));
        public static final TagKey<Item> GEMS_PRESCIENT_CRYSTAL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "prescient_crystal_gems"));

        public static final TagKey<Item> INGOTS_CONDUCTIVE_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "conductive_alloy_ingots"));
        public static final TagKey<Item> INGOTS_COPPER_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "copper_alloy_ingots"));
        public static final TagKey<Item> INGOTS_DARK_STEEL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "dark_steel_ingots"));
        public static final TagKey<Item> INGOTS_END_STEEL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "end_steel_ingots"));
        public static final TagKey<Item> INGOTS_ENERGETIC_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "energetic_alloy_ingots"));
        public static final TagKey<Item> INGOTS_PULSATING_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "pulsating_alloy_ingots"));
        public static final TagKey<Item> INGOTS_REDSTONE_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "redstone_alloy_ingots"));
        public static final TagKey<Item> INGOTS_SOULARIUM = TagKey.create(Registries.ITEM, new ResourceLocation("c", "soularium_ingots"));
        public static final TagKey<Item> INGOTS_VIBRANT_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "vibrant_alloy_ingots"));

        public static final TagKey<Item> NUGGETS_CONDUCTIVE_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "conductive_alloy_nuggets"));
        public static final TagKey<Item> NUGGETS_COPPER_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "copper_alloy_nuggets"));
        public static final TagKey<Item> NUGGETS_DARK_STEEL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "dark_steel_nuggets"));
        public static final TagKey<Item> NUGGETS_END_STEEL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "end_steel_nuggets"));
        public static final TagKey<Item> NUGGETS_ENERGETIC_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "energetic_alloy_nuggets"));
        public static final TagKey<Item> NUGGETS_PULSATING_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "pulsating_alloy_nuggets"));
        public static final TagKey<Item> NUGGETS_REDSTONE_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "redstone_alloy_nuggets"));
        public static final TagKey<Item> NUGGETS_SOULARIUM = TagKey.create(Registries.ITEM, new ResourceLocation("c", "soularium_nuggets"));
        public static final TagKey<Item> NUGGETS_VIBRANT_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "vibrant_alloy_nuggets"));

        public static final TagKey<Item> INSULATION_METAL = TagKey.create(Registries.ITEM, EnderIO.loc("insulation_metals"));
        
        public static final TagKey<Item> SILICON = TagKey.create(Registries.ITEM, new ResourceLocation("c", "silicon"));
        public static final TagKey<Item> GEARS = TagKey.create(Registries.ITEM, new ResourceLocation("c", "gears"));
        public static final TagKey<Item> GEARS_WOOD = TagKey.create(Registries.ITEM, new ResourceLocation("c", "wood_gears"));
        public static final TagKey<Item> GEARS_STONE = TagKey.create(Registries.ITEM, new ResourceLocation("c", "stone_gears"));
        public static final TagKey<Item> GEARS_IRON = TagKey.create(Registries.ITEM, new ResourceLocation("c", "iron_gears"));
        public static final TagKey<Item> GEARS_ENERGIZED = TagKey.create(Registries.ITEM, new ResourceLocation("c", "energized_gears"));
        public static final TagKey<Item> GEARS_VIBRANT = TagKey.create(Registries.ITEM, new ResourceLocation("c", "vibrant_gears"));
        public static final TagKey<Item> GEARS_DARK_STEEL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "dark_steel_gears"));

        public static final TagKey<Item> FUSED_QUARTZ = TagKey.create(Registries.ITEM, EnderIO.loc("fused_quartz"));
        public static final TagKey<Item> ENLIGHTENED_FUSED_QUARTZ = TagKey.create(Registries.ITEM, EnderIO.loc("enlighted_fused_quartz"));
        public static final TagKey<Item> DARK_FUSED_QUARTZ = TagKey.create(Registries.ITEM, EnderIO.loc("dark_fused_quartz"));
        public static final TagKey<Item> CLEAR_GLASS = TagKey.create(Registries.ITEM, EnderIO.loc("clear_glass"));

        public static final TagKey<Item> BROKEN_SPAWNER_BLACKLIST = TagKey.create(Registries.ITEM, EnderIO.loc("blacklists/broken_spawner"));
        public static final TagKey<Item> ELECTROMAGNET_BLACKLIST = TagKey.create(Registries.ITEM, EnderIO.loc("blacklists/electromagnet"));

        public static final TagKey<Item> BLOCKS_CONDUCTIVE_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "conductive_alloy_blocks"));
        public static final TagKey<Item> BLOCKS_COPPER_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "copper_alloy_blocks"));
        public static final TagKey<Item> BLOCKS_DARK_STEEL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "dark_steel_blocks"));
        public static final TagKey<Item> BLOCKS_END_STEEL = TagKey.create(Registries.ITEM, new ResourceLocation("c", "end_steel_blocks"));
        public static final TagKey<Item> BLOCKS_ENERGETIC_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "energetic_alloy_blocks"));
        public static final TagKey<Item> BLOCKS_PULSATING_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "pulsating_alloy_blocks"));
        public static final TagKey<Item> BLOCKS_REDSTONE_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "redstone_alloy_blocks"));
        public static final TagKey<Item> BLOCKS_SOULARIUM = TagKey.create(Registries.ITEM, new ResourceLocation("c", "soularium_blocks"));
        public static final TagKey<Item> BLOCKS_VIBRANT_ALLOY = TagKey.create(Registries.ITEM, new ResourceLocation("c", "vibrant_alloy_blocks"));

        public static final Map<GlassIdentifier, TagKey<Item>> GLASS_TAGS = createGlassTags();

        public static Map<GlassIdentifier, TagKey<Item>> createGlassTags() {
            Map<GlassIdentifier, TagKey<Item>> map = new HashMap<>();
            for (GlassLighting lighting: GlassLighting.values()) {
                for (GlassCollisionPredicate collisionPredicate: GlassCollisionPredicate.values()) {
                    for (Boolean isFused: new boolean[]{false, true}) {
                        GlassIdentifier identifier = new GlassIdentifier(lighting, collisionPredicate, isFused);
                        map.put(identifier, TagKey.create(Registries.ITEM, EnderIO.loc(identifier.glassName())));
                    }
                }
            }
            return map;
        }
    }

    public static class Blocks {

        private static void init() {}

        public static final TagKey<Block> FUSED_QUARTZ = TagKey.create(Registries.BLOCK, EnderIO.loc("fused_quartz"));
        public static final TagKey<Block> CLEAR_GLASS = TagKey.create(Registries.BLOCK, EnderIO.loc("clear_glass"));
        public static final TagKey<Block> BLOCKS_CONDUCTIVE_ALLOY = TagKey.create(Registries.BLOCK, new ResourceLocation("c", "conductive_alloy_blocks"));
        public static final TagKey<Block> BLOCKS_COPPER_ALLOY = TagKey.create(Registries.BLOCK, new ResourceLocation("c", "copper_alloy_blocks"));
        public static final TagKey<Block> BLOCKS_DARK_STEEL = TagKey.create(Registries.BLOCK, new ResourceLocation("c", "dark_steel_blocks"));
        public static final TagKey<Block> BLOCKS_END_STEEL = TagKey.create(Registries.BLOCK, new ResourceLocation("c", "end_steel_blocks"));
        public static final TagKey<Block> BLOCKS_ENERGETIC_ALLOY = TagKey.create(Registries.BLOCK, new ResourceLocation("c", "energetic_alloy_blocks"));
        public static final TagKey<Block> BLOCKS_PULSATING_ALLOY = TagKey.create(Registries.BLOCK, new ResourceLocation("c", "pulsating_alloy_blocks"));
        public static final TagKey<Block> BLOCKS_REDSTONE_ALLOY = TagKey.create(Registries.BLOCK, new ResourceLocation("c", "redstone_alloy_blocks"));
        public static final TagKey<Block> BLOCKS_SOULARIUM = TagKey.create(Registries.BLOCK, new ResourceLocation("c", "soularium_blocks"));
        public static final TagKey<Block> BLOCKS_VIBRANT_ALLOY = TagKey.create(Registries.BLOCK, new ResourceLocation("c", "vibrant_alloy_blocks"));

    }
    
    public static class Fluids {
        private static void init() {}

        public static final TagKey<Fluid> COLD_FIRE_IGNITER_FUEL = TagKey.create(Registries.FLUID, EnderIO.loc("fluid_fuel/cold_fire_igniter"));
        public static final TagKey<Fluid> STAFF_OF_LEVITY_FUEL = TagKey.create(Registries.FLUID, EnderIO.loc("fluid_fuel/staff_of_levity"));
        public static final TagKey<Fluid> EXPERIENCE = TagKey.create(Registries.FLUID, new ResourceLocation("c", "experience"));
    }

    public static class EntityTypes {
        private static void init() {}

        public static TagKey<EntityType<?>> SOUL_VIAL_BLACKLIST = create("soul_vial_blacklist");

        private static TagKey<EntityType<?>> create(String pName) {
            return TagKey.create(Registries.ENTITY_TYPE, EnderIO.loc(pName));
        }

    }
}
