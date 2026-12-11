package com.enderio.base.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.fabricators_of_create.porting_lib.block.PlayerDestroyBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Porting Lib declares {@link PlayerDestroyBlock} but never calls it, so do what Forge does: let the block decide how a
 * player removes it. Conduits use this to remove one conduit from a bundle and drop it.
 */
@Mixin(ServerPlayerGameMode.class)
public class ServerPlayerGameModeMixin {
    @Shadow
    protected ServerLevel level;

    @Shadow
    @Final
    protected ServerPlayer player;

    // onDestroyedByPlayer calls playerWillDestroy itself when it really removes the block.
    @WrapWithCondition(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;playerWillDestroy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)V"))
    private boolean enderio$skipWillDestroy(Block block, Level level, BlockPos pos, BlockState state, Player player) {
        return !(block instanceof PlayerDestroyBlock);
    }

    @WrapOperation(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean enderio$onDestroyedByPlayer(ServerLevel level, BlockPos pos, boolean isMoving, Operation<Boolean> original) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof PlayerDestroyBlock block) {
            return block.onDestroyedByPlayer(state, level, pos, player, player.hasCorrectToolForDrops(state), level.getFluidState(pos));
        }
        return original.call(level, pos, isMoving);
    }
}
