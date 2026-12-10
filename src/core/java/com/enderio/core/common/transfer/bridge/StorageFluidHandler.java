package com.enderio.core.common.transfer.bridge;

import com.enderio.api.transfer.IFluidHandler;
import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import io.github.fabricators_of_create.porting_lib.transfer.TransferUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * Lets EnderIO code use another mod's Fabric fluid storage as a fluid handler. Tank i is the i-th view.
 */
public class StorageFluidHandler implements IFluidHandler {
    protected final Storage<FluidVariant> storage;

    public StorageFluidHandler(Storage<FluidVariant> storage) {
        this.storage = storage;
    }

    private List<StorageView<FluidVariant>> views() {
        List<StorageView<FluidVariant>> views = new ArrayList<>();
        for (StorageView<FluidVariant> view : storage) {
            views.add(view);
        }
        return views;
    }

    @Override
    public int getTanks() {
        return Math.max(1, views().size());
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        List<StorageView<FluidVariant>> views = views();
        if (tank >= views.size() || views.get(tank).isResourceBlank()) {
            return FluidStack.EMPTY;
        }
        StorageView<FluidVariant> view = views.get(tank);
        return new FluidStack(view.getResource(), view.getAmount());
    }

    @Override
    public long getTankCapacity(int tank) {
        List<StorageView<FluidVariant>> views = views();
        return tank < views.size() ? views.get(tank).getCapacity() : 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return true;
    }

    @Override
    public long fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !storage.supportsInsertion()) {
            return 0;
        }
        try (Transaction transaction = TransferUtil.getTransaction()) {
            long filled = storage.insert(resource.getType(), resource.getAmount(), transaction);
            if (action.execute()) {
                transaction.commit();
            }
            return filled;
        }
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !storage.supportsExtraction()) {
            return FluidStack.EMPTY;
        }
        try (Transaction transaction = TransferUtil.getTransaction()) {
            long drained = storage.extract(resource.getType(), resource.getAmount(), transaction);
            if (action.execute()) {
                transaction.commit();
            }
            return drained == 0 ? FluidStack.EMPTY : new FluidStack(resource.getType(), drained);
        }
    }

    @Override
    public FluidStack drain(long maxDrain, FluidAction action) {
        if (maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        for (StorageView<FluidVariant> view : views()) {
            if (!view.isResourceBlank()) {
                return drain(new FluidStack(view.getResource(), maxDrain), action);
            }
        }
        return FluidStack.EMPTY;
    }
}
