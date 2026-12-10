package com.enderio.core.client.model;

import com.enderio.core.common.model.ModelData;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Forge added data- and render-type-aware variants of {@link BakedModel} methods; these behave the same for any model.
 */
public final class ModelHelper {
    private ModelHelper() {
    }

    public static List<BakedQuad> getQuads(BakedModel model, @Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data,
        @Nullable RenderType renderType) {
        if (model instanceof IDynamicBakedModel dynamic) {
            return dynamic.getQuads(state, side, rand, data, renderType);
        }
        return model.getQuads(state, side, rand);
    }

    public static ChunkRenderTypeSet getRenderTypes(BakedModel model, BlockState state, RandomSource rand, ModelData data) {
        if (model instanceof IDynamicBakedModel dynamic) {
            return dynamic.getRenderTypes(state, rand, data);
        }
        return ChunkRenderTypeSet.of(ItemBlockRenderTypes.getChunkRenderType(state));
    }

    public static TextureAtlasSprite getParticleIcon(BakedModel model, ModelData data) {
        if (model instanceof IDynamicBakedModel dynamic) {
            return dynamic.getParticleIcon(data);
        }
        return model.getParticleIcon();
    }
}
