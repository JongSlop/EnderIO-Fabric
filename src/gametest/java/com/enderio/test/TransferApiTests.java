package com.enderio.test;

import com.enderio.machines.common.blockentity.capacitorbank.CapacitorTier;
import com.enderio.machines.common.init.MachineBlocks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.material.Fluids;
import team.reborn.energy.api.EnergyStorage;

public class TransferApiTests implements FabricGameTest {
    private static final BlockPos POS = new BlockPos(1, 2, 1);
    private static final FluidVariant WATER = FluidVariant.of(Fluids.WATER);
    private static final FluidVariant LAVA = FluidVariant.of(Fluids.LAVA);

    private static Storage<FluidVariant> fluidAt(GameTestHelper helper, BlockPos pos, Direction side) {
        Storage<FluidVariant> storage = FluidStorage.SIDED.find(helper.getLevel(), helper.absolutePos(pos), side);
        EIOAssert.isTrue(storage != null, "no FluidStorage exposed on side " + side);
        return storage;
    }

    private static EnergyStorage energyAt(GameTestHelper helper, BlockPos pos, Direction side) {
        EnergyStorage storage = EnergyStorage.SIDED.find(helper.getLevel(), helper.absolutePos(pos), side);
        EIOAssert.isTrue(storage != null, "no EnergyStorage exposed on side " + side);
        return storage;
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void fluidTankInsertRollsBack(GameTestHelper helper) {
        helper.setBlock(POS, MachineBlocks.FLUID_TANK.get());
        Storage<FluidVariant> tank = fluidAt(helper, POS, Direction.UP);

        EIOAssert.rollsBack(() -> EIOAssert.contents(tank), tx -> {
            long inserted = tank.insert(WATER, FluidConstants.BUCKET, tx);
            EIOAssert.equal(helper, FluidConstants.BUCKET, inserted, "inserted inside transaction");
        }, "fluid tank insert");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void fluidTankKeepsOddAmountsAndRejectsOtherFluids(GameTestHelper helper) {
        helper.setBlock(POS, MachineBlocks.FLUID_TANK.get());
        Storage<FluidVariant> tank = fluidAt(helper, POS, Direction.UP);

        try (Transaction tx = Transaction.openOuter()) {
            // A bottle is not a whole number of mB: droplets must survive exactly.
            EIOAssert.equal(helper, FluidConstants.BOTTLE, tank.insert(WATER, FluidConstants.BOTTLE, tx), "bottle insert");
            EIOAssert.equal(helper, 0L, tank.insert(LAVA, FluidConstants.BUCKET, tx), "second fluid insert");
            tx.commit();
        }
        EIOAssert.equal(helper, FluidConstants.BOTTLE, StorageUtilCompat.amount(tank, WATER), "stored after commit");

        try (Transaction tx = Transaction.openOuter()) {
            EIOAssert.equal(helper, FluidConstants.BOTTLE, tank.extract(WATER, FluidConstants.BUCKET, tx), "extract clamps to contents");
            tx.commit();
        }
        EIOAssert.equal(helper, 0L, StorageUtilCompat.amount(tank, WATER), "empty after extract");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void fluidTankNestedTransactions(GameTestHelper helper) {
        helper.setBlock(POS, MachineBlocks.FLUID_TANK.get());
        Storage<FluidVariant> tank = fluidAt(helper, POS, Direction.UP);

        try (Transaction outer = Transaction.openOuter()) {
            tank.insert(WATER, FluidConstants.BUCKET, outer);
            try (Transaction inner = outer.openNested()) {
                tank.insert(WATER, FluidConstants.BUCKET, inner);
                inner.abort();
            }
            EIOAssert.equal(helper, FluidConstants.BUCKET, StorageUtilCompat.amount(tank, WATER), "after inner abort");
            outer.commit();
        }
        EIOAssert.equal(helper, FluidConstants.BUCKET, StorageUtilCompat.amount(tank, WATER), "after outer commit");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void capacitorBankEnergyRollsBack(GameTestHelper helper) {
        helper.setBlock(POS, MachineBlocks.CAPACITOR_BANKS.get(CapacitorTier.BASIC).get());
        EnergyStorage bank = energyAt(helper, POS, Direction.UP);
        EIOAssert.isTrue(bank.supportsInsertion(), "capacitor bank must accept energy");

        EIOAssert.rollsBack(bank::getAmount, tx -> EIOAssert.isTrue(bank.insert(1000, tx) > 0, "insert accepted nothing"), "energy insert");

        long accepted;
        try (Transaction tx = Transaction.openOuter()) {
            accepted = bank.insert(1000, tx);
            tx.commit();
        }
        EIOAssert.equal(helper, accepted, bank.getAmount(), "energy after commit");
        helper.succeed();
    }
}
