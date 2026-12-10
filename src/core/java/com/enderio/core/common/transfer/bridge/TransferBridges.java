package com.enderio.core.common.transfer.bridge;

import com.enderio.api.capability.Capabilities;
import com.enderio.api.capability.Capability;
import com.enderio.api.capability.ICapabilityProvider;
import com.enderio.api.capability.IMultiCapabilityItem;
import com.enderio.api.capability.MultiCapabilityProvider;
import com.enderio.api.transfer.IEnergyStorage;
import com.enderio.api.transfer.IFluidHandler;
import com.enderio.api.transfer.IFluidHandlerItem;
import com.enderio.api.transfer.IItemHandler;
import com.enderio.api.transfer.TransferCapabilities;
import io.github.fabricators_of_create.porting_lib.util.LazyOptional;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;

/**
 * Connects EnderIO's capability-style handlers to the Fabric Transfer API and Team Reborn Energy, both ways.
 */
public final class TransferBridges implements Capabilities.Resolver {
    /** One bridge per handler, so a handler takes part in a transaction through a single snapshot. */
    private static final Map<Object, Object> BRIDGES = Collections.synchronizedMap(new WeakHashMap<>());

    private static boolean registered;

    /**
     * Expose EnderIO block entities and items to other mods. Call once during common init.
     */
    public static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;

        ItemStorage.SIDED.registerFallback((level, pos, state, be, side) ->
            fromProvider(be, TransferCapabilities.ITEM_HANDLER, side, ItemHandlerStorage::new));
        FluidStorage.SIDED.registerFallback((level, pos, state, be, side) ->
            fromProvider(be, TransferCapabilities.FLUID_HANDLER, side, FluidHandlerStorage::new));
        EnergyStorage.SIDED.registerFallback((level, pos, state, be, side) ->
            fromProvider(be, TransferCapabilities.ENERGY, side, EnergyHandlerStorage::new));

        EnergyStorage.ITEM.registerFallback((stack, context) -> {
            if (!(stack.getItem() instanceof IMultiCapabilityItem item) || !ownCapability(stack, TransferCapabilities.ENERGY).isPresent()) {
                return null;
            }
            return new ItemEnergyStorage(context, copy -> ownCapability(copy, TransferCapabilities.ENERGY).orElseThrow(IllegalStateException::new));
        });
        FluidStorage.ITEM.registerFallback((stack, context) -> {
            if (!(stack.getItem() instanceof IMultiCapabilityItem) || !ownCapability(stack, TransferCapabilities.FLUID_HANDLER_ITEM).isPresent()) {
                return null;
            }
            return new ItemFluidStorage(context, copy -> ownCapability(copy, TransferCapabilities.FLUID_HANDLER_ITEM).orElseThrow(IllegalStateException::new));
        });
    }

    @SuppressWarnings("unchecked")
    @Nullable
    private static <H, S> S fromProvider(@Nullable BlockEntity be, Capability<H> cap, @Nullable Direction side, Function<H, S> bridge) {
        if (!(be instanceof ICapabilityProvider provider)) {
            return null;
        }
        H handler = provider.getCapability(cap, side).resolve().orElse(null);
        if (handler == null) {
            return null;
        }
        return (S) BRIDGES.computeIfAbsent(handler, h -> bridge.apply((H) h));
    }

    private static <T> LazyOptional<T> ownCapability(ItemStack stack, Capability<T> cap) {
        if (stack.getItem() instanceof IMultiCapabilityItem item) {
            MultiCapabilityProvider provider = item.initCapabilities(stack, stack.getTag(), new MultiCapabilityProvider());
            if (provider != null) {
                return provider.getCapability(cap, null);
            }
        }
        return LazyOptional.empty();
    }

    // region Resolver: EnderIO first, then other mods through Fabric APIs

    @SuppressWarnings("unchecked")
    @Override
    public <T> LazyOptional<T> getBlock(Level level, BlockPos pos, @Nullable BlockEntity blockEntity, Capability<T> cap, @Nullable Direction side) {
        BlockEntity be = blockEntity != null ? blockEntity : level.getBlockEntity(pos);
        if (be instanceof ICapabilityProvider provider) {
            LazyOptional<T> own = provider.getCapability(cap, side);
            if (own.isPresent()) {
                return own;
            }
        }

        if (cap == TransferCapabilities.ITEM_HANDLER) {
            Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, null, be, side);
            return storage == null ? LazyOptional.empty() : (LazyOptional<T>) LazyOptional.ofObject((IItemHandler) new StorageItemHandler(storage));
        }
        if (cap == TransferCapabilities.FLUID_HANDLER) {
            Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, pos, null, be, side);
            return storage == null ? LazyOptional.empty() : (LazyOptional<T>) LazyOptional.ofObject((IFluidHandler) new StorageFluidHandler(storage));
        }
        if (cap == TransferCapabilities.ENERGY) {
            EnergyStorage storage = EnergyStorage.SIDED.find(level, pos, null, be, side);
            return storage == null ? LazyOptional.empty() : (LazyOptional<T>) LazyOptional.ofObject((IEnergyStorage) new StorageEnergyHandler(storage));
        }
        return LazyOptional.empty();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> LazyOptional<T> getItem(ItemStack stack, Capability<T> cap) {
        LazyOptional<T> own = ownCapability(stack, cap);
        if (own.isPresent()) {
            return own;
        }

        if (cap == TransferCapabilities.ENERGY) {
            // Energy changes are written back into the given stack, like EnderIO's own energy items do.
            StackHolder holder = new StackHolder(stack, true);
            EnergyStorage storage = EnergyStorage.ITEM.find(stack, ContainerItemContext.ofSingleSlot(holder));
            return storage == null ? LazyOptional.empty() : (LazyOptional<T>) LazyOptional.ofObject((IEnergyStorage) new StorageEnergyHandler(storage));
        }
        if (cap == TransferCapabilities.FLUID_HANDLER_ITEM) {
            // Fluid containers may turn into other items (bucket -> water bucket), so work on a copy.
            StackHolder holder = new StackHolder(stack, false);
            Storage<FluidVariant> storage = FluidStorage.ITEM.find(stack, ContainerItemContext.ofSingleSlot(holder));
            return storage == null ? LazyOptional.empty() : (LazyOptional<T>) LazyOptional.ofObject((IFluidHandlerItem) new StorageFluidHandlerItem(storage, holder));
        }
        return LazyOptional.empty();
    }

    // endregion
}
