package com.enderio.test;

import com.enderio.api.conduit.ConduitType;
import com.enderio.api.misc.ColorControl;
import com.enderio.api.misc.RedstoneControl;
import com.enderio.conduits.common.conduit.block.ConduitBlockEntity;
import com.enderio.conduits.common.conduit.connection.DynamicConnectionState;
import com.enderio.conduits.common.init.ConduitItems;
import com.enderio.conduits.common.init.EIOConduitTypes;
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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

public class ConduitNetworkTests implements FabricGameTest {
    /**
     * A real right-click on a block face: goes through ServerPlayerGameMode like a click from a client, so
     * onItemUseFirst, Block.use and Item.useOn run in vanilla's order (with every mod's hooks).
     */
    static net.minecraft.world.InteractionResult rightClick(GameTestHelper helper, net.minecraft.server.level.ServerPlayer player, ItemStack stack, BlockPos pos, Direction face) {
        BlockPos abs = helper.absolutePos(pos);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(abs).relative(face, 0.5), face, abs, false);
        return player.gameMode.useItemOn(player, helper.getLevel(), stack, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
    }

    static ConduitBlockEntity conduit(GameTestHelper helper, BlockPos pos) {
        return (ConduitBlockEntity) helper.getBlockEntity(pos);
    }

    /** A row of conduits from {@code from} to {@code to} (inclusive) along +x. */
    static void conduitRow(GameTestHelper helper, Player player, Item conduitItem, int y, int fromX, int toX) {
        for (int x = fromX; x <= toX; x++) {
            ConduitTests.placeConduit(helper, player, new ItemStack(conduitItem), new BlockPos(x, y, 1));
        }
    }

    /** What the conduit GUI does: set one side of one conduit type to insert and/or extract, always active. */
    static void configure(GameTestHelper helper, BlockPos pos, Direction side, ConduitType<?> type, boolean insert, boolean extract) {
        configure(helper, pos, side, type, insert, extract, ColorControl.GREEN, ItemStack.EMPTY);
    }

    /** Full form: channel for insert/extract and an extraction upgrade item. */
    static void configure(GameTestHelper helper, BlockPos pos, Direction side, ConduitType<?> type, boolean insert, boolean extract,
        ColorControl channel, ItemStack upgrade) {
        conduit(helper, pos).handleConnectionStateUpdate(side, type, new DynamicConnectionState(
            insert, channel, extract, channel, RedstoneControl.ALWAYS_ACTIVE, ColorControl.RED,
            ItemStack.EMPTY, ItemStack.EMPTY, upgrade));
    }

    private static Object graphOf(GameTestHelper helper, BlockPos pos, ConduitType<?> type) {
        return conduit(helper, pos).getBundle().getNodeForTypeExact(type).getGraph();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 600)
    public void itemConduitMovesItemsBetweenChests(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos source = new BlockPos(0, 2, 1);
        BlockPos target = new BlockPos(4, 2, 1);
        helper.setBlock(source, Blocks.CHEST);
        helper.setBlock(target, Blocks.CHEST);
        ((ChestBlockEntity) helper.getBlockEntity(source)).setItem(0, new ItemStack(Items.COBBLESTONE, 10));

        conduitRow(helper, player, ConduitItems.ITEM.get(), 2, 1, 3);
        configure(helper, new BlockPos(1, 2, 1), Direction.WEST, EIOConduitTypes.ITEM.get(), false, true);
        configure(helper, new BlockPos(3, 2, 1), Direction.EAST, EIOConduitTypes.ITEM.get(), true, false);

        helper.succeedWhen(() -> {
            var chest = (ChestBlockEntity) helper.getBlockEntity(target);
            int moved = 0;
            for (int i = 0; i < chest.getContainerSize(); i++) {
                if (chest.getItem(i).is(Items.COBBLESTONE)) {
                    moved += chest.getItem(i).getCount();
                }
            }
            EIOAssert.equal(helper, 10, moved, "cobblestone in the target chest");
            EIOAssert.isTrue(((ChestBlockEntity) helper.getBlockEntity(source)).isEmpty(), "source chest not emptied");
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 600)
    public void fluidConduitMovesFluidBetweenTanks(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos source = new BlockPos(0, 2, 1);
        BlockPos target = new BlockPos(4, 2, 1);
        helper.setBlock(source, MachineBlocks.FLUID_TANK.get());
        helper.setBlock(target, MachineBlocks.FLUID_TANK.get());
        Storage<FluidVariant> sourceTank = FluidStorage.SIDED.find(helper.getLevel(), helper.absolutePos(source), Direction.UP);
        try (Transaction tx = Transaction.openOuter()) {
            EIOAssert.equal(helper, FluidConstants.BUCKET, sourceTank.insert(FluidVariant.of(Fluids.WATER), FluidConstants.BUCKET, tx), "source fill");
            tx.commit();
        }

        conduitRow(helper, player, ConduitItems.FLUID.get(), 2, 1, 3);
        configure(helper, new BlockPos(1, 2, 1), Direction.WEST, EIOConduitTypes.FLUID.get(), false, true);
        configure(helper, new BlockPos(3, 2, 1), Direction.EAST, EIOConduitTypes.FLUID.get(), true, false);

        helper.succeedWhen(() -> {
            Storage<FluidVariant> targetTank = FluidStorage.SIDED.find(helper.getLevel(), helper.absolutePos(target), Direction.UP);
            EIOAssert.equal(helper, FluidConstants.BUCKET, StorageUtilCompat.amount(targetTank, FluidVariant.of(Fluids.WATER)), "water in the target tank");
            EIOAssert.equal(helper, 0L, StorageUtilCompat.amount(sourceTank, FluidVariant.of(Fluids.WATER)), "water left in the source tank");
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void networksMergeAndSplit(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        var type = EIOConduitTypes.ENERGY.get();
        BlockPos left = new BlockPos(1, 2, 1);
        BlockPos middle = new BlockPos(2, 2, 1);
        BlockPos right = new BlockPos(3, 2, 1);

        ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), left);
        ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), right);
        EIOAssert.isTrue(graphOf(helper, left, type) != graphOf(helper, right, type), "separate conduits share a network");

        ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), middle);
        EIOAssert.isTrue(graphOf(helper, left, type) == graphOf(helper, right, type), "bridged conduits are still separate networks");

