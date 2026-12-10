package com.enderio.test;

import com.enderio.base.common.init.EIOItems;
import com.enderio.machines.common.blockentity.base.PoweredMachineBlockEntity;
import com.enderio.machines.common.init.MachineBlocks;
import com.enderio.machines.common.io.energy.MachineEnergyStorage;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/**
 * Machines fed and emptied through the Fabric Transfer API, the way pipes and other mods use them.
 */
public class MachineRecipeTests implements FabricGameTest {
    private static final BlockPos POS = new BlockPos(1, 2, 1);

    /** Places a machine with a basic capacitor and full energy. */
    private static PoweredMachineBlockEntity poweredMachine(GameTestHelper helper, Block block) {
        helper.setBlock(POS, block);
        var machine = (PoweredMachineBlockEntity) helper.getBlockEntity(POS);
        machine.getInventory().setStackInSlot(machine.getInventoryLayout().getCapacitorSlot(), new ItemStack(EIOItems.BASIC_CAPACITOR.get()));
        var energy = (MachineEnergyStorage) machine.getEnergyStorage();
        energy.setEnergyStored(energy.getMaxEnergyStored());
        EIOAssert.isTrue(energy.getEnergyStored() > 0, "machine with a capacitor has no energy capacity");
        return machine;
    }

    private static Storage<ItemVariant> items(GameTestHelper helper) {
        Storage<ItemVariant> storage = ItemStorage.SIDED.find(helper.getLevel(), helper.absolutePos(POS), Direction.UP);
        EIOAssert.isTrue(storage != null, "machine exposes no ItemStorage");
        return storage;
    }

    private static void insert(GameTestHelper helper, Storage<ItemVariant> storage, Item item, long amount) {
        try (Transaction tx = Transaction.openOuter()) {
            EIOAssert.equal(helper, amount, storage.insert(ItemVariant.of(item), amount, tx), "inserted " + item);
            tx.commit();
        }
    }

    private static void succeedWhenExtractable(GameTestHelper helper, Storage<ItemVariant> storage, Item output, long amount) {
        helper.succeedWhen(() -> {
            try (Transaction tx = Transaction.openOuter()) {
                long extracted = storage.extract(ItemVariant.of(output), amount, tx);
                EIOAssert.equal(helper, amount, extracted, "extractable " + output);
                tx.commit();
            }
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
    public void alloySmelterMakesEnergeticAlloy(GameTestHelper helper) {
        poweredMachine(helper, MachineBlocks.ALLOY_SMELTER.get());
        Storage<ItemVariant> storage = items(helper);
        insert(helper, storage, Items.REDSTONE, 1);
        insert(helper, storage, Items.GOLD_INGOT, 1);
        insert(helper, storage, Items.GLOWSTONE_DUST, 1);
        succeedWhenExtractable(helper, storage, EIOItems.ENERGETIC_ALLOY_INGOT.get(), 1);
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
    public void sagMillGrindsGlassToSand(GameTestHelper helper) {
        poweredMachine(helper, MachineBlocks.SAG_MILL.get());
        Storage<ItemVariant> storage = items(helper);
        insert(helper, storage, Items.GLASS, 1);
        succeedWhenExtractable(helper, storage, Items.SAND, 1);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void outputSlotsRejectInsertion(GameTestHelper helper) {
        poweredMachine(helper, MachineBlocks.SAG_MILL.get());
        Storage<ItemVariant> storage = items(helper);
        try (Transaction tx = Transaction.openOuter()) {
            // A diamond sword is no SAG mill input, so only an output slot could take it, and output slots must refuse it.
            EIOAssert.equal(helper, 0L, storage.insert(ItemVariant.of(Items.DIAMOND_SWORD), 1, tx), "non-input item inserted into a SAG mill");
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    public void machineWithoutEnergyDoesNotCraft(GameTestHelper helper) {
        var machine = poweredMachine(helper, MachineBlocks.SAG_MILL.get());
        ((MachineEnergyStorage) machine.getEnergyStorage()).setEnergyStored(0);
        Storage<ItemVariant> storage = items(helper);
        insert(helper, storage, Items.GLASS, 1);
        helper.runAfterDelay(100, () -> {
            try (Transaction tx = Transaction.openOuter()) {
                EIOAssert.equal(helper, 0L, storage.extract(ItemVariant.of(Items.SAND), 1, tx), "sand made without energy");
            }
            helper.succeed();
        });
    }
}
