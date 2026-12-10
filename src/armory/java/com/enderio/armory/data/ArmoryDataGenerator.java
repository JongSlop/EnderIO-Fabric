package com.enderio.armory.data;

import com.enderio.armory.data.loot.ArmoryChestLoot;
import com.enderio.armory.common.item.darksteel.upgrades.direct.DirectUpgradeLootCondition;
import com.enderio.armory.common.item.darksteel.upgrades.direct.DirectUpgradeLootModifier;
import io.github.fabricators_of_create.porting_lib.loot.IGlobalLootModifier;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import com.enderio.armory.data.recipe.ItemRecipeProvider;
import com.enderio.armory.data.tags.ArmoryBlockTagsProvider;
import com.enderio.base.common.event.EIOChestLootEvent;
import com.enderio.core.data.EnderIODataModule;
import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class ArmoryDataGenerator implements EnderIODataModule {
    @Override
    public void addProviders(FabricDataGenerator.Pack pack, ExistingFileHelper existingFileHelper) {
        EIOChestLootEvent.EVENT.register(ArmoryChestLoot::OnChestLootEvent);

        pack.addProvider((FabricDataOutput output) -> new ItemRecipeProvider(output));
        pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new ArmoryBlockTagsProvider(output, registries));
    }

    @Override
    public void addLootModifiers(BiConsumer<String, IGlobalLootModifier> add) {
        add.accept("direct_upgrade", new DirectUpgradeLootModifier(new LootItemCondition[] { new DirectUpgradeLootCondition() }));
    }
}
