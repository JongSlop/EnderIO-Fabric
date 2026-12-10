package com.enderio.api.transfer;

import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;

/**
 * Tank-based fluid storage. All amounts are in droplets (81000 per bucket, see {@link FluidUnits}).
 * Not transactional: SIMULATE only computes the result. Exposed to other mods through the Fabric Transfer API.
 */
public interface IFluidHandler {
    enum FluidAction {
        EXECUTE,
        SIMULATE;

        public boolean execute() {
            return this == EXECUTE;
        }

        public boolean simulate() {
            return this == SIMULATE;
        }
    }

    int getTanks();

    FluidStack getFluidInTank(int tank);

    long getTankCapacity(int tank);

    boolean isFluidValid(int tank, FluidStack stack);

    /**
     * @return the amount filled
     */
    long fill(FluidStack resource, FluidAction action);

    /**
     * Drain exactly the given fluid (amount is the maximum).
     */
    FluidStack drain(FluidStack resource, FluidAction action);

    /**
     * Drain up to the given amount of whatever fluid is present.
     */
    FluidStack drain(long maxDrain, FluidAction action);
}
