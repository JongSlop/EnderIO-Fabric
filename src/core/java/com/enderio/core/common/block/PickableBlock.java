package com.enderio.core.common.block;

import net.fabricmc.fabric.api.block.BlockPickInteractionAware;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Forge's hit-aware pick-block method, routed through Fabric's pick-block hook.
 */
public interface PickableBlock extends BlockPickInteractionAware {
    default ItemStack getCloneItemStack(BlockState state, @Nullable HitResult target, BlockGetter level, BlockPos pos, @Nullable Player player) {
        return ((Block) this).getCloneItemStack(level, pos, state);
    }

    /**
     * Pick-block result for any block state, honouring Fabric's hit-aware hook (Forge's BlockState#getCloneItemStack).
     */
    static ItemStack pick(BlockState state, @Nullable HitResult target, BlockGetter level, BlockPos pos, @Nullable Player player) {
        if (state.getBlock() instanceof BlockPickInteractionAware aware) {
            return aware.getPickedStack(state, level, pos, player, target);
        }
        return state.getBlock().getCloneItemStack(level, pos, state);
    }

    @Override
    default ItemStack getPickedStack(BlockState state, BlockGetter view, BlockPos pos, @Nullable Player player, @Nullable HitResult result) {
        return getCloneItemStack(state, result, view, pos, player);
    }
}
