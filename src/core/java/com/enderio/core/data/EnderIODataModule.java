package com.enderio.core.data;

import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;
import io.github.fabricators_of_create.porting_lib.loot.IGlobalLootModifier;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

import java.util.function.BiConsumer;

/**
 * A module's data generators, listed under the {@code enderio:datagen} entrypoint. Run by EnderIO's datagen entrypoint
 * after the shared Registrate data has been set up.
 */
public interface EnderIODataModule {
    String ENTRYPOINT = "enderio:datagen";

    void addProviders(FabricDataGenerator.Pack pack, ExistingFileHelper existingFileHelper);

    /**
     * Global loot modifiers all share one list file, so modules add theirs to EnderIO's single provider.
     */
    default void addLootModifiers(BiConsumer<String, IGlobalLootModifier> add) {
    }
}
