package com.enderio.base.common.enchantment;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import java.util.function.Predicate;

/**
 * Item tests for EnderIO's enchantments. Forge let mods add EnchantmentCategory values; on Fabric the enchantments
 * check these themselves (see {@link EIOBaseEnchantment}).
 */
public class EIOEnchantmentCategories {
    public static final Predicate<Item> XPBOOST =
        t -> new ItemStack(t).isDamageableItem() && !(t instanceof ArmorItem) && !(t instanceof FishingRodItem);

    public static final Predicate<Item> PROJECTILE =
        t -> EnchantmentCategory.BOW.canEnchant(t) || EnchantmentCategory.CROSSBOW.canEnchant(t);

    public static final Predicate<Item> WEAPON =
        t -> EnchantmentCategory.BOW.canEnchant(t) || EnchantmentCategory.CROSSBOW.canEnchant(t) || EnchantmentCategory.WEAPON.canEnchant(t);
}
