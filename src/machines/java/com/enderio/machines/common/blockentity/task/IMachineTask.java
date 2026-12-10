package com.enderio.machines.common.blockentity.task;

import net.minecraft.nbt.CompoundTag;
import io.github.fabricators_of_create.porting_lib.core.util.INBTSerializable;

public interface IMachineTask extends INBTSerializable<CompoundTag> {
    void tick();

    float getProgress();

    boolean isCompleted();
}
