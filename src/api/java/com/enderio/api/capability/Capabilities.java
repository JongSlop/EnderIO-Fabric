package com.enderio.api.capability;

import io.github.fabricators_of_create.porting_lib.util.LazyOptional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ServiceLoader;

/**
 * Looks up capabilities on block entities, item stacks and entities.
 * EnderIO's own objects answer directly; anything else is reached through the Fabric Transfer API and Team Reborn Energy.
 */
public final class Capabilities {
    private static final Resolver RESOLVER = ServiceLoader.load(Resolver.class, Capabilities.class.getClassLoader()).findFirst().orElseThrow();

    private Capabilities() {
    }

    public static <T> LazyOptional<T> get(@Nullable BlockEntity blockEntity, Capability<T> cap, @Nullable Direction side) {
        if (blockEntity == null || blockEntity.getLevel() == null) {
            return blockEntity instanceof ICapabilityProvider provider ? provider.getCapability(cap, side) : LazyOptional.empty();
        }
        return RESOLVER.getBlock(blockEntity.getLevel(), blockEntity.getBlockPos(), blockEntity, cap, side);
    }

    public static <T> LazyOptional<T> get(@Nullable BlockEntity blockEntity, Capability<T> cap) {
        return get(blockEntity, cap, null);
    }

    public static <T> LazyOptional<T> get(Level level, BlockPos pos, Capability<T> cap, @Nullable Direction side) {
        return RESOLVER.getBlock(level, pos, null, cap, side);
    }

    public static <T> LazyOptional<T> get(ItemStack stack, Capability<T> cap) {
        return stack.isEmpty() ? LazyOptional.empty() : RESOLVER.getItem(stack, cap);
    }

    public static <T> LazyOptional<T> get(@Nullable Entity entity, Capability<T> cap) {
        return entity instanceof ICapabilityProvider provider ? provider.getCapability(cap, null) : LazyOptional.empty();
    }

    /**
     * Implemented in EnderIO core.
     */
    public interface Resolver {
        <T> LazyOptional<T> getBlock(Level level, BlockPos pos, @Nullable BlockEntity blockEntity, Capability<T> cap, @Nullable Direction side);

        <T> LazyOptional<T> getItem(ItemStack stack, Capability<T> cap);
    }
}
