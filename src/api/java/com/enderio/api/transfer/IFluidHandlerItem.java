package com.enderio.api.transfer;

import net.minecraft.world.item.ItemStack;

public interface IFluidHandlerItem extends IFluidHandler {
    /**
     * The (possibly changed) container after fill/drain operations.
     */
    ItemStack getContainer();
}
