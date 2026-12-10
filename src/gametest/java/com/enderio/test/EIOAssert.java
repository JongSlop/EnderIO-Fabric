package com.enderio.test;

import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class EIOAssert {
    private EIOAssert() {
    }

    public static void equal(GameTestHelper helper, Object expected, Object actual, String what) {
        if (!Objects.equals(expected, actual)) {
            throw new GameTestAssertException(what + ": expected " + expected + " but was " + actual);
        }
    }

    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new GameTestAssertException(message);
        }
    }

    /**
     * Runs {@code op} inside a transaction that is then aborted, and checks {@code state} reads the same before and after.
     * {@code op} must report whether it actually moved something, so a no-op cannot pass by accident.
     */
    public static <S> void rollsBack(Supplier<S> state, Consumer<Transaction> op, String what) {
        S before = state.get();
        try (Transaction tx = Transaction.openOuter()) {
            op.accept(tx);
            isTrue(!Objects.equals(before, state.get()), what + ": operation did not change anything inside the transaction");
            tx.abort();
        }
        equal(null, before, state.get(), what + ": state after abort");
    }

    /**
     * Snapshot of every view of a storage, for comparing contents.
     */
    public static <T> List<String> contents(Storage<T> storage) {
        List<String> out = new ArrayList<>();
        for (StorageView<T> view : storage) {
            out.add(view.getResource() + "x" + view.getAmount() + "/" + view.getCapacity());
        }
        return out;
    }
}
