package com.enderio.base.common.item.filter;

import io.github.fabricators_of_create.porting_lib.util.NetworkHooks;
import com.enderio.api.capability.MultiCapabilityProvider;
import com.enderio.api.capability.IMultiCapabilityItem;
import com.enderio.base.common.init.EIOCapabilities;
import com.enderio.base.common.menu.FluidFilterMenu;
import com.enderio.core.common.capability.FluidFilterCapability;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.enderio.api.capability.Capability;
import com.enderio.api.capability.ICapabilityProvider;
import io.github.fabricators_of_create.porting_lib.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FluidFilter extends Item implements IMultiCapabilityItem {

    private final int size;

    public FluidFilter(Properties pProperties, int size) {
        super(pProperties);
        this.size = size;
    }

    @Override
    public MultiCapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt, MultiCapabilityProvider provider) {
        provider.add(EIOCapabilities.FILTER, LazyOptional.of(() -> new FluidFilterCapability(stack, size)));
        return provider;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        if (pPlayer instanceof ServerPlayer serverPlayer) {
            openMenu(serverPlayer);
        }
        return super.use(pLevel, pPlayer, pUsedHand);
    }

    private static void openMenu(ServerPlayer player) {
        NetworkHooks.openScreen(player, new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return player.getMainHandItem().getHoverName();
            }

            @Override
            public AbstractContainerMenu createMenu(int pContainerId, Inventory pInventory, Player pPlayer) {
                return new FluidFilterMenu(pContainerId, pInventory, player.getMainHandItem());
            }
        });
    }
}