        conduit(helper, middle).removeType(type, false);
        helper.runAfterDelay(2, () -> {
            EIOAssert.isTrue(graphOf(helper, left, type) != graphOf(helper, right, type), "network did not split after removing the bridge");
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void oneBlockHoldsSeveralConduitTypes(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos pos = new BlockPos(1, 2, 1);
        ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), pos);
        for (Item item : List.of(ConduitItems.ITEM.get(), ConduitItems.FLUID.get(), ConduitItems.REDSTONE.get())) {
            var type = ((com.enderio.conduits.common.conduit.ConduitBlockItem) item).getType();
            conduit(helper, pos).addType(type, player);
        }
        EIOAssert.equal(helper, 4, conduit(helper, pos).getBundle().getTypes().size(), "conduit types in one block");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void bundleSurvivesSaveAndLoad(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos chest = new BlockPos(0, 2, 1);
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(chest, Blocks.CHEST);
        ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.ITEM.get()), pos);
        conduit(helper, pos).addType(EIOConduitTypes.ENERGY.get(), player);
        configure(helper, pos, Direction.WEST, EIOConduitTypes.ITEM.get(), false, true);

        ConduitBlockEntity original = conduit(helper, pos);
        CompoundTag saved = original.saveWithFullMetadata();
        BlockEntity loaded = BlockEntity.loadStatic(original.getBlockPos(), original.getBlockState(), saved);
        EIOAssert.isTrue(loaded instanceof ConduitBlockEntity, "conduit did not load");
        var bundle = ((ConduitBlockEntity) loaded).getBundle();
        EIOAssert.equal(helper, 2, bundle.getTypes().size(), "types after reload");
        var state = bundle.getConnectionState(Direction.WEST, EIOConduitTypes.ITEM.get());
        EIOAssert.isTrue(state instanceof DynamicConnectionState dynamic && dynamic.isExtract() && !dynamic.isInsert(),
            "extract-only connection lost on reload: " + state);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void redstoneConduitCarriesSignal(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos lever = new BlockPos(0, 2, 1);
        BlockPos lamp = new BlockPos(4, 2, 1);
        helper.setBlock(lever.below(), Blocks.STONE);
        helper.setBlock(lever, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR).setValue(LeverBlock.POWERED, true));
        helper.setBlock(lamp, Blocks.REDSTONE_LAMP);

        conduitRow(helper, player, ConduitItems.REDSTONE.get(), 2, 1, 3);
        configure(helper, new BlockPos(1, 2, 1), Direction.WEST, EIOConduitTypes.REDSTONE.get(), false, true);
        configure(helper, new BlockPos(3, 2, 1), Direction.EAST, EIOConduitTypes.REDSTONE.get(), true, false);

