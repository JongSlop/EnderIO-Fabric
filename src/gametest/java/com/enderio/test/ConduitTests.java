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

    @GameTest(template = EMPTY_STRUCTURE, batch = "energy_daytime")
    public void energyConduitCarriesSolarPower(GameTestHelper helper) {
        helper.getLevel().setDayTime(6000);
        helper.getLevel().setWeatherParameters(6000, 0, false, false);
        Player player = helper.makeMockPlayer();

        BlockPos solar = new BlockPos(1, 2, 1);
        BlockPos conduitA = new BlockPos(2, 2, 1);
        BlockPos conduitB = new BlockPos(3, 2, 1);
        BlockPos bank = new BlockPos(4, 2, 1);

        helper.setBlock(solar, MachineBlocks.SOLAR_PANELS.get(SolarPanelTier.ENERGETIC).get());
        helper.setBlock(bank, MachineBlocks.CAPACITOR_BANKS.get(CapacitorTier.BASIC).get());
        placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), conduitA);
        placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), conduitB);

        helper.succeedWhen(() -> {
            EnergyStorage storage = EnergyStorage.SIDED.find(helper.getLevel(), helper.absolutePos(bank), Direction.UP);
            EIOAssert.isTrue(storage != null && storage.getAmount() > 0, "capacitor bank got no energy through the energy conduits");
        });
    }
}
