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
}
