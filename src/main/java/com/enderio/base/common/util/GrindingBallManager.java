package com.enderio.base.common.util;

import net.minecraft.server.MinecraftServer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import io.github.fabricators_of_create.porting_lib.event.common.RecipesUpdatedCallback;
import com.enderio.api.grindingball.IGrindingBallData;
import com.enderio.base.common.init.EIORecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import io.github.fabricators_of_create.porting_lib.util.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.List;

public class GrindingBallManager {
    private static final HashMap<Item, IGrindingBallData> ITEM_TO_DATA = new HashMap<>();
    private static final HashMap<ResourceLocation, IGrindingBallData> ID_TO_DATA = new HashMap<>();

    private static boolean clearCache = false;

    public static boolean isGrindingBall(ItemStack stack) {
        checkCacheRebuild();
        return !stack.isEmpty()
            && ITEM_TO_DATA.containsKey(stack.getItem());
    }

    public static IGrindingBallData getData(ItemStack stack) {
        checkCacheRebuild();
        Item item = stack.getItem();
        return ITEM_TO_DATA.getOrDefault(item, IGrindingBallData.IDENTITY);
    }

    public static List<Item> getGrindingBalls() {
        checkCacheRebuild();
        return List.copyOf(ITEM_TO_DATA.keySet());
    }

    public static IGrindingBallData getData(ResourceLocation dataId) {
        checkCacheRebuild();
        return ID_TO_DATA.getOrDefault(dataId, IGrindingBallData.IDENTITY);
    }


    // Client only: RecipesUpdatedCallback cannot load on a dedicated server.
    public static void registerClient() {
        RecipesUpdatedCallback.EVENT.register(GrindingBallManager::rebuildCache);
    }

    public static void register() {
        // Datapacks (re)loaded on the server
        ServerLifecycleEvents.SERVER_STARTED.register(server -> clearCache = true);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> clearCache = true);
        // Recipes received on the client
    }

    private static void checkCacheRebuild() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (clearCache && server != null && server.isSameThread()) {
            rebuildCache(server.getRecipeManager());
            clearCache = false;
        }
    }

    private static void rebuildCache(RecipeManager manager) {

        // Wipe the lookup table
        ITEM_TO_DATA.clear();
        ID_TO_DATA.clear();

        // Discover all grindingballs again.
        manager.getAllRecipesFor(EIORecipes.GRINDING_BALL.type().get())
            .forEach(grindingBallRecipe -> {
                ITEM_TO_DATA.put(grindingBallRecipe.getItem(), grindingBallRecipe);
                ID_TO_DATA.put(grindingBallRecipe.getGrindingBallId(), grindingBallRecipe);
            });
    }
}
