package com.enderio.conduits.common.redstone;

import io.github.fabricators_of_create.porting_lib.util.NetworkHooks;
import com.enderio.api.capability.MultiCapabilityProvider;
import com.enderio.api.capability.IMultiCapabilityItem;
import com.enderio.api.filter.ResourceFilter;
import com.enderio.base.common.init.EIOCapabilities;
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
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.enderio.api.capability.Capability;
import com.enderio.api.capability.ICapabilityProvider;
import io.github.fabricators_of_create.porting_lib.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

public class RedstoneFilterItem extends Item implements IMultiCapabilityItem {

    @Nullable
    private final Supplier<MenuType<?>> menu;

    private final Function<ItemStack, ResourceFilter> filterFactory;

    public RedstoneFilterItem(Properties pProperties, Function<ItemStack, ResourceFilter> filterFactory, @Nullable Supplier<MenuType<?>> menu) {
        super(pProperties);
        this.menu = menu;
        this.filterFactory = filterFactory;
    }

    @Override
    public MultiCapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt, MultiCapabilityProvider provider) {
        provider.add(EIOCapabilities.FILTER, LazyOptional.of(() -> filterFactory.apply(stack)));
        return provider;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        if (pPlayer instanceof ServerPlayer serverPlayer && menu != null) {
            openMenu(serverPlayer);
        }
        return super.use(pLevel, pPlayer, pUsedHand);
    }

    private void openMenu(ServerPlayer player) {
        NetworkHooks.openScreen(player, new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return player.getMainHandItem().getHoverName();
            }

            @Override
            public AbstractContainerMenu createMenu(int pContainerId, Inventory pInventory, Player pPlayer) {
                // Registrate menus are extended types, which refuse the plain create(); their factories read no extra data.
                return ((net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType<?>) menu.get())
                    .create(pContainerId, pInventory, net.fabricmc.fabric.api.networking.v1.PacketByteBufs.empty());
            }
        });
    }
}
