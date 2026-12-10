package com.enderio.core.client.model;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

/**
 * Builds a vanilla {@link BakedQuad} vertex by vertex (what Forge's QuadBakingVertexConsumer did).
 * Each vertex needs position, uv, color and normal; call {@link #vertex} four times, then {@link #build}.
 */
public final class QuadBuilder {
    private final int[] vertices = new int[IQuadTransformer.STRIDE * 4];
    private final TextureAtlasSprite sprite;
    private final Direction direction;
    private int tintIndex = -1;
    private boolean shade = true;
    private int index;

    public QuadBuilder(TextureAtlasSprite sprite, Direction direction) {
        this.sprite = sprite;
        this.direction = direction;
    }

    public QuadBuilder tintIndex(int tintIndex) {
        this.tintIndex = tintIndex;
        return this;
    }

    public QuadBuilder shade(boolean shade) {
        this.shade = shade;
        return this;
    }

    public QuadBuilder vertex(double x, double y, double z, float u, float v, float r, float g, float b, float a, float nx, float ny, float nz) {
        if (index >= 4) {
            throw new IllegalStateException("A quad has exactly 4 vertices");
        }
        int offset = index * IQuadTransformer.STRIDE;
        vertices[offset + IQuadTransformer.POSITION] = Float.floatToRawIntBits((float) x);
        vertices[offset + IQuadTransformer.POSITION + 1] = Float.floatToRawIntBits((float) y);
        vertices[offset + IQuadTransformer.POSITION + 2] = Float.floatToRawIntBits((float) z);
        // Vertex color is stored as RGBA bytes, which reads as ABGR in a little-endian int.
        vertices[offset + IQuadTransformer.COLOR] = (toByte(a) << 24) | (toByte(b) << 16) | (toByte(g) << 8) | toByte(r);
        vertices[offset + IQuadTransformer.UV0] = Float.floatToRawIntBits(u);
        vertices[offset + IQuadTransformer.UV0 + 1] = Float.floatToRawIntBits(v);
        vertices[offset + IQuadTransformer.UV2] = 0;
        vertices[offset + IQuadTransformer.NORMAL] = (((byte) (nx * 127)) & 0xFF) | ((((byte) (ny * 127)) & 0xFF) << 8) | ((((byte) (nz * 127)) & 0xFF) << 16);
        index++;
        return this;
    }

    public BakedQuad build() {
        if (index != 4) {
            throw new IllegalStateException("A quad has exactly 4 vertices, got " + index);
        }
        return new BakedQuad(vertices, tintIndex, direction, sprite, shade);
    }

    private static int toByte(float value) {
        return Math.round(Math.max(0, Math.min(1, value)) * 255) & 0xFF;
    }
}
