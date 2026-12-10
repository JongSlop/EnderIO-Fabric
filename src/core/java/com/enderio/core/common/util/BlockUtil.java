package com.enderio.core.common.util;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockUtil {

    /**
     * Removes a block as if mined by the player. Break events, drops and experience are triggered but Item#mineBlock is
     * not called on the provided tool.
     * @param level the level containing the block to be removed
     * @param player the player mining the block
     * @param tool the tool being used
     * @param pos the position of the block to be removed
     * @return true if the block was removed
     */
    public static boolean removeBlock(Level level, Player player, ItemStack tool, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, pos, state, blockEntity)) {
            PlayerBlockBreakEvents.CANCELED.invoker().onBlockBreakCanceled(level, player, pos, state, blockEntity);
            return false;
        }

        // Same order as ServerPlayerGameMode#destroyBlock.
        state.getBlock().playerWillDestroy(level, pos, state, player);
        boolean removed = level.removeBlock(pos, false);
        if (removed) {
            state.getBlock().destroy(level, pos, state);
            // Drops the items and, through spawnAfterBreak, the experience.
            state.getBlock().playerDestroy(level, player, pos, state, blockEntity, tool);
            PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(level, player, pos, state, blockEntity);
        }
        return removed;
    }
}
