package com.enderio.core.client.model;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Direction;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import static com.enderio.core.client.model.IQuadTransformer.NORMAL;
import static com.enderio.core.client.model.IQuadTransformer.POSITION;
import static com.enderio.core.client.model.IQuadTransformer.STRIDE;
import static com.enderio.core.client.model.IQuadTransformer.UV2;

/**
 * Common {@link IQuadTransformer}s.
 */
public final class QuadTransformers {
    private static final IQuadTransformer EMPTY = quad -> {};

    private QuadTransformers() {
    }

    public static IQuadTransformer empty() {
        return EMPTY;
    }

    /**
     * Apply a transformation to vertex positions and normals.
     */
    public static IQuadTransformer applying(Transformation transform) {
        if (transform.equals(Transformation.identity())) {
            return EMPTY;
        }
        Matrix4f matrix = transform.getMatrix();
        Matrix3f normalMatrix = new Matrix3f(matrix).invert().transpose();
        return quad -> {
            int[] vertices = quad.getVertices();
            for (int i = 0; i < 4; i++) {
                int offset = i * STRIDE + POSITION;
                Vector4f pos = new Vector4f(
                    Float.intBitsToFloat(vertices[offset]),
                    Float.intBitsToFloat(vertices[offset + 1]),
                    Float.intBitsToFloat(vertices[offset + 2]),
                    1);
                matrix.transform(pos);
                if (pos.w != 0 && pos.w != 1) {
                    pos.div(pos.w);
                }
                vertices[offset] = Float.floatToRawIntBits(pos.x);
                vertices[offset + 1] = Float.floatToRawIntBits(pos.y);
                vertices[offset + 2] = Float.floatToRawIntBits(pos.z);

                int normalOffset = i * STRIDE + NORMAL;
                int packed = vertices[normalOffset];
                if ((packed & 0x00FFFFFF) != 0) {
                    Vector3f normal = new Vector3f(
                        ((byte) (packed & 0xFF)) / 127f,
                        ((byte) ((packed >> 8) & 0xFF)) / 127f,
                        ((byte) ((packed >> 16) & 0xFF)) / 127f);
                    normalMatrix.transform(normal);
                    if (normal.lengthSquared() > 0) {
                        normal.normalize();
                    }
                    vertices[normalOffset] = (((byte) (normal.x * 127)) & 0xFF)
                        | ((((byte) (normal.y * 127)) & 0xFF) << 8)
                        | ((((byte) (normal.z * 127)) & 0xFF) << 16)
                        | (packed & 0xFF000000);
                }
            }
            // Fabric renderers take the normal of an axis-aligned quad from its face, so the face must follow the rotation.
            quad.direction = Direction.rotate(matrix, quad.getDirection());
        };
    }

    /**
     * Bake a fixed lightmap value into every vertex. Renderers use the brighter of this and world light.
     */
    public static IQuadTransformer applyingLightmap(int packedLight) {
        return quad -> {
            int[] vertices = quad.getVertices();
            for (int i = 0; i < 4; i++) {
                vertices[i * STRIDE + UV2] = packedLight;
            }
        };
    }

    /**
     * Make the quad glow at the given light level (0-15).
     */
    public static IQuadTransformer settingEmissivity(int emissivity) {
        return applyingLightmap(LightTexture.pack(emissivity, emissivity));
    }
}
