package com.enderio.core.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Stand-in for Forge's GUI layers: opens a screen on top of the current one and goes back to it afterwards.
 * Overlay screens should call {@link #renderBelow} first so the screen underneath stays visible.
 */
public final class GuiLayers {
    private static final Deque<Screen> BELOW = new ArrayDeque<>();

    private GuiLayers() {
    }

    public static void push(Screen layer) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null) {
            BELOW.push(minecraft.screen);
        }
        minecraft.setScreen(layer);
    }

    public static void pop() {
        Minecraft.getInstance().setScreen(BELOW.isEmpty() ? null : BELOW.pop());
    }

    @Nullable
    public static Screen below() {
        return BELOW.peek();
    }

    /**
     * Draw the screen under the current layer, without hover effects.
     */
    public static void renderBelow(GuiGraphics guiGraphics, float partialTick) {
        Screen below = below();
        if (below != null) {
            below.render(guiGraphics, -1, -1, partialTick);
        }
    }
}
