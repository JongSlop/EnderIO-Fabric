package com.enderio.api.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Implement on an item whose stacks expose capabilities. The provider is created fresh for every lookup, so
 * implementations must keep their state in the stack's NBT.
 */
public interface IMultiCapabilityItem {
    @Nullable
    MultiCapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt, MultiCapabilityProvider provider);
}
