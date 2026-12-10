package com.enderio.armory.common.init;

import net.minecraft.core.registries.Registries;
import com.enderio.EnderIO;
import com.enderio.armory.common.item.darksteel.upgrades.DarkSteelUpgradeRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import io.github.fabricators_of_create.porting_lib.util.LazyRegistrar;
import net.minecraft.core.registries.BuiltInRegistries;
import io.github.fabricators_of_create.porting_lib.util.RegistryObject;

public class ArmoryRecipes {
    private static final LazyRegistrar<RecipeSerializer<?>> RECIPE_SERIALIZERS = LazyRegistrar.create(Registries.RECIPE_SERIALIZER, EnderIO.MODID);

    public static final RegistryObject<DarkSteelUpgradeRecipe.Serializer> DARK_STEEL_UPGRADE = RECIPE_SERIALIZERS.register("dark_steel_upgrade", DarkSteelUpgradeRecipe.Serializer::new);

    public static void register() {
        RECIPE_SERIALIZERS.register();
    }
}
