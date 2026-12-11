package com.enderio.base.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.fabricators_of_create.porting_lib.block.PlayerDestroyBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Client half of {@link ServerPlayerGameModeMixin}, so the client predicts the same removal as the server.
 */
@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @WrapWithCondition(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;playerWillDestroy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)V"))
    private boolean enderio$skipWillDestroy(Block block, Level level, BlockPos pos, BlockState state, Player player) {
        return !(block instanceof PlayerDestroyBlock);
    }

    @WrapOperation(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean enderio$onDestroyedByPlayer(Level level, BlockPos pos, BlockState newState, int flags, Operation<Boolean> original) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof PlayerDestroyBlock block && minecraft.player != null) {
            return block.onDestroyedByPlayer(state, level, pos, minecraft.player, minecraft.player.hasCorrectToolForDrops(state), level.getFluidState(pos));
        }
        return original.call(level, pos, newState, flags);
    }
}
