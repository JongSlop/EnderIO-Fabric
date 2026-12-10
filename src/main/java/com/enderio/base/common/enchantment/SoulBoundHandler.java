package com.enderio.base.common.enchantment;

import com.enderio.base.common.init.EIOEnchantments;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

//TODO testing against graves and other mods
public class SoulBoundHandler {
    /** Soulbound items taken out of a dying player's inventory, handed back on respawn. */
    private static final Map<UUID, List<ItemStack>> KEPT_ITEMS = new ConcurrentHashMap<>();

    public static void register() {
        ServerPlayerEvents.COPY_FROM.register(SoulBoundHandler::reviveHandler);
    }

    /**
     * Called (through PlayerMixin) right before a dying player's inventory is dropped.
     */
    public static void keepSoulboundItems(Player player) {
        if (!(player instanceof ServerPlayer) || player instanceof FakePlayer) {
            return;
        }
        if (player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
            return;
        }

        List<ItemStack> kept = new ArrayList<>();
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack item = inventory.getItem(i);
            if (!item.isEmpty() && isSoulBound(item)) {
                kept.add(item);
                inventory.setItem(i, ItemStack.EMPTY);
            }
        }
        if (!kept.isEmpty()) {
            KEPT_ITEMS.computeIfAbsent(player.getUUID(), uuid -> new ArrayList<>()).addAll(kept);
        }
    }

    private static void reviveHandler(ServerPlayer original, ServerPlayer revived, boolean alive) {
        List<ItemStack> kept = KEPT_ITEMS.remove(original.getUUID());
        if (alive || kept == null) {
            return;
        }
        //TODO More detailed and better item recovery.
        for (ItemStack item : kept) {
            if (!revived.addItem(item)) {
                revived.drop(item, false);
            }
        }
    }

    public static boolean isSoulBound(ItemStack item) {
        return EnchantmentHelper.getItemEnchantmentLevel(EIOEnchantments.SOULBOUND.get(), item) > 0;
    }
}
