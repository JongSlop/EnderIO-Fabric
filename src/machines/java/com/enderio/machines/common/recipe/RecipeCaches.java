package com.enderio.machines.common.recipe;

import net.minecraft.world.item.crafting.RecipeManager;
import io.github.fabricators_of_create.porting_lib.event.common.RecipesUpdatedCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import com.enderio.machines.common.blockentity.AlloySmelterMode;
import com.enderio.machines.common.init.MachineRecipes;
import com.enderio.machines.common.utility.RecipeInputCache;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import com.enderio.core.common.transfer.RecipeWrapper;


public class RecipeCaches {
    public static final RecipeInputCache<AlloySmeltingRecipe.ContainerWrapper, AlloySmeltingRecipe> ALL_ALLOY_SMELTING
        = new RecipeInputCache<>(MachineRecipes.ALLOY_SMELTING.type());

    public static final RecipeInputCache<AlloySmeltingRecipe.ContainerWrapper, AlloySmeltingRecipe> ALLOY_SMELTING_ONLY_ALLOY
        = new RecipeInputCache<>(MachineRecipes.ALLOY_SMELTING.type(), recipe -> !recipe.isSmelting());

    public static final RecipeInputCache<AlloySmeltingRecipe.ContainerWrapper, AlloySmeltingRecipe> ALLOY_SMELTING_ONLY_SMELTING
        = new RecipeInputCache<>(MachineRecipes.ALLOY_SMELTING.type(), AlloySmeltingRecipe::isSmelting);

    public static final RecipeInputCache<Container, SmeltingRecipe> SMELTING
        = new RecipeInputCache<>(() -> RecipeType.SMELTING);

    public static final RecipeInputCache<RecipeWrapper, PaintingRecipe> PAINTING
        = new RecipeInputCache<>(MachineRecipes.PAINTING.type());

    public static final RecipeInputCache<SagMillingRecipe.Container, SagMillingRecipe> SAG_MILLING
        = new RecipeInputCache<>(MachineRecipes.SAG_MILLING.type());

    public static final RecipeInputCache<SoulBindingRecipe.Container, SoulBindingRecipe> SOUL_BINDING
        = new RecipeInputCache<>(MachineRecipes.SOUL_BINDING.type());

    public static RecipeInputCache<AlloySmeltingRecipe.ContainerWrapper, AlloySmeltingRecipe> getAlloySmeltingCache(AlloySmelterMode mode) {
        if (mode.canSmelt() && mode.canAlloy()) {
            return ALL_ALLOY_SMELTING;
        } else if (mode.canSmelt()) {
            return ALLOY_SMELTING_ONLY_SMELTING;
        }

        return ALLOY_SMELTING_ONLY_ALLOY;
    }

    // Client only: RecipesUpdatedCallback cannot load on a dedicated server.
    public static void registerClient() {
        RecipesUpdatedCallback.EVENT.register(RecipeCaches::onRecipesUpdated);
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> markDirty());
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> markDirty());
    }

    private static void markDirty() {
        ALL_ALLOY_SMELTING.markCacheDirty();
        ALLOY_SMELTING_ONLY_ALLOY.markCacheDirty();
        ALLOY_SMELTING_ONLY_SMELTING.markCacheDirty();
        SMELTING.markCacheDirty();
        PAINTING.markCacheDirty();
        SAG_MILLING.markCacheDirty();
        SOUL_BINDING.markCacheDirty();
    }

    private static void onRecipesUpdated(RecipeManager recipeManager) {
        ALL_ALLOY_SMELTING.rebuildCache(recipeManager);
        ALLOY_SMELTING_ONLY_ALLOY.rebuildCache(recipeManager);
        ALLOY_SMELTING_ONLY_SMELTING.rebuildCache(recipeManager);
        SMELTING.rebuildCache(recipeManager);
        PAINTING.rebuildCache(recipeManager);
        SAG_MILLING.rebuildCache(recipeManager);
        SOUL_BINDING.rebuildCache(recipeManager);
    }
}
