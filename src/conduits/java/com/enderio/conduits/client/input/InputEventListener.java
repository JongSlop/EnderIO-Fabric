package com.enderio.conduits.client.input;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import io.github.fabricators_of_create.porting_lib.event.client.MouseInputEvents;
import com.enderio.EnderIO;
import com.enderio.base.client.input.KeyBindings;
import com.enderio.conduits.common.items.ConduitProbeItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public class InputEventListener {
    public static void register() {
        // Returning true cancels the scroll.
        MouseInputEvents.BEFORE_SCROLL.register((deltaX, deltaY) -> onScroll(deltaY));
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> onKeys());
    }

    private static boolean onScroll(double scrollDelta) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        
        ItemStack heldMainHand = player.getMainHandItem();
        ItemStack heldOffHand = player.getOffhandItem();
        
        if (Math.abs(scrollDelta) > 0 && player.isShiftKeyDown()) {
            boolean cancelScroll = false;
            if (heldMainHand.getItem() instanceof ConduitProbeItem) {
                ConduitProbeItem.switchState(heldMainHand, true);
                cancelScroll = true;
            }
            if (heldOffHand.getItem() instanceof ConduitProbeItem) {
                ConduitProbeItem.switchState(heldOffHand, true);
                cancelScroll = true;
            }
            return cancelScroll;
        }
        return false;
    }
    
    private static void onKeys() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        ItemStack heldMainHand = player.getMainHandItem();
        ItemStack heldOffHand = player.getOffhandItem();
        
        while (KeyBindings.MODE_CHANGE.consumeClick()) {
            if (heldMainHand.getItem() instanceof ConduitProbeItem) {
                ConduitProbeItem.switchState(heldMainHand, true);
            }
            if (heldOffHand.getItem() instanceof ConduitProbeItem) {
                ConduitProbeItem.switchState(heldOffHand, true);
            }
        }
    }
}
