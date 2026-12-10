package com.enderio.api.transfer;

import net.minecraft.world.item.ItemStack;

/**
 * Slot-based item inventory. Never modify the stack returned by {@link #getStackInSlot(int)}.
 * Not transactional: "simulate" only computes the result. Exposed to other mods through the Fabric Transfer API.
 */
public interface IItemHandler {
    int getSlots();

    ItemStack getStackInSlot(int slot);

    /**
     * @return the remainder that was not inserted
     */
    ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

    /**
     * @return the extracted stack
     */
    ItemStack extractItem(int slot, int amount, boolean simulate);

    int getSlotLimit(int slot);

    boolean isItemValid(int slot, ItemStack stack);
}
