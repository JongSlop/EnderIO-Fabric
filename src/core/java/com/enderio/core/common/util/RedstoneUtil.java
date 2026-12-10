package com.enderio.core.common.util;

import io.github.fabricators_of_create.porting_lib.block.ConnectableRedstoneBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class RedstoneUtil {
    private RedstoneUtil() {
    }

    /**
     * Whether redstone wire-like connections attach to this block (Forge's BlockState#canRedstoneConnectTo).
     */
    public static boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
        if (state.getBlock() instanceof ConnectableRedstoneBlock connectable) {
            return connectable.canConnectRedstone(state, level, pos, direction);
        }
        return state.isSignalSource() && direction != null;
    }
}
