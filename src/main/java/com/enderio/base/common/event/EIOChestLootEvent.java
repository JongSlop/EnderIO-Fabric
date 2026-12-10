package com.enderio.base.common.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;

/**
 * Posted during datagen while EnderIO's chest loot tables are built, so other modules can add entries.
 */
public class EIOChestLootEvent {
    public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class, listeners -> event -> {
        for (Listener listener : listeners) {
            listener.onChestLoot(event);
        }
    });

    @FunctionalInterface
    public interface Listener {
        void onChestLoot(EIOChestLootEvent event);
    }

    private final String lootTableName;

    private final LootPool.Builder lootPoolBuilder;

    public EIOChestLootEvent(String lootTableName, LootPool.Builder lootPoolBuilder) {
        this.lootTableName = lootTableName;
        this.lootPoolBuilder = lootPoolBuilder;
    }

    public String getLootTableName() {
        return lootTableName;
    }

    public void add(LootPoolEntryContainer.Builder<?> entriesBuilder) {
        lootPoolBuilder.add(entriesBuilder);
    }
}
