package com.enderio.api.transfer;

import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;

/**
 * A single tank. Amounts in droplets.
 */
public interface IFluidTank {
    FluidStack getFluid();

    long getFluidAmount();

    long getCapacity();

    boolean isFluidValid(FluidStack stack);

    long fill(FluidStack resource, IFluidHandler.FluidAction action);

    FluidStack drain(long maxDrain, IFluidHandler.FluidAction action);

    FluidStack drain(FluidStack resource, IFluidHandler.FluidAction action);
}
