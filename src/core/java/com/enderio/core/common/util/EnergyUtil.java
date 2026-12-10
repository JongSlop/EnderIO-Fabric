package com.enderio.core.common.util;

import com.enderio.api.capability.Capabilities;
import net.minecraft.world.item.ItemStack;
import com.enderio.api.transfer.TransferCapabilities;
import com.enderio.api.transfer.IEnergyStorage;

public class EnergyUtil {

    public static int getMaxEnergyStored(ItemStack stack) {
        return Capabilities.get(stack, TransferCapabilities.ENERGY).map(IEnergyStorage::getMaxEnergyStored).orElse(0);
    }

    public static int getEnergyStored(ItemStack stack) {
        return Capabilities.get(stack, TransferCapabilities.ENERGY).map(IEnergyStorage::getEnergyStored).orElse(0);
    }

    public static boolean hasEnergy(ItemStack stack, int amount) {
        return Capabilities.get(stack, TransferCapabilities.ENERGY).map(storage -> storage.getEnergyStored() >= amount).orElse(false);
    }

    public static void setFull(ItemStack stack) {
        Capabilities.get(stack, TransferCapabilities.ENERGY).ifPresent(energyStorage -> energyStorage.receiveEnergy(energyStorage.getMaxEnergyStored(), false));
    }

    public static void setEmpty(ItemStack stack) {
        Capabilities.get(stack, TransferCapabilities.ENERGY).ifPresent(energyStorage -> energyStorage.extractEnergy(energyStorage.getEnergyStored(), false));
    }

    public static void set(ItemStack stack, int energy) {
        Capabilities.get(stack, TransferCapabilities.ENERGY).ifPresent(energyStorage -> {
            int delta = energy - energyStorage.getEnergyStored();
            if (delta < 0) {
                energyStorage.extractEnergy(-delta, false);
            } else {
                energyStorage.receiveEnergy(delta, false);
            }
        });
    }

    /**
     * Adds energy to the storage. Returns quantity of energy that was accepted.
     *
     * @param maxReceive Maximum amount of energy to be inserted.
     * @param simulate   If TRUE, the insertion will only be simulated.
     * @return Amount of energy that was (or would have been, if simulated) accepted by the storage.
     */
    public static int receiveEnergy(ItemStack stack, int maxReceive, boolean simulate) {
        return Capabilities.get(stack, TransferCapabilities.ENERGY).map(energyStorage -> energyStorage.receiveEnergy(maxReceive, simulate)).orElse(0);
    }

    /**
     * Removes energy from the storage. Returns quantity of energy that was removed.
     *
     * @param maxExtract Maximum amount of energy to be extracted.
     * @param simulate   If TRUE, the extraction will only be simulated.
     * @return Amount of energy that was (or would have been, if simulated) extracted from the storage.
     */
    public static int extractEnergy(ItemStack stack, int maxExtract, boolean simulate) {
        return Capabilities.get(stack, TransferCapabilities.ENERGY).map(energyStorage -> energyStorage.extractEnergy(maxExtract, simulate)).orElse(0);
    }
}
