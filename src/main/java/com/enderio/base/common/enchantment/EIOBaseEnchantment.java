package com.enderio.base.common.enchantment;

import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.Item;
import java.util.function.Predicate;
import io.github.fabricators_of_create.porting_lib.enchant.CustomEnchantingTableBehaviorEnchantment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import java.util.function.Supplier;

public class EIOBaseEnchantment extends Enchantment implements CustomEnchantingTableBehaviorEnchantment {

    protected final Supplier<Boolean> enableFlag;

    /** Overrides the vanilla category when set. */
    @Nullable
    private final Predicate<Item> itemTest;

    public EIOBaseEnchantment(Rarity pRarity, EnchantmentCategory pCategory, EquipmentSlot[] pApplicableSlots, Supplier<Boolean> flag) {
        super(pRarity, pCategory, pApplicableSlots);
        this.enableFlag = flag;
        this.itemTest = null;
    }

    public EIOBaseEnchantment(Rarity pRarity, Predicate<Item> itemTest, EquipmentSlot[] pApplicableSlots, Supplier<Boolean> flag) {
        super(pRarity, EnchantmentCategory.BREAKABLE, pApplicableSlots);
        this.enableFlag = flag;
        this.itemTest = itemTest;
    }

    public EnchantmentCategory getCategory() {
        return this.category;
    }

    // Porting Lib's Enchantment.canEnchant mixin calls canApplyAtEnchantingTable, so neither may call the other or
    // super.canEnchant: test the item directly.
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return fits(stack);
    }

    @Override
    public boolean canEnchant(ItemStack pStack) {
        return fits(pStack);
    }

    private boolean fits(ItemStack stack) {
        boolean fits = itemTest != null ? itemTest.test(stack.getItem()) : category.canEnchant(stack.getItem());
        return fits && enableFlag.get();
    }

    @Override
    public boolean isDiscoverable() {
        return super.isDiscoverable() && enableFlag.get();
    }

    @Override
    public boolean isTradeable() {
        return super.isTradeable() && enableFlag.get();
    }
}
