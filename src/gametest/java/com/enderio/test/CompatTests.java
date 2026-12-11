package com.enderio.test;

import com.enderio.api.misc.ColorControl;
import com.enderio.api.misc.RedstoneControl;
import com.enderio.conduits.common.conduit.block.ConduitBlockEntity;
import com.enderio.conduits.common.conduit.connection.DynamicConnectionState;
import com.enderio.conduits.common.init.ConduitItems;
import com.enderio.conduits.common.init.EIOConduitTypes;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;

import java.lang.reflect.Method;

/**
 * Integrations with other mods, checked through those mods' own lookups. Skipped when the mod isn't loaded.
 */
public class CompatTests implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void computerCraftReadsBundledRedstoneFromConduit(GameTestHelper helper) throws ReflectiveOperationException {
        if (!FabricLoader.getInstance().isModLoaded("computercraft")) {
            helper.succeed();
            return;
        }
        // CC:Tweaked's own query, the same one a computer next to the conduit makes.
        Method getOutput = Class.forName("dan200.computercraft.impl.BundledRedstone").getMethod("getOutput", Level.class, BlockPos.class, Direction.class);

        var player = helper.makeMockPlayer();
        BlockPos lever = new BlockPos(0, 2, 1);
        BlockPos source = new BlockPos(1, 2, 1);
        BlockPos output = new BlockPos(2, 2, 1);
        helper.setBlock(lever.below(), Blocks.STONE);
        helper.setBlock(lever, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR).setValue(LeverBlock.POWERED, true));
        ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.REDSTONE.get()), source);
        ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.REDSTONE.get()), output);
        // A real computer, so the conduit actually connects on that side.
        helper.setBlock(output.east(), BuiltInRegistries.BLOCK.get(new ResourceLocation("computercraft", "computer_normal")));

        // Lever signal goes in on the green channel; the conduit's east side outputs to where a computer would be.
        setState(helper, source, Direction.WEST, false, true);
        setState(helper, output, Direction.EAST, true, false);

        helper.succeedWhen(() -> {
            int bundled;
            try {
                bundled = (int) getOutput.invoke(null, helper.getLevel(), helper.absolutePos(output), Direction.EAST);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
            int direct = com.enderio.conduits.common.integrations.cctweaked.EIOBundledRedstoneProvider.INSTANCE
                .getBundledRedstoneOutput(helper.getLevel(), helper.absolutePos(output), Direction.EAST);
            var data = ((ConduitBlockEntity) helper.getBlockEntity(output)).getBundle().getNodeFor(EIOConduitTypes.REDSTONE.get()).getConduitData();
            EIOAssert.isTrue(bundled > 0 && (bundled & (1 << DyeColor.GREEN.getId())) != 0,
                "computer sees bundled signal " + Integer.toBinaryString(Math.max(bundled, 0)) + ", expected the green bit (provider directly: "
                    + direct + ", green active: " + data.isActive(ColorControl.GREEN) + ")");
        });
    }

    private static void setState(GameTestHelper helper, BlockPos pos, Direction side, boolean insert, boolean extract) {
        ((ConduitBlockEntity) helper.getBlockEntity(pos)).handleConnectionStateUpdate(side, EIOConduitTypes.REDSTONE.get(), new DynamicConnectionState(
            insert, ColorControl.GREEN, extract, ColorControl.GREEN, RedstoneControl.ALWAYS_ACTIVE, ColorControl.RED,
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY));
    }

    // region Tech Reborn and Tom's Simple Storage (present in the runGametestCompat run)

    private static net.minecraft.world.level.block.Block block(String id) {
        return BuiltInRegistries.BLOCK.get(new ResourceLocation(id));
    }

    private static team.reborn.energy.api.EnergyStorage energyAt(GameTestHelper helper, BlockPos pos, Direction side) {
        return team.reborn.energy.api.EnergyStorage.SIDED.find(helper.getLevel(), helper.absolutePos(pos), side);
    }

    /** Sets a block's own "facing" property, whatever property class the mod uses for it. */
    @SuppressWarnings("unchecked")
    private static net.minecraft.world.level.block.state.BlockState withFacing(net.minecraft.world.level.block.state.BlockState state, Direction facing) {
        var property = (net.minecraft.world.level.block.state.properties.Property<Direction>) state.getBlock().getStateDefinition().getProperty("facing");
        EIOAssert.isTrue(property != null, state.getBlock() + " has no facing property");
        return state.setValue(property, facing);
    }

    /** A Tech Reborn LV storage unit, filled through its own Team Reborn Energy storage. */
    private static void filledTechRebornBattery(GameTestHelper helper, BlockPos pos, Direction facing) {
        helper.setBlock(pos, withFacing(block("techreborn:low_voltage_su").defaultBlockState(), facing));
        var storage = energyAt(helper, pos, facing.getOpposite());
        EIOAssert.isTrue(storage != null, "TR storage unit exposes no EnergyStorage");
        try (var tx = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter()) {
            long inserted = 0;
            for (int i = 0; i < 100 && inserted < 40_000; i++) {
                inserted += storage.insert(40_000 - inserted, tx);
            }
            EIOAssert.isTrue(inserted > 0, "TR storage unit accepted no energy");
            tx.commit();
        }
    }

    // Regression: tank light level read Porting Lib's FluidType, which is null for Tech Reborn fluids, and crashed rendering.
    @GameTest(template = EMPTY_STRUCTURE)
    public void fluidTankHoldsTechRebornFluid(GameTestHelper helper) {
        if (!FabricLoader.getInstance().isModLoaded("techreborn")) {
            helper.succeed();
            return;
        }
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, com.enderio.machines.common.init.MachineBlocks.FLUID_TANK.get());
        var oil = net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant.of(BuiltInRegistries.FLUID.get(new ResourceLocation("techreborn", "oil")));
        var tank = net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage.SIDED.find(helper.getLevel(), helper.absolutePos(pos), Direction.UP);
        try (var tx = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter()) {
            EIOAssert.equal(helper, net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants.BUCKET, tank.insert(oil, net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants.BUCKET, tx), "oil insert");
            tx.commit();
        }
        var be = (com.enderio.machines.common.blockentity.FluidTankBlockEntity) helper.getBlockEntity(pos);
        EIOAssert.equal(helper, 0, be.getLightEmission(), "oil light level");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 300)
    public void energyConduitCarriesTechRebornPower(GameTestHelper helper) {
        if (!FabricLoader.getInstance().isModLoaded("techreborn")) {
            helper.succeed();
            return;
        }
        var player = helper.makeMockPlayer();
        BlockPos battery = new BlockPos(0, 2, 1);
        BlockPos conduit = new BlockPos(1, 2, 1);
        BlockPos bank = new BlockPos(2, 2, 1);
        // TR storage units only release energy through their front, so it faces the conduit.
        filledTechRebornBattery(helper, battery, Direction.EAST);
        helper.setBlock(bank, com.enderio.machines.common.init.MachineBlocks.CAPACITOR_BANKS.get(com.enderio.machines.common.blockentity.capacitorbank.CapacitorTier.BASIC).get());
        ConduitTests.placeConduit(helper, player, new ItemStack(ConduitItems.ENERGY.get()), conduit);
        ConduitNetworkTests.configure(helper, conduit, Direction.WEST, EIOConduitTypes.ENERGY.get(), false, true);
        ConduitNetworkTests.configure(helper, conduit, Direction.EAST, EIOConduitTypes.ENERGY.get(), true, false);

        helper.succeedWhen(() -> EIOAssert.isTrue(energyAt(helper, bank, Direction.UP).getAmount() > 0, "EnderIO bank got nothing from the Tech Reborn battery"));
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 300)
    public void techRebornCableFeedsEnderIOBank(GameTestHelper helper) {
        if (!FabricLoader.getInstance().isModLoaded("techreborn")) {
            helper.succeed();
            return;
        }
        BlockPos battery = new BlockPos(0, 2, 1);
        BlockPos cable = new BlockPos(1, 2, 1);
        BlockPos bank = new BlockPos(2, 2, 1);
        helper.setBlock(cable, block("techreborn:copper_cable"));
        helper.setBlock(bank, com.enderio.machines.common.init.MachineBlocks.CAPACITOR_BANKS.get(com.enderio.machines.common.blockentity.capacitorbank.CapacitorTier.BASIC).get());
        // Facing the cable: TR storage units output through their front.
        filledTechRebornBattery(helper, battery, Direction.EAST);

        helper.succeedWhen(() -> EIOAssert.isTrue(energyAt(helper, bank, Direction.UP).getAmount() > 0, "EnderIO bank got nothing through the Tech Reborn cable"));
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    public void tomsInventoryConnectorSeesMachineOutput(GameTestHelper helper) {
        if (!FabricLoader.getInstance().isModLoaded("toms_storage")) {
            helper.succeed();
            return;
        }
        BlockPos machine = new BlockPos(1, 2, 1);
        BlockPos connector = new BlockPos(2, 2, 1);
        helper.setBlock(machine, com.enderio.machines.common.init.MachineBlocks.SAG_MILL.get());
        var sagMill = (com.enderio.machines.common.blockentity.base.MachineBlockEntity) helper.getBlockEntity(machine);
        com.enderio.machines.common.blockentity.SagMillBlockEntity.OUTPUT.get(0).setStackInSlot(sagMill, new ItemStack(net.minecraft.world.item.Items.SAND, 7));
        helper.setBlock(connector, block("toms_storage:ts.inventory_connector"));

        helper.succeedWhen(() -> {
            var storage = net.fabricmc.fabric.api.transfer.v1.item.ItemStorage.SIDED.find(helper.getLevel(), helper.absolutePos(connector), Direction.UP);
            EIOAssert.isTrue(storage != null, "Tom's inventory connector exposes no ItemStorage");
            EIOAssert.equal(helper, 7L, StorageUtilCompat.amount(storage, net.fabricmc.fabric.api.transfer.v1.item.ItemVariant.of(net.minecraft.world.item.Items.SAND)),
                "sand from the SAG mill output seen through Tom's connector");
        });
    }

    // endregion
}
