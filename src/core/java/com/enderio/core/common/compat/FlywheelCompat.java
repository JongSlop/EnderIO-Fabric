package com.enderio.core.common.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

public class FlywheelCompat {

    /**
     * The block entity at pos if one already exists; never creates one or loads a chunk (Forge's getExistingBlockEntity).
     * Safe to call from lighting and rendering code.
     */
    @Nullable
    public static BlockEntity getExistingBlockEntity(BlockGetter level, BlockPos pos) {
        if (level instanceof Level realLevel) {
            // getChunkNow never blocks and returns null off the server thread, like Forge. getChunkAt would
            // deadlock when the light engine calls this during shutdown.
            LevelChunk chunk = realLevel.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
            return chunk == null ? null : chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
        }
        if (level instanceof LevelChunk chunk) {
            return chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
        }
        return level.getBlockEntity(pos);
    }
}
