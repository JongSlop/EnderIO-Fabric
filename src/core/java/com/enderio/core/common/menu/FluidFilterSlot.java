package com.enderio.core.common.menu;

import com.enderio.api.capability.Capabilities;
import net.minecraft.world.item.ItemStack;
import com.enderio.api.transfer.TransferCapabilities;
import io.github.fabricators_of_create.porting_lib.util.LazyOptional;
import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import com.enderio.api.transfer.IFluidHandlerItem;

import java.util.function.Consumer;

import java.util.Optional;

public class FluidFilterSlot extends FilterSlot<FluidStack> {

    public FluidFilterSlot(Consumer<FluidStack> consumer, int pSlot, int pX, int pY) {
        super(consumer, pSlot, pX, pY);
    }

    @Override
    public Optional<FluidStack> getResourceFrom(ItemStack itemStack) {
        LazyOptional<IFluidHandlerItem> capabilityOptional = Capabilities.get(itemStack, TransferCapabilities.FLUID_HANDLER_ITEM);

        return capabilityOptional.map(capability -> {
            var fluid = capability.getFluidInTank(0).copy();
            if (!fluid.isEmpty()) {
                return Optional.of(fluid);
            }

            return Optional.<FluidStack>empty();
        }).orElse(Optional.empty());
    }
}
