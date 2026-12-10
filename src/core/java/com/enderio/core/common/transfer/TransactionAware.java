package com.enderio.core.common.transfer;

import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/**
 * A handler that can take part in Fabric transactions: before the first change in a transaction it records its state,
 * and restores it if the transaction is aborted. Views over another handler delegate to their backing handler, so
 * every view of one inventory shares a single snapshot.
 */
public interface TransactionAware {
    void updateSnapshots(TransactionContext transaction);
}
