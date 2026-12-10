package com.enderio.core.client.item;

import com.enderio.api.capability.Capabilities;
import com.enderio.core.common.util.EnergyUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import io.github.fabricators_of_create.porting_lib.item.api.client.IItemDecorator;
import com.enderio.api.transfer.TransferCapabilities;

public class EnergyBarDecorator implements IItemDecorator {
    public static final EnergyBarDecorator INSTANCE = new EnergyBarDecorator();

    // TODO: This color is difficult to see
    public static final int BAR_COLOR = 0x00B168E4;

    @Override
    public boolean render(GuiGraphics guiGraphics, Font font, ItemStack stack, int xOffset, int yOffset) {
        // Hide bar if no energy
        if (EnergyUtil.getMaxEnergyStored(stack) <= 0) {
            return false;
        }

        // Determine fill ratio
        float fillRatio = Capabilities.get(stack, TransferCapabilities.ENERGY)
            .map(energyStorage -> 1.0f - (float) energyStorage.getEnergyStored() / (float) energyStorage.getMaxEnergyStored())
            .orElse(0f);

        // Render the bar overlay
        ItemBarRenderer.renderBar(guiGraphics, fillRatio, xOffset, yOffset, 0, BAR_COLOR);
        return false;
    }
}
