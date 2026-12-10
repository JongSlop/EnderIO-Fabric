package com.enderio.api.filter;

import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;

import java.util.function.Predicate;

public interface FluidStackFilter extends ResourceFilter, Predicate<FluidStack> {
}
