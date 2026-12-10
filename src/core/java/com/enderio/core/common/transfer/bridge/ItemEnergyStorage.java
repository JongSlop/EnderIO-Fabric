package com.enderio.core.common.transfer.bridge;

import com.enderio.api.transfer.IEnergyStorage;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.ItemStack;
import team.reborn.energy.api.EnergyStorage;

import java.util.function.Function;

/**
 * Exposes an EnderIO energy item (energy kept in NBT) as Team Reborn Energy. Works on a copy of one item and
 * swaps it into the context, so the context's transaction handles rollback.
 */
public class ItemEnergyStorage implements EnergyStorage {
    private final ContainerItemContext context;
    private final Function<ItemStack, IEnergyStorage> handlerFactory;

    public ItemEnergyStorage(ContainerItemContext context, Function<ItemStack, IEnergyStorage> handlerFactory) {
        this.context = context;
        this.handlerFactory = handlerFactory;
    }

    private ItemStack copy() {
        return context.getItemVariant().toStack(1);
    }

    @Override
    public boolean supportsInsertion() {
        return handlerFactory.apply(copy()).canReceive();
    }

    @Override
    public long insert(long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notNegative(maxAmount);
        if (context.getAmount() < 1) {
            return 0;
        }
        ItemStack stack = copy();
        int received = handlerFactory.apply(stack).receiveEnergy(EnergyHandlerStorage.clamp(maxAmount), false);
        if (received > 0 && context.exchange(ItemVariant.of(stack), 1, transaction) == 1) {
            return received;
        }
        return 0;
    }

    @Override
    public boolean supportsExtraction() {
        return handlerFactory.apply(copy()).canExtract();
    }

    @Override
    public long extract(long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notNegative(maxAmount);
        if (context.getAmount() < 1) {
            return 0;
        }
        ItemStack stack = copy();
        int extracted = handlerFactory.apply(stack).extractEnergy(EnergyHandlerStorage.clamp(maxAmount), false);
        if (extracted > 0 && context.exchange(ItemVariant.of(stack), 1, transaction) == 1) {
            return extracted;
        }
        return 0;
    }

    @Override
    public long getAmount() {
        return handlerFactory.apply(copy()).getEnergyStored();
    }

    @Override
    public long getCapacity() {
        return handlerFactory.apply(copy()).getMaxEnergyStored();
    }
}
