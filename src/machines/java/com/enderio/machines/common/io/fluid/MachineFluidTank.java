package com.enderio.machines.common.io.fluid;

import net.minecraft.nbt.CompoundTag;
import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import com.enderio.api.transfer.IFluidTank;
import com.enderio.api.transfer.IFluidHandler;
import org.jetbrains.annotations.NotNull;

public class MachineFluidTank implements IFluidTank {

    public static final String Capacity = "Capacity";

    private final long capacity;
    @NotNull private FluidStack fluid = FluidStack.EMPTY;
    public static final MachineFluidTank EMPTY = new MachineFluidTank(0);

    public MachineFluidTank(long capacity) {
        this.capacity = capacity;
    }

    public MachineFluidTank(FluidStack stack, long capacity) {
        this(capacity);
        this.fluid = stack.copy();
    }

    public static MachineFluidTank from(CompoundTag tag) {
        FluidStack stack = FluidStack.loadFluidStackFromNBT(tag);
        long capacity = tag.getLong(Capacity);
        return new MachineFluidTank(stack, capacity);
    }

    @Override
    public long getCapacity() {
        return capacity;
    }

    @Override
    public @NotNull FluidStack getFluid() {
        return fluid;
    }

    public void setFluid(FluidStack fluid) {
        this.fluid = fluid;
    }

    @Override
    public long getFluidAmount() {
        return fluid.getAmount();
    }

    @Override
    public boolean isFluidValid(FluidStack stack) {
        return true;
    }

    public boolean isEmpty() {
        return getFluid().isEmpty();
    }

    public long fill(FluidStack resource, IFluidHandler.FluidAction action) {
        if (resource.isEmpty())
            return 0;

        if (action.simulate()) {
            if (fluid.isEmpty()) {
                return Math.min(capacity, resource.getAmount());
            }
            if (!fluid.isFluidEqual(resource)) {
                return 0;
            }
            return Math.min(capacity - fluid.getAmount(), resource.getAmount());
        }
        if (fluid.isEmpty()) {
            fluid = new FluidStack(resource, Math.min(capacity, resource.getAmount()));
            onContentsChanged();
            return fluid.getAmount();
        }
        if (!fluid.isFluidEqual(resource)) {
            return 0;
        }
        long filled = capacity - fluid.getAmount();

        if (resource.getAmount() < filled) {
            fluid.grow(resource.getAmount());
            filled = resource.getAmount();
        } else {
            fluid.setAmount(capacity);
        }
        if (filled > 0)
            onContentsChanged();
        return filled;
    }

    @NotNull
    @Override
    public FluidStack drain(FluidStack resource, IFluidHandler.FluidAction action) {
        if (resource.isEmpty() || !resource.isFluidEqual(fluid))
            return FluidStack.EMPTY;

        return drain(resource.getAmount(), action);
    }

    @NotNull
    @Override
    public FluidStack drain(long maxDrain, IFluidHandler.FluidAction action) {
        long drained = maxDrain;
        if (fluid.getAmount() < drained) {
            drained = fluid.getAmount();
        }
        FluidStack stack = new FluidStack(fluid, drained);
        if (action.execute() && drained > 0) {
            fluid.shrink(drained);
            onContentsChanged();
        }
        return stack;
    }

    protected void onContentsChanged() {}

    public CompoundTag save(CompoundTag compoundTag) {
        getFluid().writeToNBT(compoundTag);
        compoundTag.putLong(Capacity, getCapacity());
        return compoundTag;
    }

}
