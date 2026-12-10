package com.enderio.test;

import com.enderio.EnderIO;
import com.enderio.core.common.model.ModelData;
import com.enderio.core.common.model.ModelDataBlockEntity;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Catch-all: every EnderIO block can be placed, ticked, saved, reloaded and broken without throwing.
 */
public class RegistrySmokeTests {
    private static final BlockPos POS = new BlockPos(1, 2, 1);

    @GameTestGenerator
    public Collection<TestFunction> placeTickBreakEveryBlock() {
        List<TestFunction> tests = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals(EnderIO.MODID)) {
                continue;
            }
            tests.add(new TestFunction("enderio_smoke", "smoke." + id.getPath(), FabricGameTest.EMPTY_STRUCTURE, 100, 0, true,
                helper -> placeTickBreak(helper, block)));
        }
        return tests;
    }

    private static void placeTickBreak(GameTestHelper helper, Block block) {
        BlockState state = block.defaultBlockState();
        helper.setBlock(POS, state);

        BlockEntity be = helper.getBlockEntity(POS);
        if (be != null) {
            assertRoundTrip(helper, be, state);
            // Fabric's BlockEntity.getRenderData() hides an interface default; without an override the model gets no data.
            if (be instanceof ModelDataBlockEntity modelData && !(be.getRenderData() instanceof ModelData)) {
                helper.fail("getRenderData() does not return the model data: " + be.getClass().getName(), POS);
            }
        }

        helper.runAfterDelay(20, () -> {
            helper.destroyBlock(POS);
            // Fluid sources get refilled by their own flowing neighbours, like vanilla water. Air-like blocks
            // (light nodes) are ignored by destroyBlock on purpose.
            if (!(block instanceof LiquidBlock) && !state.isAir()) {
                helper.assertBlockNotPresent(block, POS);
            }
            helper.succeed();
        });
    }

    private static void assertRoundTrip(GameTestHelper helper, BlockEntity be, BlockState state) {
        CompoundTag saved = be.saveWithFullMetadata();
        BlockEntity copy = BlockEntity.loadStatic(be.getBlockPos(), state, saved);
        if (copy == null) {
            helper.fail("Block entity failed to load from its own save data: " + saved, POS);
            return;
        }
        CompoundTag resaved = copy.saveWithFullMetadata();
        if (!saved.equals(resaved)) {
            helper.fail("NBT round trip changed data:\n  " + saved + "\n  " + resaved, POS);
        }
    }
}
