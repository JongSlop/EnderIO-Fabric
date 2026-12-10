package com.enderio.core.common.transfer.bridge;

import com.enderio.api.transfer.IFluidHandler;
import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Exposes an EnderIO fluid handler as a Fabric fluid storage. The handler must be
 * {@link com.enderio.core.common.transfer.TransactionAware}, otherwise all changes are refused.
 */
public class FluidHandlerStorage implements Storage<FluidVariant> {
    private final IFluidHandler handler;

    public FluidHandlerStorage(IFluidHandler handler) {
        this.handler = handler;
    }

    @Override
    public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        FluidStack offer = new FluidStack(resource, maxAmount);
        if (handler.fill(offer, IFluidHandler.FluidAction.SIMULATE) <= 0 || !Snapshots.prepare(handler, transaction, null)) {
            return 0;
        }
        return handler.fill(offer, IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        FluidStack request = new FluidStack(resource, maxAmount);
        FluidStack simulated = handler.drain(request, IFluidHandler.FluidAction.SIMULATE);
        if (simulated.isEmpty() || !simulated.getType().equals(resource) || !Snapshots.prepare(handler, transaction, null)) {
            return 0;
        }
        return handler.drain(request, IFluidHandler.FluidAction.EXECUTE).getAmount();
    }

    @Override
    public Iterator<StorageView<FluidVariant>> iterator() {
        List<StorageView<FluidVariant>> views = new ArrayList<>(handler.getTanks());
        for (int i = 0; i < handler.getTanks(); i++) {
            views.add(new Tank(i));
        }
        return views.iterator();
    }

    private class Tank implements StorageView<FluidVariant> {
        private final int tank;

        Tank(int tank) {
            this.tank = tank;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            if (!resource.equals(getResource())) {
                return 0;
            }
            return FluidHandlerStorage.this.extract(resource, Math.min(maxAmount, getAmount()), transaction);
        }

        @Override
        public boolean isResourceBlank() {
            return handler.getFluidInTank(tank).isEmpty();
        }

        @Override
        public FluidVariant getResource() {
            FluidStack stack = handler.getFluidInTank(tank);
            return stack.isEmpty() ? FluidVariant.blank() : stack.getType();
        }

        @Override
        public long getAmount() {
            return handler.getFluidInTank(tank).getAmount();
        }

        @Override
        public long getCapacity() {
            return handler.getTankCapacity(tank);
        }
    }
}
