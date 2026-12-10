package com.enderio.core.common.transfer.bridge;

import com.enderio.api.transfer.IItemHandler;
import com.enderio.core.common.transfer.ItemHandlerHelper;
import io.github.fabricators_of_create.porting_lib.transfer.TransferUtil;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Lets EnderIO code use another mod's Fabric item storage as an item handler. "simulate" runs in a transaction
 * that is aborted.
 *
 * For storages without slots, slot i is the i-th non-empty view, and inserting ignores the slot index.
 */
public class StorageItemHandler implements IItemHandler {
    private final Storage<ItemVariant> storage;

    public StorageItemHandler(Storage<ItemVariant> storage) {
        this.storage = storage;
    }

    private List<StorageView<ItemVariant>> views() {
        List<StorageView<ItemVariant>> views = new ArrayList<>();
        for (StorageView<ItemVariant> view : storage.nonEmptyViews()) {
            views.add(view);
        }
        return views;
    }

    private StorageView<ItemVariant> view(int slot) {
        if (storage instanceof SlottedStorage<ItemVariant> slotted) {
            return slot < slotted.getSlotCount() ? slotted.getSlot(slot) : null;
        }
        List<StorageView<ItemVariant>> views = views();
        return slot < views.size() ? views.get(slot) : null;
    }

    @Override
    public int getSlots() {
        if (storage instanceof SlottedStorage<ItemVariant> slotted) {
            return slotted.getSlotCount();
        }
        // Always at least one slot, so callers looping over slots still try to insert.
        return Math.max(1, views().size());
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        StorageView<ItemVariant> view = view(slot);
        if (view == null || view.isResourceBlank()) {
            return ItemStack.EMPTY;
        }
        return view.getResource().toStack((int) Math.min(Integer.MAX_VALUE, view.getAmount()));
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Storage<ItemVariant> target = storage instanceof SlottedStorage<ItemVariant> slotted && slot < slotted.getSlotCount()
            ? slotted.getSlot(slot)
            : storage;
        if (!target.supportsInsertion()) {
            return stack;
        }
        long inserted;
        try (Transaction transaction = TransferUtil.getTransaction()) {
            inserted = target.insert(ItemVariant.of(stack), stack.getCount(), transaction);
            if (!simulate) {
                transaction.commit();
            }
        }
        return inserted >= stack.getCount() ? ItemStack.EMPTY : ItemHandlerHelper.copyStackWithSize(stack, stack.getCount() - (int) inserted);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        StorageView<ItemVariant> view = view(slot);
        if (amount <= 0 || view == null || view.isResourceBlank()) {
            return ItemStack.EMPTY;
        }
        ItemVariant resource = view.getResource();
        long extracted;
        try (Transaction transaction = TransferUtil.getTransaction()) {
            extracted = view.extract(resource, Math.min(amount, resource.getItem().getMaxStackSize()), transaction);
            if (!simulate) {
                transaction.commit();
            }
        }
        return extracted == 0 ? ItemStack.EMPTY : resource.toStack((int) extracted);
    }

    @Override
    public int getSlotLimit(int slot) {
        StorageView<ItemVariant> view = view(slot);
        return view == null ? 64 : (int) Math.min(Integer.MAX_VALUE, view.getCapacity());
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return true;
    }
}
