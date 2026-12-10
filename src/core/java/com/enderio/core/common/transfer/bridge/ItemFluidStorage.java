package com.enderio.core.common.transfer.bridge;

import com.enderio.api.transfer.IFluidHandler;
import com.enderio.api.transfer.IFluidHandlerItem;
import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

/**
 * Exposes a single-tank EnderIO fluid item as a Fabric fluid storage, through a {@link ContainerItemContext}.
 */
public class ItemFluidStorage implements SingleSlotStorage<FluidVariant> {
    private final ContainerItemContext context;
    private final Function<ItemStack, IFluidHandlerItem> handlerFactory;

    public ItemFluidStorage(ContainerItemContext context, Function<ItemStack, IFluidHandlerItem> handlerFactory) {
        this.context = context;
        this.handlerFactory = handlerFactory;
    }

    private IFluidHandlerItem handler() {
        return handlerFactory.apply(context.getItemVariant().toStack(1));
    }

    @Override
    public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        if (context.getAmount() < 1) {
            return 0;
        }
        IFluidHandlerItem handler = handler();
        long filled = handler.fill(new FluidStack(resource, maxAmount), IFluidHandler.FluidAction.EXECUTE);
        if (filled > 0 && context.exchange(ItemVariant.of(handler.getContainer()), 1, transaction) == 1) {
            return filled;
        }
        return 0;
    }

    @Override
    public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        if (context.getAmount() < 1) {
            return 0;
        }
        IFluidHandlerItem handler = handler();
        FluidStack drained = handler.drain(new FluidStack(resource, maxAmount), IFluidHandler.FluidAction.EXECUTE);
        if (!drained.isEmpty() && context.exchange(ItemVariant.of(handler.getContainer()), 1, transaction) == 1) {
            return drained.getAmount();
        }
        return 0;
    }

    @Override
    public boolean isResourceBlank() {
        return handler().getFluidInTank(0).isEmpty();
    }

    @Override
    public FluidVariant getResource() {
        FluidStack stack = handler().getFluidInTank(0);
        return stack.isEmpty() ? FluidVariant.blank() : stack.getType();
    }

    @Override
    public long getAmount() {
        return handler().getFluidInTank(0).getAmount();
    }

    @Override
    public long getCapacity() {
        return handler().getTankCapacity(0);
    }
}
