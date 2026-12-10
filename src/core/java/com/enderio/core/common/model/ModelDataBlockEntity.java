package com.enderio.core.common.model;

import net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A block entity that feeds {@link ModelData} to its block model.
 * <p>
 * Implementations must override {@link #getRenderData()} themselves (returning {@link #getModelData()}): Fabric adds
 * that method to {@code BlockEntity}, and a class method wins over this interface's default.
 */
public interface ModelDataBlockEntity extends RenderDataBlockEntity {
    ModelData getModelData();

    @Override
    default Object getRenderData() {
        return getModelData();
    }

    /**
     * Re-render the block on the client so the model picks up new data.
     */
    default void requestModelDataUpdate() {
        BlockEntity self = (BlockEntity) this;
        Level level = self.getLevel();
        if (level != null && level.isClientSide()) {
            level.sendBlockUpdated(self.getBlockPos(), self.getBlockState(), self.getBlockState(), Block.UPDATE_IMMEDIATE);
        }
    }
}
