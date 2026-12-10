package com.enderio.core.common.transfer.bridge;

import com.enderio.api.transfer.IItemHandlerModifiable;
import com.enderio.core.EnderCore;
import com.enderio.core.common.transfer.TransactionAware;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Makes a (non-transactional) EnderIO handler safe to change inside a Fabric transaction.
 */
final class Snapshots {
    private static final Set<Class<?>> WARNED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private Snapshots() {
    }

    /**
     * Prepare {@code handler} for a change in {@code transaction}.
     *
     * @param fallback used when the handler cannot snapshot itself; may be null
     * @return false if the handler can't be rolled back, in which case the caller must not change it
     */
    static boolean prepare(Object handler, TransactionContext transaction, SnapshotParticipant<?> fallback) {
        if (handler instanceof TransactionAware aware) {
            aware.updateSnapshots(transaction);
            return true;
        }
        if (fallback != null) {
            fallback.updateSnapshots(transaction);
            return true;
        }
        if (WARNED.add(handler.getClass())) {
            EnderCore.LOGGER.warn("{} is not transaction-aware; refusing changes through the Fabric Transfer API", handler.getClass().getName());
        }
        return false;
    }

    /**
     * Snapshot of every slot of a modifiable item handler, for handlers that are not {@link TransactionAware}.
     */
    static SnapshotParticipant<ItemStack[]> itemSlots(IItemHandlerModifiable handler) {
        return new SnapshotParticipant<>() {
            @Override
            protected ItemStack[] createSnapshot() {
                ItemStack[] copy = new ItemStack[handler.getSlots()];
                for (int i = 0; i < copy.length; i++) {
                    copy[i] = handler.getStackInSlot(i).copy();
                }
                return copy;
            }

            @Override
            protected void readSnapshot(ItemStack[] snapshot) {
                for (int i = 0; i < snapshot.length && i < handler.getSlots(); i++) {
                    handler.setStackInSlot(i, snapshot[i]);
                }
            }
        };
    }
}
