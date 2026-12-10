package com.enderio.core.common.recipes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

public final class RecipeTypes {
    private RecipeTypes() {
    }

    /**
     * A plain recipe type named after its id (Forge's RecipeType.simple).
     */
    public static <R extends Recipe<?>> RecipeType<R> simple(ResourceLocation id) {
        String name = id.toString();
        return new RecipeType<>() {
            @Override
            public String toString() {
                return name;
            }
        };
    }
}
