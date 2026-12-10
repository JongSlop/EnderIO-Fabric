package com.enderio.test;

import com.enderio.EnderIO;
import com.enderio.base.common.init.EIOItems;
import com.enderio.base.common.tag.EIOTags;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.tags.TagKey;

import java.util.ArrayList;
import java.util.List;

public class DataTests implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
    public void everyRecipeTypeHasRecipes(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        List<String> empty = new ArrayList<>();
        for (RecipeType<?> type : BuiltInRegistries.RECIPE_TYPE) {
            var id = BuiltInRegistries.RECIPE_TYPE.getKey(type);
            if (id.getNamespace().equals(EnderIO.MODID) && recipes.getAllRecipesFor(castType(type)).isEmpty()) {
                empty.add(id.toString());
            }
        }
        EIOAssert.isTrue(empty.isEmpty(), "recipe types with no loaded recipes (a load condition or parse error dropped them): " + empty);
        helper.succeed();
    }

    @SuppressWarnings("unchecked")
    private static <C extends net.minecraft.world.Container, T extends net.minecraft.world.item.crafting.Recipe<C>> RecipeType<T> castType(RecipeType<?> type) {
        return (RecipeType<T>) type;
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void cookingResultKeepsCount(GameTestHelper helper) {
        var input = new SimpleContainer(new ItemStack(EIOItems.CONDUIT_BINDER_COMPOSITE.get()));
        for (var type : List.of(RecipeType.SMELTING, RecipeType.BLASTING)) {
            var recipe = helper.getLevel().getRecipeManager().getRecipeFor(type, input, helper.getLevel());
            EIOAssert.isTrue(recipe.isPresent(), "no " + type + " recipe for conduit binder composite");
            ItemStack result = recipe.get().getResultItem(helper.getLevel().registryAccess());
            EIOAssert.equal(helper, EIOItems.CONDUIT_BINDER.get(), result.getItem(), type + " result item");
            EIOAssert.equal(helper, 2, result.getCount(), type + " result count");
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void conventionalTagsArePopulated(GameTestHelper helper) {
        for (TagKey<Item> tag : List.of(EIOTags.Items.WRENCH, EIOTags.Items.INGOTS_DARK_STEEL)) {
            EIOAssert.isTrue(BuiltInRegistries.ITEM.getTag(tag).map(set -> set.size() > 0).orElse(false), "tag is empty: " + tag.location());
        }
        helper.succeed();
    }

    /**
     * An ingredient whose tags are all empty shows a barrier "Empty Tag" stack and can never match. On Fabric that
     * happens when a c: tag is not filled by anyone, so EnderIO fills the vanilla entries itself.
     */
    @GameTest(template = EMPTY_STRUCTURE)
    public void noRecipeIngredientIsAnEmptyTag(GameTestHelper helper) {
        List<String> broken = new ArrayList<>();
        for (var recipe : helper.getLevel().getRecipeManager().getRecipes()) {
            if (!recipe.getId().getNamespace().equals(EnderIO.MODID)) {
                continue;
            }
            for (var ingredient : recipe.getIngredients()) {
                ItemStack[] items = ingredient.getItems();
                if (items.length == 1 && items[0].is(net.minecraft.world.item.Items.BARRIER)) {
                    broken.add(recipe.getId() + ": " + items[0].getHoverName().getString());
                }
            }
        }
        EIOAssert.isTrue(broken.isEmpty(), "recipes with ingredients that match nothing: " + broken);
        helper.succeed();
    }
}
