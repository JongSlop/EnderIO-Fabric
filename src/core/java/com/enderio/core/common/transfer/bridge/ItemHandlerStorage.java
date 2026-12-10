package com.enderio.core.common.transfer.bridge;

import com.enderio.api.transfer.IItemHandler;
import com.enderio.api.transfer.IItemHandlerModifiable;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Exposes an EnderIO item handler as a Fabric item storage. Changes are applied immediately and rolled back through
 * a snapshot if the transaction is aborted.
 */
public class ItemHandlerStorage implements SlottedStorage<ItemVariant> {
    private final IItemHandler handler;
    @Nullable
    private final SnapshotParticipant<?> fallback;

    public ItemHandlerStorage(IItemHandler handler) {
        this.handler = handler;
        this.fallback = handler instanceof IItemHandlerModifiable modifiable ? Snapshots.itemSlots(modifiable) : null;
    }

    private boolean prepare(TransactionContext transaction) {
        return Snapshots.prepare(handler, transaction, fallback);
    }

    @Override
    public int getSlotCount() {
        return handler.getSlots();
    }

    @Override
    public SingleSlotStorage<ItemVariant> getSlot(int slot) {
        return new Slot(slot);
    }

    @Override
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        long inserted = 0;
        for (int i = 0; i < handler.getSlots() && inserted < maxAmount; i++) {
            inserted += insertSlot(i, resource, maxAmount - inserted, transaction);
        }
        return inserted;
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        long extracted = 0;
        for (int i = 0; i < handler.getSlots() && extracted < maxAmount; i++) {
            extracted += extractSlot(i, resource, maxAmount - extracted, transaction);
        }
        return extracted;
    }

    @Override
    public Iterator<StorageView<ItemVariant>> iterator() {
        List<StorageView<ItemVariant>> views = new ArrayList<>(handler.getSlots());
        for (int i = 0; i < handler.getSlots(); i++) {
            views.add(new Slot(i));
        }
        return views.iterator();
    }

    private long insertSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext transaction) {
        if (maxAmount <= 0) {
            return 0;
        }
        ItemStack probe = resource.toStack(1);
        // Cheap check first so we don't snapshot for slots that can't take the item.
        if (!handler.isItemValid(slot, probe) || !handler.insertItem(slot, probe, true).isEmpty()) {
            return 0;
        }
        if (!prepare(transaction)) {
            return 0;
        }

        int chunkSize = Math.max(1, resource.getItem().getMaxStackSize());
        long inserted = 0;
        while (inserted < maxAmount) {
            int chunk = (int) Math.min(chunkSize, maxAmount - inserted);
            ItemStack remainder = handler.insertItem(slot, resource.toStack(chunk), false);
            int accepted = chunk - remainder.getCount();
            inserted += accepted;
            if (accepted < chunk) {
                break;
            }
        }
        return inserted;
    }

    private long extractSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext transaction) {
        if (maxAmount <= 0 || !resource.matches(handler.getStackInSlot(slot))) {
            return 0;
        }
        if (handler.extractItem(slot, 1, true).isEmpty() || !prepare(transaction)) {
            return 0;
        }

        long extracted = 0;
        while (extracted < maxAmount && resource.matches(handler.getStackInSlot(slot))) {
            int request = (int) Math.min(Integer.MAX_VALUE, maxAmount - extracted);
            ItemStack taken = handler.extractItem(slot, request, false);
            if (taken.isEmpty()) {
                break;
            }
            extracted += taken.getCount();
        }
        return extracted;
    }

    private class Slot implements SingleSlotStorage<ItemVariant> {
        private final int slot;

        Slot(int slot) {
            this.slot = slot;
        }

        @Override
        public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            return insertSlot(slot, resource, maxAmount, transaction);
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            return extractSlot(slot, resource, maxAmount, transaction);
        }

        @Override
        public boolean isResourceBlank() {
            return handler.getStackInSlot(slot).isEmpty();
        }

        @Override
        public ItemVariant getResource() {
            return ItemVariant.of(handler.getStackInSlot(slot));
        }

        @Override
        public long getAmount() {
            return handler.getStackInSlot(slot).getCount();
        }

        @Override
        public long getCapacity() {
            ItemStack stack = handler.getStackInSlot(slot);
            int limit = handler.getSlotLimit(slot);
            return stack.isEmpty() ? limit : Math.min(limit, stack.getMaxStackSize());
        }
    }
}
