package com.enderio.base.common.sound;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import io.github.fabricators_of_create.porting_lib.util.LazySoundType;

public class EIOSoundTypes {
    public static final SoundType EMPTY = new LazySoundType(1.0F, 1.0F, () -> SoundEvents.EMPTY, () -> SoundEvents.EMPTY, () -> SoundEvents.EMPTY, () -> SoundEvents.EMPTY, () -> SoundEvents.EMPTY);
}
