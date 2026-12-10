package com.enderio.core.data.recipes;

import com.google.gson.JsonObject;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.fabricmc.fabric.api.resource.conditions.v1.ConditionJsonProvider;
import net.fabricmc.fabric.api.resource.conditions.v1.DefaultResourceConditions;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * A base recipe provider, does nothing but contain {@link EnderFinishedRecipe}.
 */
public abstract class EnderRecipeProvider extends RecipeProvider {
    public EnderRecipeProvider(PackOutput packOutput) {
        super(packOutput);
    }

    // Fabric datagen rejects two providers with the same name, and every subclass would otherwise be "Recipes".
    @Override
    public String getName() {
        return "Recipes: " + getClass().getName();
    }

    /**
     * Base class for a finished recipe.
     */
    protected abstract static class EnderFinishedRecipe implements FinishedRecipe {
        private final ResourceLocation id;
        private final List<ConditionJsonProvider> conditions = new ArrayList<>();

        public EnderFinishedRecipe(ResourceLocation id) {
            this.id = id;
        }

        /**
         * Get the list of mod dependencies for the recipe conditions.
         */
        protected abstract Set<String> getModDependencies();

        @Override
        public ResourceLocation getId() {
            return id;
        }

        /**
         * @apiNote Should still be overridden to serialize recipe data.
         * Should match the structure of the deserializer.
         */
        @Override
        public void serializeRecipeData(JsonObject json) {
            // Build mod loaded conditions
            Set<String> modDeps = getModDependencies();
            for (String mod : modDeps) {
                // Exclude always-present mods :)
                if (!StringUtils.equalsAny(mod, "minecraft", "forge", "c", "fabric", "enderio", getId().getNamespace())) {
                    conditions.add(DefaultResourceConditions.allModsLoaded(mod));
                }
            }

            // Write to json
            if (!conditions.isEmpty()) {
                ConditionJsonProvider.write(json, conditions.toArray(ConditionJsonProvider[]::new));
            }
        }

        public void addCondition(ConditionJsonProvider condition) {
            conditions.add(condition);
        }

        @Nullable
        @Override
        public JsonObject serializeAdvancement() {
            return null;
        }

        @Nullable
        @Override
        public ResourceLocation getAdvancementId() {
            return null;
        }
    }
}
