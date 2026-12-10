package com.enderio.base.common.handler;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import io.github.fabricators_of_create.porting_lib.event.common.RecipesUpdatedCallback;
import io.github.fabricators_of_create.porting_lib.event.common.BlockEvents;
import com.enderio.EnderIO;
import com.enderio.base.common.config.BaseConfig;
import com.enderio.base.common.init.EIORecipes;
import com.enderio.base.common.recipe.FireCraftingRecipe;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@SuppressWarnings("unused")
public class FireCraftingHandler {
    private static final Random RANDOM = new Random();
    private static final ConcurrentMap<FireIndex, Long> FIRE_TRACKER = new ConcurrentHashMap<>();

    private static List<FireCraftingRecipe> cachedRecipes;
    private static boolean recipesCached = false;

    private record FireIndex(BlockPos pos, ResourceKey<Level> dimension) {}

    // Client only: RecipesUpdatedCallback cannot load on a dedicated server.
    public static void registerClient() {
        RecipesUpdatedCallback.EVENT.register(manager -> recipesCached = false);
    }

    public static void register() {
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> recipesCached = false);
        BlockEvents.NEIGHBORS_NOTIFY.register(FireCraftingHandler::on);
        ServerTickEvents.END_WORLD_TICK.register(FireCraftingHandler::onWorldTick);
    }

    public static void on(BlockEvents.NeighborNotifyEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            // Finish early if we're not tracking any fires and this is a fire removal.
            boolean isFire = event.getState().getBlock() instanceof FireBlock;
            if (FIRE_TRACKER.isEmpty() && !isFire) {
                return;
            }

            // Grab useful fields.
            BlockPos pos = event.getPos();
            FireIndex fireIndex = new FireIndex(pos, level.dimension());
            long gameTime = level.getGameTime();

            Block baseBlock = level.getBlockState(pos.below()).getBlock();

            // Cache recipes
            if (!recipesCached) {
                cachedRecipes = level.getRecipeManager().getAllRecipesFor(EIORecipes.FIRE_CRAFTING.type().get());
                recipesCached = false;
            }

            // Search for this recipe.
            FireCraftingRecipe matchingRecipe = null;
            for (FireCraftingRecipe recipe : cachedRecipes) {
                if (recipe.isBaseValid(baseBlock) && recipe.isDimensionValid(level.dimension())) {
                    matchingRecipe = recipe;
                    break;
                }
            }

            if (matchingRecipe == null) {
                return;
            }

            if (isFire) {
                // If we're tracking lots of fire, look at culling the herd.
                if (FIRE_TRACKER.size() > 100) {
                    FIRE_TRACKER.values().removeIf(age -> age < gameTime || FIRE_TRACKER.size() > 500);
                }

                // Add to the tracker.
                FIRE_TRACKER.putIfAbsent(fireIndex, gameTime + BaseConfig.COMMON.INFINITY.FIRE_MIN_AGE.get());
            } else if (FIRE_TRACKER.containsKey(fireIndex)) {
                if (level.getBlockState(pos).isAir() && gameTime > FIRE_TRACKER.get(fireIndex)) {
                    spawnInfinityDrops(level, pos, matchingRecipe.getLootTable(), matchingRecipe.getMaxItemDrops());
                }
                FIRE_TRACKER.remove(fireIndex);
            }
        }
    }

    public static void spawnInfinityDrops(ServerLevel level, BlockPos pos, ResourceLocation lootTable, int maxItemDrops) {
        LootParams lootparams = (new LootParams.Builder(level)).withParameter(LootContextParams.ORIGIN, pos.getCenter()).create(LootContextParamSets.COMMAND);

        LootTable table = level.getServer().getLootData().getElement(LootDataType.TABLE, lootTable);

        if (table != null && table != LootTable.EMPTY) {
            ObjectArrayList<ItemStack> randomItems = table.getRandomItems(lootparams);
            for (int i = 0; i < randomItems.size(); i++) {
                if (i >= maxItemDrops) {
                    break;
                }

                ItemStack item = randomItems.get(i);

                // Get random offset
                double x = RANDOM.nextFloat() * 0.5f + 0.25f;
                double y = RANDOM.nextFloat() * 0.5f + 0.25f;
                double z = RANDOM.nextFloat() * 0.5f + 0.25f;
                ItemEntity itemEntity = new ItemEntity(level, pos.getX() + x, pos.getY() + y, pos.getZ() + z, item);
                itemEntity.setDefaultPickUpDelay();

                // Make it survive the fire for a bit
                itemEntity.hurt(itemEntity.damageSources().inFire(), -100);

                // Actually set it on fire
                itemEntity.setRemainingFireTicks(10);
                level.addFreshEntity(itemEntity);

                // Play explosion sound
                level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.BLOCKS, 1.0f, RANDOM.nextFloat() * 0.4f + 0.8f);
            }
        }
    }

    // Support worlds where firetick is disabled:
    public static void onWorldTick(ServerLevel level) {
        if (!FIRE_TRACKER.isEmpty() && !level.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) {
            // Create a list of positions that need to be turned to air. Fixes issues with the fire tracker being modified while we iterate
            List<BlockPos> blocksToClear = new ArrayList<>();

            // Search for any fires that are due to spawn drops.
            long gameTime = level.getGameTime();
            for (Map.Entry<FireIndex, Long> fire : FIRE_TRACKER.entrySet()) {
                if (!fire.getKey().dimension().equals(level.dimension())) {
                    continue;
                }

                BlockPos pos = fire.getKey().pos();
                if (gameTime > fire.getValue()) {
                    if (level.getBlockState(pos).getBlock() instanceof FireBlock) {
                        blocksToClear.add(pos);
                    } else {
                        FIRE_TRACKER.remove(fire.getKey());
                    }
                }
            }

            // Turn them to air to trigger the usual event.
            for (BlockPos pos : blocksToClear) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }
}
