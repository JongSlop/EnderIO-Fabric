package com.enderio.test;

import com.enderio.conduits.common.init.ConduitBlocks;
import com.enderio.conduits.common.init.ConduitItems;
import com.enderio.machines.common.blockentity.capacitorbank.CapacitorTier;
import com.enderio.machines.common.blockentity.solar.SolarPanelTier;
import com.enderio.machines.common.init.MachineBlocks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import team.reborn.energy.api.EnergyStorage;

public class ConduitTests implements FabricGameTest {
    // Long enough for the 200-tick accumulation check.

    /**
     * Places any block item the way a player does: using it on the top face of the block below.
     */
    static void placeAsPlayer(GameTestHelper helper, Player player, ItemStack stack, BlockPos pos) {
        BlockPos support = pos.below();
        if (helper.getBlockState(support).isAir()) {
            helper.setBlock(support, Blocks.STONE);
        }
        BlockPos absSupport = helper.absolutePos(support);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack.copy());
        var hit = new BlockHitResult(Vec3.atCenterOf(absSupport).add(0, 0.5, 0), Direction.UP, absSupport, false);
        player.getItemInHand(InteractionHand.MAIN_HAND).useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
    }

    /**
     * Places a conduit the way a player does: using the conduit item on the top face of a support block.
     */
    static void placeConduit(GameTestHelper helper, Player player, ItemStack conduit, BlockPos pos) {
        BlockPos support = pos.below();
        if (helper.getBlockState(support).isAir()) {
            helper.setBlock(support, Blocks.STONE);
        }
        BlockPos absSupport = helper.absolutePos(support);
        player.setItemInHand(InteractionHand.MAIN_HAND, conduit.copy());
        var hit = new BlockHitResult(Vec3.atCenterOf(absSupport).add(0, 0.5, 0), Direction.UP, absSupport, false);
        player.getItemInHand(InteractionHand.MAIN_HAND).useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        helper.assertBlockPresent(ConduitBlocks.CONDUIT.get(), pos);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "energy_daytime", timeoutTicks = 300)
    public void energyConduitCarriesSolarPower(GameTestHelper helper) {
        conduitIntoBank(helper, CapacitorTier.BASIC);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "energy_daytime", timeoutTicks = 300)
    public void energyConduitFeedsVibrantBank(GameTestHelper helper) {
        conduitIntoBank(helper, CapacitorTier.VIBRANT);
    }

    private static void conduitIntoBank(GameTestHelper helper, CapacitorTier tier) {
        helper.getLevel().setDayTime(6000);
        helper.getLevel().setWeatherParameters(6000, 0, false, false);
        Player player = helper.makeMockPlayer();

        BlockPos solar = new BlockPos(1, 2, 1);
        BlockPos conduitA = new BlockPos(2, 2, 1);
        BlockPos conduitB = new BlockPos(3, 2, 1);
        BlockPos bank = new BlockPos(4, 2, 1);

        helper.setBlock(solar, MachineBlocks.SOLAR_PANELS.get(SolarPanelTier.VIBRANT).get());
        helper.setBlock(bank, MachineBlocks.CAPACITOR_BANKS.get(tier).get());
        placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), conduitA);
        placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), conduitB);

        // Check after a while, not the first moment it holds something: energy must accumulate, not flow back out.
        helper.runAfterDelay(200, () -> {
            EnergyStorage storage = EnergyStorage.SIDED.find(helper.getLevel(), helper.absolutePos(bank), Direction.UP);
            EnergyStorage panel = EnergyStorage.SIDED.find(helper.getLevel(), helper.absolutePos(solar), Direction.UP);
            EIOAssert.isTrue(storage != null && storage.getAmount() > 1000,
                "capacitor bank holds " + (storage == null ? "nothing" : storage.getAmount()) + " after 200 ticks; panel holds " + (panel == null ? "?" : panel.getAmount()));
            helper.succeed();
        });
    }

    /** Panel on top, one conduit, bank below: the layout from a bug report. */
    private static void verticalStack(GameTestHelper helper, boolean panelFirst) {
        helper.getLevel().setDayTime(6000);
        helper.getLevel().setWeatherParameters(6000, 0, false, false);
        Player player = helper.makeMockPlayer();
        BlockPos bank = new BlockPos(1, 2, 1);
        BlockPos conduit = bank.above();
        BlockPos solar = conduit.above();

        player.setPos(helper.absolutePos(bank).getX() + 3.5, helper.absolutePos(bank).getY(), helper.absolutePos(bank).getZ() + 0.5);
        placeAsPlayer(helper, player, new ItemStack(MachineBlocks.CAPACITOR_BANKS.get(CapacitorTier.VIBRANT).get()), bank);
        if (panelFirst) {
            helper.setBlock(solar, MachineBlocks.SOLAR_PANELS.get(SolarPanelTier.VIBRANT).get());
        }
        placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), conduit);
        if (!panelFirst) {
            placeAsPlayer(helper, player, new ItemStack(MachineBlocks.SOLAR_PANELS.get(SolarPanelTier.VIBRANT).get()), solar);
        }
        helper.assertBlockPresent(MachineBlocks.CAPACITOR_BANKS.get(CapacitorTier.VIBRANT).get(), bank);
        helper.assertBlockPresent(MachineBlocks.SOLAR_PANELS.get(SolarPanelTier.VIBRANT).get(), solar);

        helper.runAfterDelay(200, () -> {
            EnergyStorage storage = EnergyStorage.SIDED.find(helper.getLevel(), helper.absolutePos(bank), Direction.UP);
            EIOAssert.isTrue(storage != null && storage.getAmount() > 1000,
                "vibrant bank holds " + (storage == null ? "nothing" : storage.getAmount()) + " after 200 ticks");
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "energy_daytime", timeoutTicks = 300)
    public void verticalPanelConduitBankPanelFirst(GameTestHelper helper) {
        verticalStack(helper, true);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "energy_daytime", timeoutTicks = 300)
    public void verticalPanelConduitBankPanelLast(GameTestHelper helper) {
        verticalStack(helper, false);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "energy_daytime", timeoutTicks = 300)
    public void conduitFirstThenBankThenPanel(GameTestHelper helper) {
        helper.getLevel().setDayTime(6000);
        helper.getLevel().setWeatherParameters(6000, 0, false, false);
        Player player = helper.makeMockPlayer();
        BlockPos bank = new BlockPos(1, 2, 1);
        BlockPos conduit = bank.above();
        BlockPos solar = conduit.above();

        helper.setBlock(bank, Blocks.STONE);
        placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), conduit);
        helper.setBlock(bank, MachineBlocks.CAPACITOR_BANKS.get(CapacitorTier.VIBRANT).get());
        helper.setBlock(solar, MachineBlocks.SOLAR_PANELS.get(SolarPanelTier.VIBRANT).get());

        helper.runAfterDelay(200, () -> {
            EnergyStorage storage = EnergyStorage.SIDED.find(helper.getLevel(), helper.absolutePos(bank), Direction.UP);
            EIOAssert.isTrue(storage != null && storage.getAmount() > 1000,
                "vibrant bank placed under an existing conduit holds " + (storage == null ? "nothing" : storage.getAmount()));
            helper.succeed();
        });
    }
}
