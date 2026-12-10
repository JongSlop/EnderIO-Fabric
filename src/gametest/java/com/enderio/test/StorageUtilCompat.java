package com.enderio.test;

import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;

final class StorageUtilCompat {
    private StorageUtilCompat() {
    }

    static <T> long amount(Storage<T> storage, T resource) {
        long total = 0;
        for (StorageView<T> view : storage) {
            if (view.getResource().equals(resource)) {
                total += view.getAmount();
            }
        }
        return total;
    }
}
