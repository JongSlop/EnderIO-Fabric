package com.enderio.core.client.model;

import com.enderio.core.common.model.ModelData;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * A baked model whose quads depend on block entity data and may span several render layers, as on Forge. Rendering
 * goes through the Fabric Renderer API (Indigo, or Indium with Sodium): every quad is emitted with the blend mode of
 * the layer it was requested for.
 */
public interface IDynamicBakedModel extends BakedModel {
    List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType);

    @Override
    default List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return getQuads(state, side, rand, ModelData.EMPTY, null);
    }

    /**
     * The layers to draw this block in. Defaults to the block's registered layer.
     */
    default ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return ChunkRenderTypeSet.of(ItemBlockRenderTypes.getChunkRenderType(state));
    }

    default TextureAtlasSprite getParticleIcon(ModelData data) {
        return getParticleIcon();
    }

    /**
     * The render types an item is drawn with.
     */
    default List<RenderType> getRenderTypes(ItemStack itemStack, boolean fabulous) {
        return List.of(fabulous ? Sheets.translucentCullBlockSheet() : Sheets.translucentItemSheet());
    }

    /**
     * Models to draw for an item, in order.
     */
    default List<BakedModel> getRenderPasses(ItemStack itemStack, boolean fabulous) {
        return List.of(this);
    }

    @Override
    default boolean isVanillaAdapter() {
        return false;
    }

    @Override
    default void emitBlockQuads(BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, RenderContext context) {
        ModelData data = ModelData.of(blockView.getBlockEntityRenderData(pos));
        QuadEmitter emitter = context.getEmitter();
        for (RenderType renderType : getRenderTypes(state, randomSupplier.get(), data)) {
            RenderMaterial material = material(BlendMode.fromRenderLayer(renderType));
            for (Direction side : DIRECTIONS) {
                for (BakedQuad quad : getQuads(state, side, randomSupplier.get(), data, renderType)) {
                    emitter.fromVanilla(quad, material, side).emit();
                }
            }
        }
    }

    @Override
    default void emitItemQuads(ItemStack stack, Supplier<RandomSource> randomSupplier, RenderContext context) {
        QuadEmitter emitter = context.getEmitter();
        for (BakedModel pass : getRenderPasses(stack, true)) {
            if (!(pass instanceof IDynamicBakedModel dynamicPass)) {
                pass.emitItemQuads(stack, randomSupplier, context);
                continue;
            }
            for (RenderType renderType : dynamicPass.getRenderTypes(stack, true)) {
                RenderMaterial material = material(itemBlendMode(renderType));
                for (Direction side : DIRECTIONS) {
                    for (BakedQuad quad : dynamicPass.getQuads(null, side, randomSupplier.get(), ModelData.EMPTY, renderType)) {
                        emitter.fromVanilla(quad, material, side).emit();
                    }
                }
            }
        }
    }

    /** Every cull face, then null for unculled quads. */
    Direction[] DIRECTIONS = { Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null };

    private static BlendMode itemBlendMode(RenderType renderType) {
        if (renderType == Sheets.translucentCullBlockSheet() || renderType == Sheets.translucentItemSheet()) {
            return BlendMode.TRANSLUCENT;
        }
        if (renderType == Sheets.cutoutBlockSheet()) {
            return BlendMode.CUTOUT;
        }
        if (renderType == Sheets.solidBlockSheet()) {
            return BlendMode.SOLID;
        }
        return BlendMode.fromRenderLayer(renderType);
    }

    private static RenderMaterial material(BlendMode blendMode) {
        Renderer renderer = RendererAccess.INSTANCE.getRenderer();
        return renderer.materialFinder().blendMode(blendMode).find();
    }
}
