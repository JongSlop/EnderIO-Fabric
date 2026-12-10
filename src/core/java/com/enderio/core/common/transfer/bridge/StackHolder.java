package com.enderio.core.common.transfer.bridge;

import net.fabricmc.fabric.api.transfer.v1.item.base.SingleStackStorage;
import net.minecraft.world.item.ItemStack;

/**
 * A one-slot "inventory" around a stack, so other mods' item APIs can be used on a stack EnderIO holds.
 * With {@code writeBack}, committed changes are copied into the original stack object (same item only).
 */
class StackHolder extends SingleStackStorage {
    private final ItemStack original;
    private final boolean writeBack;
    private ItemStack current;

    StackHolder(ItemStack original, boolean writeBack) {
        this.original = original;
        this.writeBack = writeBack;
        this.current = writeBack ? original : original.copy();
    }

    @Override
    protected ItemStack getStack() {
        return current;
    }

    @Override
    protected void setStack(ItemStack stack) {
        if (writeBack && stack.getItem() == original.getItem()) {
            original.setTag(stack.getTag() == null ? null : stack.getTag().copy());
            original.setCount(stack.getCount());
            current = original;
        } else {
            current = stack;
        }
    }
}
