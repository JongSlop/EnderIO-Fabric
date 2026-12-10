package com.enderio.core.client.model;

import net.minecraft.client.renderer.block.model.BakedQuad;

import java.util.Arrays;

/**
 * Edits the vertex data of a vanilla {@link BakedQuad} (block vertex format: 8 ints per vertex).
 */
@FunctionalInterface
public interface IQuadTransformer {
    int STRIDE = 8;
    int POSITION = 0;
    int COLOR = 3;
    int UV0 = 4;
    int UV2 = 6;
    int NORMAL = 7;

    void processInPlace(BakedQuad quad);

    default void processInPlace(Iterable<BakedQuad> quads) {
        for (BakedQuad quad : quads) {
            processInPlace(quad);
        }
    }

    /**
     * Transform a copy, leaving the original untouched.
     */
    default BakedQuad process(BakedQuad quad) {
        BakedQuad copy = copy(quad);
        processInPlace(copy);
        return copy;
    }

    /**
     * Transform copies of every quad.
     */
    default java.util.List<BakedQuad> process(java.util.List<BakedQuad> quads) {
        return quads.stream().map(this::process).toList();
    }

    default IQuadTransformer andThen(IQuadTransformer other) {
        return quad -> {
            processInPlace(quad);
            other.processInPlace(quad);
        };
    }

    static BakedQuad copy(BakedQuad quad) {
        int[] vertices = quad.getVertices();
        return new BakedQuad(Arrays.copyOf(vertices, vertices.length), quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade());
    }
}
