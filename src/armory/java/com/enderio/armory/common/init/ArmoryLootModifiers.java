package com.enderio.armory.common.init;

import io.github.fabricators_of_create.porting_lib.loot.PortingLibLoot;
import com.enderio.EnderIO;
import com.enderio.armory.common.item.darksteel.upgrades.direct.DirectUpgradeLootCondition;
import com.enderio.armory.common.item.darksteel.upgrades.direct.DirectUpgradeLootModifier;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import io.github.fabricators_of_create.porting_lib.loot.IGlobalLootModifier;
import io.github.fabricators_of_create.porting_lib.util.LazyRegistrar;
import net.minecraft.core.registries.BuiltInRegistries;
import io.github.fabricators_of_create.porting_lib.util.RegistryObject;

@SuppressWarnings("unused")
public class ArmoryLootModifiers {
    private static final LazyRegistrar<Codec<? extends IGlobalLootModifier>> SERIALIZERS = LazyRegistrar.create(PortingLibLoot.GLOBAL_LOOT_MODIFIER_SERIALIZERS_KEY, EnderIO.MODID);

    private static final LazyRegistrar<LootItemConditionType> CONDITIONS = LazyRegistrar.create(Registries.LOOT_CONDITION_TYPE, EnderIO.MODID);
    private static final LazyRegistrar<LootItemFunctionType> FUNCTIONS = LazyRegistrar.create(Registries.LOOT_FUNCTION_TYPE, EnderIO.MODID);

    public static RegistryObject<Codec<DirectUpgradeLootModifier>> DIRECT_UPGRADE_SERIALIZER = SERIALIZERS.register("direct_upgrade", DirectUpgradeLootModifier.CODEC);

    public static RegistryObject<LootItemConditionType> DIRECT_UPGRADE_CONDITION = CONDITIONS.register("has_direct_upgrade", () -> DirectUpgradeLootCondition.HAS_DIRECT_UPGRADE);

    public static void register() {
        SERIALIZERS.register();
        CONDITIONS.register();
        FUNCTIONS.register();
    }
}