        helper.succeedWhen(() -> EIOAssert.isTrue(helper.getBlockState(lamp).getValue(RedstoneLampBlock.LIT), "lamp not lit by the redstone conduit"));
    }

    /** Upstream 907a9c372: item conduits must never create stacks above the item's max stack size. */
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 800)
    public void itemConduitKeepsStackSizesValid(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos source = new BlockPos(0, 2, 1);
        BlockPos target = new BlockPos(4, 2, 1);
        helper.setBlock(source, Blocks.CHEST);
        helper.setBlock(target, Blocks.CHEST);
        var sourceChest = (ChestBlockEntity) helper.getBlockEntity(source);
        sourceChest.setItem(0, new ItemStack(Items.ENDER_PEARL, 16));
        sourceChest.setItem(1, new ItemStack(Items.ENDER_PEARL, 16));
        sourceChest.setItem(2, new ItemStack(Items.DIAMOND_SWORD));
        sourceChest.setItem(3, new ItemStack(Items.DIAMOND_SWORD));

        conduitRow(helper, player, ConduitItems.ITEM.get(), 2, 1, 3);
        configure(helper, new BlockPos(1, 2, 1), Direction.WEST, EIOConduitTypes.ITEM.get(), false, true);
        configure(helper, new BlockPos(3, 2, 1), Direction.EAST, EIOConduitTypes.ITEM.get(), true, false);

        helper.succeedWhen(() -> {
            var chest = (ChestBlockEntity) helper.getBlockEntity(target);
            int pearls = 0;
            int swords = 0;
            for (int i = 0; i < chest.getContainerSize(); i++) {
                ItemStack stack = chest.getItem(i);
                EIOAssert.isTrue(stack.getCount() <= stack.getMaxStackSize(), "oversized stack in target chest: " + stack);
                if (stack.is(Items.ENDER_PEARL)) pearls += stack.getCount();
                if (stack.is(Items.DIAMOND_SWORD)) swords += stack.getCount();
            }
            EIOAssert.equal(helper, 32, pearls, "ender pearls moved");
            EIOAssert.equal(helper, 2, swords, "swords moved");
        });
    }

    /** Upstream 9c196649c: using a conduit item on a conduit adds the type to that block instead of placing a new one. */
    @GameTest(template = EMPTY_STRUCTURE)
    public void usingConduitOnConduitAddsType(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos pos = new BlockPos(1, 2, 1);
        ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), pos);

        var serverPlayer = helper.makeMockServerPlayerInLevel();
        rightClick(helper, serverPlayer, new ItemStack(ConduitItems.ITEM.get()), pos, Direction.UP);

        EIOAssert.equal(helper, 2, conduit(helper, pos).getBundle().getTypes().size(), "conduit types after using a second conduit on it");
        helper.assertBlockNotPresent(com.enderio.conduits.common.init.ConduitBlocks.CONDUIT.get(), pos.above());
        helper.succeed();
    }

    /** Upstream 18ee1b17b: sneak-wrenching a machine removes it and gives the machine item back. */
    @GameTest(template = EMPTY_STRUCTURE)
    public void sneakWrenchPicksUpMachine(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        var block = MachineBlocks.ALLOY_SMELTER.get();
        helper.setBlock(pos, block);

        var serverPlayer = helper.makeMockServerPlayerInLevel();
        serverPlayer.setShiftKeyDown(true);
        rightClick(helper, serverPlayer, new ItemStack(com.enderio.base.common.init.EIOItems.YETA_WRENCH.get()), pos, Direction.UP);

        helper.assertBlockNotPresent(block, pos);
        // countItem, not contains: the dropped machine carries its block entity NBT.
        EIOAssert.equal(helper, 1, serverPlayer.getInventory().countItem(block.asItem()), "machine items given to the player");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
    public void itemFilterOnlyLetsMatchingItemsThrough(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos source = new BlockPos(0, 2, 1);
        BlockPos target = new BlockPos(4, 2, 1);
        helper.setBlock(source, Blocks.CHEST);
        helper.setBlock(target, Blocks.CHEST);
        var sourceChest = (ChestBlockEntity) helper.getBlockEntity(source);
        sourceChest.setItem(0, new ItemStack(Items.DIRT, 5));
        sourceChest.setItem(1, new ItemStack(Items.COBBLESTONE, 5));

        ItemStack filter = new ItemStack(com.enderio.base.common.init.EIOItems.BASIC_ITEM_FILTER.get());
        new com.enderio.core.common.capability.ItemFilterCapability(filter, 5).setEntry(0, new ItemStack(Items.COBBLESTONE));

        conduitRow(helper, player, ConduitItems.ITEM.get(), 2, 1, 3);
        conduit(helper, new BlockPos(1, 2, 1)).handleConnectionStateUpdate(Direction.WEST, EIOConduitTypes.ITEM.get(), new DynamicConnectionState(
            false, ColorControl.GREEN, true, ColorControl.GREEN, RedstoneControl.ALWAYS_ACTIVE, ColorControl.RED,
            ItemStack.EMPTY, filter, ItemStack.EMPTY));
        configure(helper, new BlockPos(3, 2, 1), Direction.EAST, EIOConduitTypes.ITEM.get(), true, false);

        helper.runAfterDelay(300, () -> {
            var chest = (ChestBlockEntity) helper.getBlockEntity(target);
            int cobble = 0;
            int dirt = 0;
            for (int i = 0; i < chest.getContainerSize(); i++) {
                if (chest.getItem(i).is(Items.COBBLESTONE)) cobble += chest.getItem(i).getCount();
                if (chest.getItem(i).is(Items.DIRT)) dirt += chest.getItem(i).getCount();
            }
            EIOAssert.equal(helper, 5, cobble, "filtered-in cobblestone moved");
            EIOAssert.equal(helper, 0, dirt, "filtered-out dirt moved");
            helper.succeed();
        });
    }
}
