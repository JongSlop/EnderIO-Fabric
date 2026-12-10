package com.enderio.base.common.init;

import io.github.fabricators_of_create.porting_lib.loot.PortingLibLoot;
import com.enderio.EnderIO;
import com.enderio.base.common.enchantment.AutoSmeltModifier;
import com.enderio.base.common.loot.BrokenSpawnerLootModifier;
import com.enderio.base.common.loot.ChestLootModifier;
import com.enderio.base.common.loot.SetLootCapacitorFunction;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import io.github.fabricators_of_create.porting_lib.loot.IGlobalLootModifier;
import io.github.fabricators_of_create.porting_lib.util.LazyRegistrar;
import net.minecraft.core.registries.BuiltInRegistries;
import io.github.fabricators_of_create.porting_lib.util.RegistryObject;

@SuppressWarnings("unused")
public class EIOLootModifiers {
    private static final LazyRegistrar<Codec<? extends IGlobalLootModifier>> SERIALIZERS = LazyRegistrar.create(PortingLibLoot.GLOBAL_LOOT_MODIFIER_SERIALIZERS_KEY, EnderIO.MODID);

    private static final LazyRegistrar<LootItemConditionType> CONDITIONS = LazyRegistrar.create(Registries.LOOT_CONDITION_TYPE, EnderIO.MODID);
    private static final LazyRegistrar<LootItemFunctionType> FUNCTIONS = LazyRegistrar.create(Registries.LOOT_FUNCTION_TYPE, EnderIO.MODID);

    public static RegistryObject<Codec<AutoSmeltModifier>> AUTO_SMELT = SERIALIZERS.register("auto_smelt", AutoSmeltModifier.CODEC);
    public static RegistryObject<Codec<BrokenSpawnerLootModifier>> BROKEN_SPAWNER_SERIALIZER = SERIALIZERS.register("broken_spawner", BrokenSpawnerLootModifier.CODEC);
    public static RegistryObject<Codec<ChestLootModifier>> CHEST_LOOT = SERIALIZERS.register("chest_loot", ChestLootModifier.CODEC);

    public static RegistryObject<LootItemFunctionType> SET_LOOT_CAPACITOR = FUNCTIONS.register("set_loot_capacitor", () -> new LootItemFunctionType(new SetLootCapacitorFunction.Serializer()));

    public static void register() {
        SERIALIZERS.register();
        CONDITIONS.register();
        FUNCTIONS.register();
    }
}
