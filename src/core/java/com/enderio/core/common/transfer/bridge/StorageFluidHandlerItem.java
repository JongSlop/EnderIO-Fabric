package com.enderio.core.common.transfer.bridge;

import com.enderio.api.transfer.IFluidHandlerItem;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.world.item.ItemStack;

/**
 * Another mod's fluid container item, seen as an EnderIO fluid item handler. Works on a copy of the stack:
 * read the result from {@link #getContainer()}, as with any fluid item handler.
 */
public class StorageFluidHandlerItem extends StorageFluidHandler implements IFluidHandlerItem {
    private final StackHolder holder;

    StorageFluidHandlerItem(Storage<FluidVariant> storage, StackHolder holder) {
        super(storage);
        this.holder = holder;
    }

    @Override
    public ItemStack getContainer() {
        return holder.getStack();
    }
}
