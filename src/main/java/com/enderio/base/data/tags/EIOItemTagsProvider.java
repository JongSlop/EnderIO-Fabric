package com.enderio.base.data.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import com.enderio.EnderIO;
import com.enderio.base.common.tag.EIOTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import io.github.fabricators_of_create.porting_lib.tags.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class EIOItemTagsProvider extends FabricTagProvider.ItemTagProvider {

    // Fabric datagen rejects two providers with the same name, and several modules add tags for one registry.
    @Override
    public String getName() {
        return "Tags: " + getClass().getName();
    }

    public EIOItemTagsProvider(FabricDataOutput pPackOutput, CompletableFuture<HolderLookup.Provider> pProvider, @Nullable FabricTagProvider.BlockTagProvider blockTags) {
        super(pPackOutput, pProvider, blockTags);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        addVanillaToCommonTags();

        //copy(EIOTags.Blocks.CLEAR_GLASS, EIOTags.Items.CLEAR_GLASS);
        //copy(EIOTags.Blocks.FUSED_QUARTZ, EIOTags.Items.FUSED_QUARTZ);

        tag(Tags.Items.DUSTS)
            .forceAddTag(EIOTags.Items.DUSTS_COAL)
            .forceAddTag(EIOTags.Items.DUSTS_LAPIS)
            .forceAddTag(EIOTags.Items.DUSTS_QUARTZ)
            .forceAddTag(EIOTags.Items.DUSTS_IRON)
            .forceAddTag(EIOTags.Items.DUSTS_GOLD)
            .forceAddTag(EIOTags.Items.DUSTS_COPPER)
            .forceAddTag(EIOTags.Items.DUSTS_TIN)
            .forceAddTag(EIOTags.Items.DUSTS_ENDER)
            .forceAddTag(EIOTags.Items.DUSTS_OBSIDIAN)
            .forceAddTag(EIOTags.Items.DUSTS_COBALT)
            .forceAddTag(EIOTags.Items.DUSTS_GRAINS_OF_INFINITY)
            .forceAddTag(EIOTags.Items.DUSTS_GRAINS_OF_PRESCIENCE)
            .forceAddTag(EIOTags.Items.DUSTS_GRAINS_OF_VIBRANCY)
            .forceAddTag(EIOTags.Items.DUSTS_GRAINS_OF_PIZEALLITY)
            .forceAddTag(EIOTags.Items.DUSTS_GRAINS_OF_THE_END);

        tag(Tags.Items.INGOTS)
            .forceAddTag(EIOTags.Items.INGOTS_CONDUCTIVE_ALLOY)
            .forceAddTag(EIOTags.Items.INGOTS_COPPER_ALLOY)
            .forceAddTag(EIOTags.Items.INGOTS_DARK_STEEL)
            .forceAddTag(EIOTags.Items.INGOTS_END_STEEL)
            .forceAddTag(EIOTags.Items.INGOTS_ENERGETIC_ALLOY)
            .forceAddTag(EIOTags.Items.INGOTS_PULSATING_ALLOY)
            .forceAddTag(EIOTags.Items.INGOTS_REDSTONE_ALLOY)
            .forceAddTag(EIOTags.Items.INGOTS_SOULARIUM)
            .forceAddTag(EIOTags.Items.INGOTS_VIBRANT_ALLOY);

        tag(Tags.Items.NUGGETS)
            .forceAddTag(EIOTags.Items.NUGGETS_CONDUCTIVE_ALLOY)
            .forceAddTag(EIOTags.Items.NUGGETS_COPPER_ALLOY)
            .forceAddTag(EIOTags.Items.NUGGETS_DARK_STEEL)
            .forceAddTag(EIOTags.Items.NUGGETS_END_STEEL)
            .forceAddTag(EIOTags.Items.NUGGETS_ENERGETIC_ALLOY)
            .forceAddTag(EIOTags.Items.NUGGETS_PULSATING_ALLOY)
            .forceAddTag(EIOTags.Items.NUGGETS_REDSTONE_ALLOY)
            .forceAddTag(EIOTags.Items.NUGGETS_SOULARIUM)
            .forceAddTag(EIOTags.Items.NUGGETS_VIBRANT_ALLOY);

        tag(Tags.Items.STORAGE_BLOCKS)
            .forceAddTag(EIOTags.Items.BLOCKS_CONDUCTIVE_ALLOY)
            .forceAddTag(EIOTags.Items.BLOCKS_COPPER_ALLOY)
            .forceAddTag(EIOTags.Items.BLOCKS_DARK_STEEL)
            .forceAddTag(EIOTags.Items.BLOCKS_END_STEEL)
            .forceAddTag(EIOTags.Items.BLOCKS_ENERGETIC_ALLOY)
            .forceAddTag(EIOTags.Items.BLOCKS_PULSATING_ALLOY)
            .forceAddTag(EIOTags.Items.BLOCKS_REDSTONE_ALLOY)
            .forceAddTag(EIOTags.Items.BLOCKS_SOULARIUM)
            .forceAddTag(EIOTags.Items.BLOCKS_VIBRANT_ALLOY);

        tag(Tags.Items.GEMS)
            .forceAddTag(EIOTags.Items.GEMS_PULSATING_CRYSTAL)
            .forceAddTag(EIOTags.Items.GEMS_VIBRANT_CRYSTAL)
            .forceAddTag(EIOTags.Items.GEMS_ENDER_CRYSTAL)
            .forceAddTag(EIOTags.Items.GEMS_ENTICING_CRYSTAL)
            .forceAddTag(EIOTags.Items.GEMS_WEATHER_CRYSTAL)
            .forceAddTag(EIOTags.Items.GEMS_PRESCIENT_CRYSTAL);

        tag(EIOTags.Items.GEARS)
            .forceAddTag(EIOTags.Items.GEARS_WOOD)
            .forceAddTag(EIOTags.Items.GEARS_STONE)
            .forceAddTag(EIOTags.Items.GEARS_IRON)
            .forceAddTag(EIOTags.Items.GEARS_VIBRANT)
            .forceAddTag(EIOTags.Items.GEARS_ENERGIZED)
            .forceAddTag(EIOTags.Items.GEARS_DARK_STEEL);

        tag(EIOTags.Items.INSULATION_METAL).forceAddTag(EIOTags.Items.DUSTS_IRON).forceAddTag(EIOTags.Items.DUSTS_TIN);
    }

    /**
     * On Forge, Forge itself filled these tags with vanilla items. Fabric API 1.20.1 (Convention Tags v1) leaves most of them
     * empty, so EnderIO's recipes would match nothing without other mods. Entries merge with other mods' (replace: false).
     */
    private void addVanillaToCommonTags() {
        common("amethyst", Items.AMETHYST_SHARD);
        common("amethyst_blocks", Items.AMETHYST_BLOCK);
        common("blaze_rods", Items.BLAZE_ROD);
        common("bones", Items.BONE);
        common("cobblestone", Items.COBBLESTONE, Items.COBBLED_DEEPSLATE, Items.MOSSY_COBBLESTONE);
        common("colorless_glass", Items.GLASS, Items.TINTED_GLASS);
        common("end_stones", Items.END_STONE);
        common("ender_pearls", Items.ENDER_PEARL);
        common("feathers", Items.FEATHER);
        common("glowstone_dusts", Items.GLOWSTONE_DUST);
        common("gold_nuggets", Items.GOLD_NUGGET);
        common("gravel", Items.GRAVEL);
        common("heads", Items.SKELETON_SKULL, Items.WITHER_SKELETON_SKULL, Items.ZOMBIE_HEAD, Items.CREEPER_HEAD, Items.DRAGON_HEAD,
            Items.PIGLIN_HEAD, Items.PLAYER_HEAD);
        common("iron_blocks", Items.IRON_BLOCK);
        common("iron_nuggets", Items.IRON_NUGGET);
        common("leather", Items.LEATHER);
        common("nether_brick_ingots", Items.NETHER_BRICK);
        common("netherrack", Items.NETHERRACK);
        common("obsidian", Items.OBSIDIAN);
        common("prismarine", Items.PRISMARINE_CRYSTALS);
        common("prismarine_dusts", Items.PRISMARINE_SHARD);
        common("quartz_blocks", Items.QUARTZ_BLOCK);
        common("redstone_blocks", Items.REDSTONE_BLOCK);
        common("sand", Items.SAND, Items.RED_SAND);
        common("sandstone", Items.SANDSTONE, Items.CUT_SANDSTONE, Items.CHISELED_SANDSTONE, Items.SMOOTH_SANDSTONE,
            Items.RED_SANDSTONE, Items.CUT_RED_SANDSTONE, Items.CHISELED_RED_SANDSTONE, Items.SMOOTH_RED_SANDSTONE);
        common("slimeballs", Items.SLIME_BALL);
        common("stone", Items.STONE, Items.ANDESITE, Items.DIORITE, Items.GRANITE, Items.DEEPSLATE, Items.TUFF);
        common("string", Items.STRING);
        common("wheat_crops", Items.WHEAT);
        common("wheat_seeds", Items.WHEAT_SEEDS);
        common("wooden_rods", Items.STICK);

        commonFromVanilla("coal_ores", ItemTags.COAL_ORES);
        commonFromVanilla("copper_ores", ItemTags.COPPER_ORES);
        commonFromVanilla("diamond_ores", ItemTags.DIAMOND_ORES);
        commonFromVanilla("emerald_ores", ItemTags.EMERALD_ORES);
        commonFromVanilla("gold_ores", ItemTags.GOLD_ORES);
        commonFromVanilla("iron_ores", ItemTags.IRON_ORES);
        commonFromVanilla("lapis_ores", ItemTags.LAPIS_ORES);
        commonFromVanilla("redstone_ores", ItemTags.REDSTONE_ORES);
    }

    private static TagKey<Item> c(String path) {
        return TagKey.create(Registries.ITEM, new ResourceLocation("c", path));
    }

    private void common(String path, Item... items) {
        getOrCreateTagBuilder(c(path)).add(items);
    }

    private void commonFromVanilla(String path, TagKey<Item> vanilla) {
        getOrCreateTagBuilder(c(path)).forceAddTag(vanilla); // vanilla tags always exist; datagen just cannot see them
    }
}
