package com.enderio.core.common.transfer.bridge;

import com.enderio.api.transfer.IEnergyStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import team.reborn.energy.api.EnergyStorage;

/**
 * Exposes an EnderIO energy storage as Team Reborn Energy (1:1). The storage must be
 * {@link com.enderio.core.common.transfer.TransactionAware}, otherwise all changes are refused.
 */
public class EnergyHandlerStorage implements EnergyStorage {
    private final IEnergyStorage handler;

    public EnergyHandlerStorage(IEnergyStorage handler) {
        this.handler = handler;
    }

    static int clamp(long amount) {
        return (int) Math.min(Integer.MAX_VALUE, amount);
    }

    @Override
    public boolean supportsInsertion() {
        return handler.canReceive();
    }

    @Override
    public long insert(long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notNegative(maxAmount);
        int amount = clamp(maxAmount);
        if (handler.receiveEnergy(amount, true) <= 0 || !Snapshots.prepare(handler, transaction, null)) {
            return 0;
        }
        return handler.receiveEnergy(amount, false);
    }

    @Override
    public boolean supportsExtraction() {
        return handler.canExtract();
    }

    @Override
    public long extract(long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notNegative(maxAmount);
        int amount = clamp(maxAmount);
        if (handler.extractEnergy(amount, true) <= 0 || !Snapshots.prepare(handler, transaction, null)) {
            return 0;
        }
        return handler.extractEnergy(amount, false);
    }

    @Override
    public long getAmount() {
        return handler.getEnergyStored();
    }

    @Override
    public long getCapacity() {
        return handler.getMaxEnergyStored();
    }
}
