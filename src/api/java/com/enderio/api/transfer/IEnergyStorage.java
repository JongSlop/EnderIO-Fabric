package com.enderio.api.transfer;

/**
 * Energy storage in EnderIO's unit (µI). Not transactional: "simulate" only computes the result.
 * Exposed to other mods as Team Reborn Energy, 1:1.
 */
public interface IEnergyStorage {
    /**
     * @return the amount accepted
     */
    int receiveEnergy(int maxReceive, boolean simulate);

    /**
     * @return the amount extracted
     */
    int extractEnergy(int maxExtract, boolean simulate);

    int getEnergyStored();

    int getMaxEnergyStored();

    boolean canExtract();

    boolean canReceive();
}
