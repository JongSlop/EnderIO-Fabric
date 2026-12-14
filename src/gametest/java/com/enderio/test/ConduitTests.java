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
        // Test chunks far out in the grid may never have had sky light computed; the panel needs it.
        helper.getLevel().getChunkSource().getLightEngine().checkBlock(helper.absolutePos(solar).above());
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

    // Survival placement goes through ServerPlayerGameMode like a real click, and breaking must drop the conduit.
    @GameTest(template = EMPTY_STRUCTURE)
    public void survivalPlaceAndBreakConduit(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos.below(), Blocks.STONE);
        var player = net.fabricmc.fabric.api.entity.FakePlayer.get(helper.getLevel());
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        player.moveTo(abs.getX() + 0.5, abs.getY() - 1.62 + 0.5, abs.getZ() + 2.5);
        player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(abs));
        ItemStack stack = new ItemStack(ConduitItems.ENERGY.get(), 4);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);

        BlockPos absSupport = abs.below();
        player.gameMode.useItemOn(player, helper.getLevel(), stack, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(absSupport).add(0, 0.5, 0), Direction.UP, absSupport, false));
        helper.assertBlockPresent(ConduitBlocks.CONDUIT.get(), pos);
        EIOAssert.equal(helper, 1, ConduitNetworkTests.conduit(helper, pos).getBundle().getTypes().size(), "types after first placement");
        EIOAssert.equal(helper, 3, player.getItemInHand(InteractionHand.MAIN_HAND).getCount(), "stack after first placement");

        // The same conduit on its side places a new one next to it, like any block, and never doubles up in place.
        player.gameMode.useItemOn(player, helper.getLevel(), player.getItemInHand(InteractionHand.MAIN_HAND), InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(abs).relative(Direction.NORTH, 0.5), Direction.NORTH, abs, false));
        EIOAssert.equal(helper, 1, ConduitNetworkTests.conduit(helper, pos).getBundle().getTypes().size(), "types after using the same conduit again");
        helper.assertBlockPresent(ConduitBlocks.CONDUIT.get(), pos.north());
        EIOAssert.equal(helper, 2, player.getItemInHand(InteractionHand.MAIN_HAND).getCount(), "stack after placing a second conduit");

        // A second type joins the bundle; breaking takes out one conduit at a time and drops it.
        ItemStack itemConduit = new ItemStack(ConduitItems.ITEM.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, itemConduit);
        player.gameMode.useItemOn(player, helper.getLevel(), itemConduit, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(abs), Direction.SOUTH, abs, false));
        EIOAssert.equal(helper, 2, ConduitNetworkTests.conduit(helper, pos).getBundle().getTypes().size(), "types after adding an item conduit");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.gameMode.destroyBlock(abs);
        helper.assertBlockPresent(ConduitBlocks.CONDUIT.get(), pos);
        EIOAssert.equal(helper, 1, ConduitNetworkTests.conduit(helper, pos).getBundle().getTypes().size(), "types after breaking one conduit");
        player.gameMode.destroyBlock(abs);
        helper.assertBlockNotPresent(ConduitBlocks.CONDUIT.get(), pos);

        var drops = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(abs).inflate(2));
        EIOAssert.isTrue(drops.stream().anyMatch(drop -> drop.getItem().is(ConduitItems.ENERGY.get())), "no energy conduit dropped: " + drops);
        EIOAssert.isTrue(drops.stream().anyMatch(drop -> drop.getItem().is(ConduitItems.ITEM.get())), "no item conduit dropped: " + drops);
        helper.succeed();
    }

    // Regression: Polymer sends vanilla block entity data packets on every click. They carry the update tag, and loading
    // that as save data emptied the client's conduit bundle (invisible "ghost" conduits on servers).
    @GameTest(template = EMPTY_STRUCTURE)
    public void blockEntityDataPacketKeepsBundle(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        placeConduit(helper, helper.makeMockPlayer(), new ItemStack(ConduitItems.ENERGY.get()), pos);
        var conduit = ConduitNetworkTests.conduit(helper, pos);
        conduit.onDataPacket(null, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(conduit));
        EIOAssert.equal(helper, 1, conduit.getBundle().getTypes().size(), "types after a block entity data packet");
        helper.succeed();
    }

    // Regression: an update tag (sent to one player) marked the value as synced, so other players never got the change.
    @GameTest(template = EMPTY_STRUCTURE)
    public void fullUpdateDoesNotSwallowDelta(GameTestHelper helper) {
        int[] value = {1};
        var slot = new com.enderio.core.common.network.slot.IntegerNetworkDataSlot(() -> value[0], v -> value[0] = v);
        slot.writeBuffer(new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer()));
        value[0] = 2;
        slot.serializeNBT(true);
        EIOAssert.isTrue(slot.needsUpdate(), "change not sent after a full update");
        helper.succeed();
    }
}
