package com.enderio.machines.common.io.energy;

import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import com.enderio.core.common.transfer.TransactionAware;
import com.enderio.api.capability.IEnderCapabilityProvider;
import com.enderio.api.io.IIOConfig;
import com.enderio.api.io.energy.EnergyIOMode;
import com.enderio.machines.common.MachineNBTKeys;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import com.enderio.api.capability.Capability;
import com.enderio.api.transfer.TransferCapabilities;
import io.github.fabricators_of_create.porting_lib.core.util.INBTSerializable;
import io.github.fabricators_of_create.porting_lib.util.LazyOptional;
import com.enderio.api.transfer.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.function.Supplier;

/**
 * Machine energy storage medium.
 * Uses capacitor keys to determine maximum capacity and transfer rate.
 * Also provides sided access through capabilities.
 */
public class MachineEnergyStorage implements IMachineEnergyStorage, IEnderCapabilityProvider<IEnergyStorage>, INBTSerializable<CompoundTag>, TransactionAware {
    private final IIOConfig config;
    private final EnergyIOMode ioMode;

    private int energyStored;

    private final SnapshotParticipant<Integer> participant = new SnapshotParticipant<>() {
        @Override
        protected Integer createSnapshot() {
            return energyStored;
        }

        @Override
        protected void readSnapshot(Integer snapshot) {
            energyStored = snapshot;
            onContentsChanged();
        }
    };

    @Override
    public void updateSnapshots(TransactionContext transaction) {
        participant.updateSnapshots(transaction);
    }

    private final Supplier<Integer> capacity;
    private final Supplier<Integer> usageRate;

    private final EnumMap<Direction, LazyOptional<Sided>> sideCache = new EnumMap<>(Direction.class);
    private LazyOptional<MachineEnergyStorage> selfCache = LazyOptional.empty();

    public MachineEnergyStorage(IIOConfig config, EnergyIOMode ioMode, Supplier<Integer> capacity, Supplier<Integer> usageRate) {
        this.config = config;
        this.ioMode = ioMode;
        this.capacity = capacity;
        this.usageRate = usageRate;
    }

    @Override
    public final IIOConfig getConfig() {
        return config;
    }

    @Override
    public final EnergyIOMode getIOMode() {
        return ioMode;
    }

    // Override in BE
    protected void onContentsChanged() {

    }

    @Override
    public int getEnergyStored() {
        return Math.min(energyStored, getMaxEnergyStored());
    }

    /**
     * Set the energy stored in the storage.
     */
    public void setEnergyStored(int energy) {
        energyStored = Math.min(energy, getMaxEnergyStored());
        onContentsChanged();
    }

    @Override
    public int addEnergy(int energy) {
        return addEnergy(energy, false);
    }

    @Override
    public int addEnergy(int energy, boolean simulate) {
        int energyBefore = getEnergyStored();
        int newEnergyStored = Math.min(getEnergyStored() + energy, getMaxEnergyStored());
        if (!simulate) {
            setEnergyStored(newEnergyStored);
            onContentsChanged();
        }
        return newEnergyStored - energyBefore;
    }

    @Override
    public int takeEnergy(int energy) {
        int energyBefore = getEnergyStored();
        setEnergyStored(Math.max(getEnergyStored() - energy, 0));
        onContentsChanged();
        return energyBefore - getEnergyStored();
    }

    @Override
    public int consumeEnergy(int energy, boolean simulate) {
        // Cap rate
        int usableEnergy = Math.min(getEnergyStored(), Math.min(energy, getMaxEnergyUse()));
        if (!simulate) {
            return takeEnergy(usableEnergy);
        }
        return usableEnergy;
    }

    @Override
    public int getMaxEnergyStored() {
        return capacity.get();
    }

    @Override
    public int getMaxEnergyUse() {
        return usageRate.get();
    }

    @Override
    public boolean canExtract() {
        return ioMode.canOutput();
    }

    @Override
    public boolean canReceive() {
        return ioMode.canInput();
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        if (!canReceive() || getMaxEnergyStored() == 0) {
            return 0;
        }

        int energyReceived = Math.min(getMaxEnergyStored() - getEnergyStored(), Math.min(getMaxEnergyUse() * 2, maxReceive));
        if (!simulate) {
            addEnergy(energyReceived);
        }

        return energyReceived;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        if (!canExtract()) {
            return 0;
        }

        int energyExtracted = Math.min(getEnergyStored(), maxExtract);
        if (!simulate) {
            takeEnergy(energyExtracted);
        }

        return energyExtracted;
    }

    @Override
    public Capability<IEnergyStorage> getCapabilityType() {
        return TransferCapabilities.ENERGY;
    }

    @Override
    public LazyOptional<IEnergyStorage> getCapability(@Nullable Direction side) {
        if (side == null) {
            // Create own cache if it has been invalidated or not created yet.
            if (!selfCache.isPresent()) {
                selfCache = LazyOptional.of(() -> this);
            }

            return selfCache.cast();
        }

        if (!config.getMode(side).canConnect()) {
            return LazyOptional.empty();
        }

        return sideCache.computeIfAbsent(side, dir -> LazyOptional.of(() -> new Sided(this, dir))).cast();
    }

    @Override
    public void invalidateSide(@Nullable Direction side) {
        if (side != null) {
            if (sideCache.containsKey(side)) {
                sideCache.get(side).invalidate();
                sideCache.remove(side);
            }
        } else {
            selfCache.invalidate();
        }
    }

    @Override
    public void invalidateCaps() {
        for (LazyOptional<Sided> side : sideCache.values()) {
            side.invalidate();
        }
        selfCache.invalidate();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt(MachineNBTKeys.ENERGY_STORED, getEnergyStored());
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        setEnergyStored(nbt.getInt(MachineNBTKeys.ENERGY_STORED));
    }

    private static class Sided implements IEnergyStorage, TransactionAware {

        private final MachineEnergyStorage wrapped;
        private final Direction side;

        Sided(MachineEnergyStorage wrapped, Direction side) {
            this.wrapped = wrapped;
            this.side = side;
        }

        @Override
        public void updateSnapshots(TransactionContext transaction) {
            wrapped.updateSnapshots(transaction);
        }

        @Override
        public int getEnergyStored() {
            return wrapped.getEnergyStored();
        }

        @Override
        public int getMaxEnergyStored() {
            return wrapped.getMaxEnergyStored();
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            if (!canReceive()) {
                return 0;
            }

            return wrapped.receiveEnergy(maxReceive, simulate);
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            if (!canExtract()) {
                return 0;
            }

            return wrapped.extractEnergy(maxExtract, simulate);
        }

        @Override
        public boolean canExtract() {
            if (wrapped.getIOMode().respectIOConfig() && !wrapped.getConfig().getMode(side).canOutput()) {
                return false;
            }

            return wrapped.canExtract();
        }

        @Override
        public boolean canReceive() {
            if (wrapped.getIOMode().respectIOConfig() && !wrapped.getConfig().getMode(side).canInput()) {
                return false;
            }

            return wrapped.canReceive();
        }
    }
}
