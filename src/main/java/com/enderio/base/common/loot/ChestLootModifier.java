package com.enderio.base.common.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import io.github.fabricators_of_create.porting_lib.loot.IGlobalLootModifier;
import io.github.fabricators_of_create.porting_lib.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class ChestLootModifier extends LootModifier {

    public static final Supplier<Codec<ChestLootModifier>> CODEC = Suppliers.memoize(() ->
        RecordCodecBuilder.create(inst -> codecStart(inst)
            .and(ResourceLocation.CODEC.fieldOf("loot_table").forGetter(m -> m.lootTable))
            .apply(inst, ChestLootModifier::new)));

    private final ResourceLocation lootTable;

    /**
     * Constructs a LootModifier.
     *
     * @param conditionsIn the ILootConditions that need to be matched before the loot is modified.
     * @param lootTable
     */
    public ChestLootModifier(LootItemCondition[] conditionsIn, ResourceLocation lootTable) {
        super(conditionsIn);
        this.lootTable = lootTable;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        // Get loot table
        var loot = context.getResolver().getLootTable(lootTable);

        // Roll the pools directly, like vanilla's getRandomItemsRaw: Porting Lib applies loot modifiers inside
        // getRandomItemsRaw, and the chest's table id still matches this modifier, so calling it would recurse forever.
        LootContext.VisitedEntry<LootTable> visited = LootContext.createVisitedEntry(loot);
        if (context.pushVisitedElement(visited)) {
            Consumer<ItemStack> consumer = LootItemFunction.decorate(loot.compositeFunction, generatedLoot::add, context);
            for (LootPool pool : loot.pools) {
                pool.addRandomItems(consumer, context);
            }
            context.popVisitedElement(visited);
        }
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
