package com.enderio.base.common.integrations.emi;

import com.enderio.EnderIO;
import com.enderio.base.common.init.EIOBlocks;
import com.enderio.base.common.init.EIOFluids;
import com.enderio.base.common.init.EIOItems;
import com.enderio.base.common.init.EIORecipes;
import com.enderio.base.common.lang.EIOLang;
import com.enderio.base.common.recipe.FireCraftingRecipe;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * EMI support for EnderIO's base module: fire crafting, hand grinding info, and NBT-aware soul items.
 */
public class EnderIOEmiPlugin implements EmiPlugin {
    public static final EmiRecipeCategory FIRE_CRAFTING = new EmiRecipeCategory(EnderIO.loc("fire_crafting"), EmiStack.of(Items.FLINT_AND_STEEL));

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(FIRE_CRAFTING);
        registry.addWorkstation(FIRE_CRAFTING, EmiStack.of(Items.FLINT_AND_STEEL));
        registry.addWorkstation(FIRE_CRAFTING, EmiStack.of(EIOFluids.FIRE_WATER.getBucket().get()));

        for (FireCraftingRecipe recipe : registry.getRecipeManager().getAllRecipesFor(EIORecipes.FIRE_CRAFTING.type().get())) {
            EmiIngredient bases = EmiIngredient.of(recipe.getBases().stream().map(Block::asItem).map(EmiStack::of).toList());
            registry.addRecipe(new EIOEmiRecipe(FIRE_CRAFTING, recipe.getId(), List.of(bases),
                List.of(EmiIngredient.of(List.of(EmiStack.of(Items.FLINT_AND_STEEL), EmiStack.of(EIOFluids.FIRE_WATER.getBucket().get())))),
                // The drops come from a loot table, which the client cannot read: show the known drop.
                List.of(EmiStack.of(EIOItems.GRAINS_OF_INFINITY.get())),
                List.of(Component.empty().append(EIOLang.JEI_FIRE_CRAFTING_MAX_DROPS).append(" " + recipe.getMaxItemDrops()))));
        }

        registry.addRecipe(new EmiInfoRecipe(List.of(EmiStack.of(EIOItems.GRAINS_OF_INFINITY.get())), List.of(EIOLang.JEI_GRAINS_HAND_GRIND),
            EnderIO.loc("/info/grains_of_infinity")));
        registry.addRecipe(new EmiInfoRecipe(List.of(EmiStack.of(EIOItems.POWDERED_COAL.get())), List.of(EIOLang.JEI_COAL_HAND_GRIND),
            EnderIO.loc("/info/powdered_coal")));

        // Soul vials and broken spawners differ only by the stored entity.
        registry.setDefaultComparison(EIOItems.FILLED_SOUL_VIAL.get(), Comparison.compareNbt());
        registry.setDefaultComparison(EIOItems.BROKEN_SPAWNER.get(), Comparison.compareNbt());
    }
}
