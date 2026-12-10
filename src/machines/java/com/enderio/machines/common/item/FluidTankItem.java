package com.enderio.machines.common.item;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import io.github.fabricators_of_create.porting_lib.util.LazyOptional;
import io.github.fabricators_of_create.porting_lib.item.CustomMaxCountItem;
import com.enderio.core.common.transfer.FluidHandlerItemStack;
import com.enderio.api.transfer.FluidUnits;
import com.enderio.api.capability.MultiCapabilityProvider;
import com.enderio.api.capability.IMultiCapabilityItem;
import com.enderio.api.capability.Capabilities;
import com.enderio.base.common.lang.EIOLang;
import com.enderio.core.client.item.IAdvancedTooltipProvider;
import com.enderio.core.common.util.TooltipUtil;
import com.enderio.machines.client.rendering.item.FluidTankBEWLR;
import com.enderio.machines.common.MachineNBTKeys;
import com.enderio.machines.common.block.MachineBlock;
import com.enderio.machines.common.blockentity.FluidTankBlockEntity;
import com.enderio.machines.common.io.fluid.MachineFluidHandler;
import com.enderio.machines.common.io.fluid.MachineFluidTank;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import com.enderio.api.transfer.TransferCapabilities;
import com.enderio.api.capability.ICapabilityProvider;
import io.github.fabricators_of_create.porting_lib.common.util.Lazy;
import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class FluidTankItem extends BlockItem implements IAdvancedTooltipProvider, IMultiCapabilityItem, CustomMaxCountItem {

    /** In droplets. */
    protected final long capacity;

    /**
     * @param capacity in droplets
     */
    public FluidTankItem(MachineBlock block, Properties properties, long capacity) {
        super(block, properties);
        this.capacity = capacity;
    }

    @Override
    public int getItemStackLimit(ItemStack stack) {
        return 1;//TODO: when fluid tank entity accepts item stacks of more than 1 in the internalDrain/fill. Remove this method to allow fluid tank items to stack to 64.
    }

    @Override
    public void addCommonTooltips(ItemStack itemStack, @Nullable Player player, List<Component> tooltips) {
        Capabilities.get(itemStack, TransferCapabilities.FLUID_HANDLER_ITEM).ifPresent(iFluidHandlerItem -> {
            if (iFluidHandlerItem instanceof FluidItemStack fluidHandler) {
                if (fluidHandler.getFluid().isEmpty()) {
                    tooltips.add(TooltipUtil.style(EIOLang.TANK_EMPTY_STRING));
                } else {
                    tooltips.add(TooltipUtil.styledWithArgs(EIOLang.FLUID_TANK_TOOLTIP, FluidUnits.formatMb(fluidHandler.getFluid().getAmount()), FluidUnits.formatMb(capacity),
                        FluidVariantAttributes.getName(fluidHandler.getFluid().getType()).getString()));
                }
            }
        });
    }

    @Override
    public MultiCapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt, MultiCapabilityProvider provider) {
        provider.add(TransferCapabilities.FLUID_HANDLER_ITEM, LazyOptional.of(() -> new FluidItemStack(stack, capacity)));
        return provider;
    }

    public class FluidItemStack extends FluidHandlerItemStack {

        /**
         * @param container The container itemStack, data is stored on it directly as NBT.
         * @param capacity  The maximum capacity of this fluid tank.
         */
        public FluidItemStack(@NotNull ItemStack container, long capacity) {
            super(container, capacity);
        }

        @NotNull
        public FluidStack getFluid() {
            CompoundTag itemTag = container.getTag();
            if (itemTag == null) {
                return FluidStack.EMPTY;
            }

            if (!itemTag.contains(BLOCK_ENTITY_TAG)) {
                return FluidStack.EMPTY;
            }
            CompoundTag blockEntityTag = itemTag.getCompound(BLOCK_ENTITY_TAG);

            if (!blockEntityTag.contains(MachineNBTKeys.FLUID)) {
                return FluidStack.EMPTY;
            }
            CompoundTag fluidContainerTag = blockEntityTag.getCompound(MachineNBTKeys.FLUID);

            // Support old NBT type.
            if (fluidContainerTag.contains(MachineFluidHandler.TANKS)) {
                ListTag tankList = fluidContainerTag.getList(MachineFluidHandler.TANKS, Tag.TAG_COMPOUND);
                if (tankList.isEmpty()) {
                    return FluidStack.EMPTY;
                }

                CompoundTag firstTank = tankList.getCompound(0);
                return FluidStack.loadFluidStackFromNBT(firstTank);
            } else {
                return FluidStack.loadFluidStackFromNBT(blockEntityTag.getCompound(MachineNBTKeys.FLUID));
            }
        }

        protected void setFluid(FluidStack fluid) {
            CompoundTag mainTag = container.getOrCreateTag();

            CompoundTag blockEntityTag;
            if (mainTag.contains(BLOCK_ENTITY_TAG)) {
                blockEntityTag = mainTag.getCompound(BLOCK_ENTITY_TAG);
            } else {
                blockEntityTag = new CompoundTag();
                mainTag.put(BLOCK_ENTITY_TAG, blockEntityTag);
            }

            CompoundTag fluidContainerTag;
            if (blockEntityTag.contains(MachineNBTKeys.FLUID)) {
                fluidContainerTag = blockEntityTag.getCompound(MachineNBTKeys.FLUID);
            } else {
                fluidContainerTag = new CompoundTag();
                fluidContainerTag.putInt(MachineFluidHandler.TANK_LIST_SIZE, 1);
                blockEntityTag.put(MachineNBTKeys.FLUID, fluidContainerTag);
            }

            ListTag tankList;
            if (fluidContainerTag.contains(MachineFluidHandler.TANKS)) {
                tankList = fluidContainerTag.getList(MachineFluidHandler.TANKS, Tag.TAG_COMPOUND);
            } else {
                tankList = new ListTag();
                fluidContainerTag.put(MachineFluidHandler.TANKS, tankList);
            }

            CompoundTag tankTag;
            if (!tankList.isEmpty()) {
                tankTag = tankList.getCompound(0);
            } else {
                tankTag = new CompoundTag();
                tankTag.putLong(MachineFluidTank.Capacity, capacity);
                tankList.add(tankTag);
            }

            fluid.writeToNBT(tankTag);
        }

        @Override
        protected void setContainerToEmpty() {
            CompoundTag tagCompound = container.getTag();
            if (tagCompound != null) {
                CompoundTag blockEntityTag = tagCompound.getCompound(BLOCK_ENTITY_TAG);
                if (blockEntityTag.contains(MachineNBTKeys.FLUID)) {
                    blockEntityTag.remove(MachineNBTKeys.FLUID);
                }
            }
        }
    }
}
