package com.enderio.conduits.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.enderio.EnderIO;
import com.enderio.conduits.common.items.ConduitProbeItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class ConduitProbeOverlay {
    private static final String GUI_LOC = "textures/gui/";
    private static final ResourceLocation MODE_PROBE = EnderIO.loc(GUI_LOC + "probe_probe_overlay.png");
    private static final ResourceLocation MODE_COPY_PASTE = EnderIO.loc(GUI_LOC + "probe_copy_paste_overlay.png");

    public static void register() {
        HudRenderCallback.EVENT.register((guiGraphics, tickDelta) -> renderGuiOverlay(guiGraphics));
    }

    private static void renderGuiOverlay(GuiGraphics guiGraphics) {
        // check if player exists
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        // find if he's holding a probe or not
        ItemStack probeStack;
        if (!player.isHolding(item -> item.getItem() instanceof ConduitProbeItem)) {
            return;
        } else if (player.getMainHandItem().getItem() instanceof ConduitProbeItem probeItem1) {
            probeStack = player.getMainHandItem();
        } else {
            probeStack = player.getOffhandItem();
        }

        int x = (int) Math.min(guiGraphics.guiWidth() - 32, guiGraphics.guiWidth() * 0.99f);
        int y = (int) Math.min(guiGraphics.guiHeight() - 32, guiGraphics.guiHeight() * 0.99f);

        ResourceLocation toRender = switch (ConduitProbeItem.getState(probeStack)) {
            case PROBE -> MODE_PROBE;
            case COPY_PASTE -> MODE_COPY_PASTE;
        };

        guiGraphics.blit(toRender, x, y, 0, 0, 32, 32, 32, 32);
    }
}
