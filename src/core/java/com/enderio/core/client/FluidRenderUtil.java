package com.enderio.core.client;

import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.jetbrains.annotations.Nullable;

/**
 * Fluid sprites and tint colors (what Forge's IClientFluidTypeExtensions gave).
 */
public final class FluidRenderUtil {
    private FluidRenderUtil() {
    }

    @Nullable
    public static TextureAtlasSprite getStillSprite(FluidStack stack) {
        return stack.isEmpty() ? null : FluidVariantRendering.getSprite(stack.getType());
    }

    @Nullable
    public static TextureAtlasSprite getFlowingSprite(FluidStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        TextureAtlasSprite[] sprites = FluidVariantRendering.getSprites(stack.getType());
        return sprites != null && sprites.length > 1 ? sprites[1] : getStillSprite(stack);
    }

    /**
     * ARGB tint, opaque white when the fluid has none.
     */
    public static int getTintColor(FluidStack stack) {
        if (stack.isEmpty()) {
            return 0xFFFFFFFF;
        }
        int color = FluidVariantRendering.getColor(stack.getType());
        // Fabric colors often leave alpha at 0, which means "no alpha given".
        return (color >>> 24) == 0 ? color | 0xFF000000 : color;
    }
}
