package com.enderio.core.common.transfer.bridge;

import com.enderio.api.transfer.IEnergyStorage;
import io.github.fabricators_of_create.porting_lib.transfer.TransferUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import team.reborn.energy.api.EnergyStorage;

/**
 * Lets EnderIO code use a Team Reborn Energy storage (1:1).
 */
public class StorageEnergyHandler implements IEnergyStorage {
    private final EnergyStorage storage;

    public StorageEnergyHandler(EnergyStorage storage) {
        this.storage = storage;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        if (maxReceive <= 0 || !storage.supportsInsertion()) {
            return 0;
        }
        try (Transaction transaction = TransferUtil.getTransaction()) {
            long inserted = storage.insert(maxReceive, transaction);
            if (!simulate) {
                transaction.commit();
            }
            return (int) inserted;
        }
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        if (maxExtract <= 0 || !storage.supportsExtraction()) {
            return 0;
        }
        try (Transaction transaction = TransferUtil.getTransaction()) {
            long extracted = storage.extract(maxExtract, transaction);
            if (!simulate) {
                transaction.commit();
            }
            return (int) extracted;
        }
    }

    @Override
    public int getEnergyStored() {
        return EnergyHandlerStorage.clamp(storage.getAmount());
    }

    @Override
    public int getMaxEnergyStored() {
        return EnergyHandlerStorage.clamp(storage.getCapacity());
    }

    @Override
    public boolean canExtract() {
        return storage.supportsExtraction();
    }

    @Override
    public boolean canReceive() {
        return storage.supportsInsertion();
    }
}
