package com.enderio.test;

import com.enderio.base.common.config.BaseConfig;
import com.enderio.base.common.handler.TravelHandler;
import com.enderio.base.common.init.EIOItems;
import com.enderio.base.common.travel.TravelSavedData;
import com.enderio.core.common.util.EnergyUtil;
import com.enderio.machines.common.init.MachineBlocks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import team.reborn.energy.api.EnergyStorage;

public class TravelTests implements FabricGameTest {
    private static final BlockPos ANCHOR = new BlockPos(1, 2, 1);

    private static TravelSavedData travel(GameTestHelper helper) {
        return TravelSavedData.getTravelData(helper.getLevel());
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void anchorRegistersAndUnregistersAsTarget(GameTestHelper helper) {
        helper.setBlock(ANCHOR, MachineBlocks.TRAVEL_ANCHOR.get());
        helper.runAfterDelay(2, () -> {
            EIOAssert.isTrue(travel(helper).getTravelTarget(helper.absolutePos(ANCHOR)).isPresent(), "placed anchor is no travel target");
            helper.destroyBlock(ANCHOR);
            helper.runAfterDelay(2, () -> {
                EIOAssert.isTrue(travel(helper).getTravelTarget(helper.absolutePos(ANCHOR)).isEmpty(), "broken anchor is still a travel target");
                helper.succeed();
            });
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void teleportOntoAnchor(GameTestHelper helper) {
        helper.setBlock(ANCHOR, MachineBlocks.TRAVEL_ANCHOR.get());
        var player = helper.makeMockServerPlayerInLevel();
        BlockPos abs = helper.absolutePos(ANCHOR);
        player.teleportTo(abs.getX() + 6.5, abs.getY(), abs.getZ() + 6.5);

        helper.runAfterDelay(2, () -> {
            var target = travel(helper).getTravelTarget(abs).orElseThrow();
            EIOAssert.isTrue(TravelHandler.blockTeleportTo(helper.getLevel(), player, target, false), "teleport refused");
            EIOAssert.isTrue(player.position().distanceTo(Vec3.atBottomCenterOf(abs.above())) < 0.01, "player not standing on the anchor: " + player.position());
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void teleportToBlockedAnchorIsRefused(GameTestHelper helper) {
        helper.setBlock(ANCHOR, MachineBlocks.TRAVEL_ANCHOR.get());
        helper.setBlock(ANCHOR.above(), Blocks.STONE);
        helper.setBlock(ANCHOR.above(2), Blocks.STONE);
        var player = helper.makeMockServerPlayerInLevel();
        BlockPos abs = helper.absolutePos(ANCHOR);
        player.teleportTo(abs.getX() + 6.5, abs.getY(), abs.getZ() + 6.5);
        Vec3 start = player.position();

        helper.runAfterDelay(2, () -> {
            var target = travel(helper).getTravelTarget(abs).orElseThrow();
            EIOAssert.isTrue(!TravelHandler.blockTeleportTo(helper.getLevel(), player, target, false), "teleport into a wall was allowed");
            EIOAssert.equal(helper, start, player.position(), "player moved");
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void staffBlinkUsesEnergy(GameTestHelper helper) {
        // Not the gametest mock player: it always reports isCreative(), and creative blinks are free.
        var player = net.fabricmc.fabric.api.entity.FakePlayer.get(helper.getLevel());
        player.setGameMode(GameType.SURVIVAL);
        BlockPos abs = helper.absolutePos(ANCHOR);
        player.teleportTo(abs.getX() + 0.5, abs.getY(), abs.getZ() + 0.5);
        ItemStack staff = new ItemStack(EIOItems.TRAVEL_STAFF.get());
        EnergyUtil.setFull(staff);
        int full = EnergyUtil.getEnergyStored(staff);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        player.setShiftKeyDown(true);
        player.setXRot(0);
        player.setYRot(0);
        Vec3 start = player.position();

        player.gameMode.useItem(player, helper.getLevel(), staff, InteractionHand.MAIN_HAND);

        ItemStack after = player.getItemInHand(InteractionHand.MAIN_HAND);
        EIOAssert.isTrue(player.position().distanceTo(start) > 2, "staff blink did not move the player");
        EIOAssert.equal(helper, full - BaseConfig.COMMON.ITEMS.TRAVELLING_STAFF_ENERGY_USE.get(), EnergyUtil.getEnergyStored(after), "staff energy after one blink");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void staffChargesThroughTechRebornEnergy(GameTestHelper helper) {
        // A TR Energy charger (or any Fabric mod) fills items through EnergyStorage.ITEM and a ContainerItemContext.
        ContainerItemContext context = ContainerItemContext.withInitial(new ItemStack(EIOItems.TRAVEL_STAFF.get()));
        EnergyStorage storage = EnergyStorage.ITEM.find(context.getItemVariant().toStack(), context);
        EIOAssert.isTrue(storage != null, "travel staff exposes no TR EnergyStorage");
        try (Transaction tx = Transaction.openOuter()) {
            EIOAssert.equal(helper, 5000L, storage.insert(5000, tx), "energy accepted");
            tx.commit();
        }
        ItemVariant charged = context.getItemVariant();
        EIOAssert.equal(helper, 5000, EnergyUtil.getEnergyStored(charged.toStack()), "energy stored in the staff item");
        helper.succeed();
    }
}
