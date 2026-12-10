package com.enderio.base.common.block;

import net.minecraft.resources.ResourceLocation;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import com.enderio.base.common.sound.EIOSoundTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class EIOBlockSetType {
    public static final BlockSetType SILENT = new BlockSetTypeBuilder()
        .openableByHand(true)
        .soundGroup(EIOSoundTypes.EMPTY)
        .doorCloseSound(SoundEvents.EMPTY)
        .doorOpenSound(SoundEvents.EMPTY)
        .trapdoorCloseSound(SoundEvents.EMPTY)
        .trapdoorOpenSound(SoundEvents.EMPTY)
        .pressurePlateClickOffSound(SoundEvents.EMPTY)
        .pressurePlateClickOnSound(SoundEvents.EMPTY)
        .buttonClickOffSound(SoundEvents.EMPTY)
        .buttonClickOnSound(SoundEvents.EMPTY)
        .register(new ResourceLocation("enderio", "block.silent"));
}
