package com.enderio.core.client.item;

import com.enderio.api.capability.Capabilities;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import io.github.fabricators_of_create.porting_lib.item.api.client.IItemDecorator;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import com.enderio.api.transfer.TransferCapabilities;

public class FluidBarDecorator implements IItemDecorator {
    public static final FluidBarDecorator INSTANCE = new FluidBarDecorator();

    @Override
    public boolean render(GuiGraphics guiGraphics, Font font, ItemStack stack, int xOffset, int yOffset) {
        Capabilities.get(stack, TransferCapabilities.FLUID_HANDLER_ITEM).ifPresent(handler -> {
            if (handler.getFluidInTank(0).getAmount() <= 0) {
                return;
            }

            float fillRatio = 1.0F - (float) handler.getFluidInTank(0).getAmount() / (float) handler.getTankCapacity(0);
            int tint = FluidVariantRendering.getColor(handler.getFluidInTank(0).getType());

            ItemBarRenderer.renderBar(guiGraphics, fillRatio, xOffset, yOffset, 0, tint);
        });
        return false;
    }
}
