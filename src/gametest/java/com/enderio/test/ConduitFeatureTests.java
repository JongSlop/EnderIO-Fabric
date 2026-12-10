package com.enderio.test;

import com.enderio.api.misc.ColorControl;
import com.enderio.conduits.common.conduit.block.ConduitBlockEntity;
import com.enderio.conduits.common.conduit.type.item.ItemConduitData;
import com.enderio.conduits.common.init.ConduitItems;
import com.enderio.conduits.common.init.EIOConduitTypes;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.AttachFace;

import static com.enderio.test.ConduitNetworkTests.conduit;
import static com.enderio.test.ConduitNetworkTests.conduitRow;
import static com.enderio.test.ConduitNetworkTests.configure;

public class ConduitFeatureTests implements FabricGameTest {
    private static int count(GameTestHelper helper, BlockPos chestPos, Item item) {
        var chest = (ChestBlockEntity) helper.getBlockEntity(chestPos);
        int total = 0;
        for (int i = 0; i < chest.getContainerSize(); i++) {
            if (chest.getItem(i).is(item)) total += chest.getItem(i).getCount();
        }
        return total;
    }

    /** Source chest at x=0, conduits x=1..3, target chest at x=4, on row z. */
    private static void itemLine(GameTestHelper helper, Player player, int z, ItemStack upgrade) {
        BlockPos source = new BlockPos(0, 2, z);
        helper.setBlock(source, Blocks.CHEST);
        helper.setBlock(new BlockPos(4, 2, z), Blocks.CHEST);
        ((ChestBlockEntity) helper.getBlockEntity(source)).setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        for (int x = 1; x <= 3; x++) {
            ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.ITEM.get()), new BlockPos(x, 2, z));
        }
        configure(helper, new BlockPos(1, 2, z), Direction.WEST, EIOConduitTypes.ITEM.get(), false, true, ColorControl.GREEN, upgrade);
        configure(helper, new BlockPos(3, 2, z), Direction.EAST, EIOConduitTypes.ITEM.get(), true, false);
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void extractionSpeedUpgradesMultiplyThroughput(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        // Same structure three times; all item networks tick on the same 20-tick schedule.
        itemLine(helper, player, 1, ItemStack.EMPTY);
        itemLine(helper, player, 3, new ItemStack(ConduitItems.EXTRACTION_SPEED_UPGRADE_1.get()));
        itemLine(helper, player, 5, new ItemStack(ConduitItems.EXTRACTION_SPEED_UPGRADE_2.get()));

        helper.runAfterDelay(50, () -> {
            int base = count(helper, new BlockPos(4, 2, 1), Items.COBBLESTONE);
            int tier1 = count(helper, new BlockPos(4, 2, 3), Items.COBBLESTONE);
            int tier2 = count(helper, new BlockPos(4, 2, 5), Items.COBBLESTONE);
            EIOAssert.isTrue(base > 0, "no items moved without an upgrade");
            EIOAssert.equal(helper, base * 2, tier1, "tier 1 upgrade throughput (base " + base + ")");
            EIOAssert.equal(helper, base * 4, tier2, "tier 2 upgrade throughput (base " + base + ")");
            helper.succeed();
        });
    }

    /** One source, two target chests at the ends of a T. */
    private static void roundRobinLayout(GameTestHelper helper, boolean roundRobin) {
        Player player = helper.makeMockPlayer();
        BlockPos source = new BlockPos(0, 2, 2);
        BlockPos targetA = new BlockPos(2, 2, 0);
        BlockPos targetB = new BlockPos(2, 2, 4);
        helper.setBlock(source, Blocks.CHEST);
        helper.setBlock(targetA, Blocks.CHEST);
        helper.setBlock(targetB, Blocks.CHEST);
        ((ChestBlockEntity) helper.getBlockEntity(source)).setItem(0, new ItemStack(Items.COBBLESTONE, 64));

        for (BlockPos pos : new BlockPos[] { new BlockPos(1, 2, 2), new BlockPos(2, 2, 2), new BlockPos(2, 2, 1), new BlockPos(2, 2, 3) }) {
            ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.ITEM.get()), pos);
        }
        configure(helper, new BlockPos(1, 2, 2), Direction.WEST, EIOConduitTypes.ITEM.get(), false, true);
        configure(helper, new BlockPos(2, 2, 1), Direction.NORTH, EIOConduitTypes.ITEM.get(), true, false);
        configure(helper, new BlockPos(2, 2, 3), Direction.SOUTH, EIOConduitTypes.ITEM.get(), true, false);

        ItemConduitData data = conduit(helper, new BlockPos(1, 2, 2)).getBundle().getNodeFor(EIOConduitTypes.ITEM.get()).getConduitData();
        data.compute(Direction.WEST).isRoundRobin = roundRobin;

        helper.runAfterDelay(90, () -> {
            int a = count(helper, targetA, Items.COBBLESTONE);
            int b = count(helper, targetB, Items.COBBLESTONE);
            EIOAssert.isTrue(a + b > 0, "nothing moved");
            if (roundRobin) {
                EIOAssert.isTrue(a > 0 && b > 0, "round robin should feed both targets (got " + a + " / " + b + ")");
            } else {
                EIOAssert.isTrue(a == 0 || b == 0, "without round robin one target should get everything (got " + a + " / " + b + ")");
            }
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 120)
    public void roundRobinSpreadsAcrossTargets(GameTestHelper helper) {
        roundRobinLayout(helper, true);
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 120)
    public void withoutRoundRobinOneTargetGetsEverything(GameTestHelper helper) {
        roundRobinLayout(helper, false);
    }

    /** A chest that is both source and target of the same conduit; the item starts in slot 5. */
    private static void selfFeedLayout(GameTestHelper helper, boolean selfFeed) {
        Player player = helper.makeMockPlayer();
        BlockPos chest = new BlockPos(0, 2, 1);
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(chest, Blocks.CHEST);
        ((ChestBlockEntity) helper.getBlockEntity(chest)).setItem(5, new ItemStack(Items.COBBLESTONE, 4));
        ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.ITEM.get()), pos);
        configure(helper, pos, Direction.WEST, EIOConduitTypes.ITEM.get(), true, true);
        ItemConduitData data = conduit(helper, pos).getBundle().getNodeFor(EIOConduitTypes.ITEM.get()).getConduitData();
        data.compute(Direction.WEST).isSelfFeed = selfFeed;

        helper.runAfterDelay(50, () -> {
            var inventory = (ChestBlockEntity) helper.getBlockEntity(chest);
            EIOAssert.equal(helper, 4, count(helper, chest, Items.COBBLESTONE), "items lost or duplicated");
            boolean moved = inventory.getItem(5).isEmpty();
            EIOAssert.isTrue(moved == selfFeed, selfFeed ? "self feed did not move the item within the chest" : "item moved back into its own chest without self feed");
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 80)
    public void selfFeedReinsertsIntoSameInventory(GameTestHelper helper) {
        selfFeedLayout(helper, true);
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 80)
    public void noSelfFeedLeavesItemsAlone(GameTestHelper helper) {
        selfFeedLayout(helper, false);
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void redstoneChannelsAreSeparate(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos lever = new BlockPos(0, 2, 2);
        BlockPos redLamp = new BlockPos(2, 2, 0);
        BlockPos greenLamp = new BlockPos(2, 2, 4);
        helper.setBlock(lever.below(), Blocks.STONE);
        helper.setBlock(lever, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR).setValue(LeverBlock.POWERED, true));
        helper.setBlock(redLamp, Blocks.REDSTONE_LAMP);
        helper.setBlock(greenLamp, Blocks.REDSTONE_LAMP);

        for (BlockPos pos : new BlockPos[] { new BlockPos(1, 2, 2), new BlockPos(2, 2, 2), new BlockPos(2, 2, 1), new BlockPos(2, 2, 3) }) {
            ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.REDSTONE.get()), pos);
        }
        // The lever feeds the red channel; only the lamp on the red channel may light.
        configure(helper, new BlockPos(1, 2, 2), Direction.WEST, EIOConduitTypes.REDSTONE.get(), false, true, ColorControl.RED, ItemStack.EMPTY);
        configure(helper, new BlockPos(2, 2, 1), Direction.NORTH, EIOConduitTypes.REDSTONE.get(), true, false, ColorControl.RED, ItemStack.EMPTY);
        configure(helper, new BlockPos(2, 2, 3), Direction.SOUTH, EIOConduitTypes.REDSTONE.get(), true, false, ColorControl.GREEN, ItemStack.EMPTY);

        helper.runAfterDelay(40, () -> {
            EIOAssert.isTrue(helper.getBlockState(redLamp).getValue(RedstoneLampBlock.LIT), "red channel lamp not lit");
            EIOAssert.isTrue(!helper.getBlockState(greenLamp).getValue(RedstoneLampBlock.LIT), "green channel lamp lit by a red channel signal");
            helper.succeed();
        });
    }

    /**
     * Facades are switched off upstream (no facade item, ConduitBlock.ENABLE_FACADES = false), so only the stored data
     * can be checked: it must survive saving and reach the client copy of the bundle.
     */
    @GameTest(template = EMPTY_STRUCTURE)
    public void facadeDataSurvivesSaveLoadAndClientCopy(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos pos = new BlockPos(1, 2, 1);
        ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), pos);
        ConduitBlockEntity conduit = conduit(helper, pos);
        conduit.getBundle().setFacade(Blocks.OAK_PLANKS.defaultBlockState(), Direction.NORTH);

        BlockEntity loaded = BlockEntity.loadStatic(conduit.getBlockPos(), conduit.getBlockState(), conduit.saveWithFullMetadata());
        EIOAssert.equal(helper, Blocks.OAK_PLANKS.defaultBlockState(), ((ConduitBlockEntity) loaded).getBundle().getFacade(Direction.NORTH).orElse(null), "facade after reload");
        EIOAssert.equal(helper, Blocks.OAK_PLANKS.defaultBlockState(), conduit.getBundle().deepCopy().getFacade(Direction.NORTH).orElse(null), "facade in the client copy");
        EIOAssert.isTrue(conduit.getBundle().getFacade(Direction.SOUTH).isEmpty(), "facade leaked to another side");
        helper.succeed();
    }
}
