package com.enderio.api.transfer;

import com.enderio.api.capability.Capability;

/**
 * The standard capabilities. On the block and item boundary these are bridged to the Fabric Transfer API
 * (items, fluids) and Team Reborn Energy (energy).
 */
public final class TransferCapabilities {
    public static final Capability<IItemHandler> ITEM_HANDLER = Capability.create("item_handler");
    public static final Capability<IFluidHandler> FLUID_HANDLER = Capability.create("fluid_handler");
    public static final Capability<IFluidHandlerItem> FLUID_HANDLER_ITEM = Capability.create("fluid_handler_item");
    public static final Capability<IEnergyStorage> ENERGY = Capability.create("energy");

    private TransferCapabilities() {
    }
}
