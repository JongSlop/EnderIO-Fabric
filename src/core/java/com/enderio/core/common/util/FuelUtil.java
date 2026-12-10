package com.enderio.core.common.util;

import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.item.ItemStack;

public final class FuelUtil {
    private FuelUtil() {
    }

    /**
     * Furnace burn time in ticks, 0 if the item is not a fuel.
     */
    public static int getBurnTime(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        Integer burnTime = FuelRegistry.INSTANCE.get(stack.getItem());
        return burnTime == null ? 0 : burnTime;
    }
}
