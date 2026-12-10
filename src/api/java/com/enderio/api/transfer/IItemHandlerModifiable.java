package com.enderio.api.transfer;

import net.minecraft.world.item.ItemStack;

public interface IItemHandlerModifiable extends IItemHandler {
    /**
     * Overwrite a slot without any validation.
     */
    void setStackInSlot(int slot, ItemStack stack);
}
