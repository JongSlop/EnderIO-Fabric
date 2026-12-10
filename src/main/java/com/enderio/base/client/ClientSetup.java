package com.enderio.base.client;

import java.util.concurrent.CompletableFuture;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import io.github.fabricators_of_create.porting_lib.models.geometry.RegisterGeometryLoadersCallback;
import io.github.fabricators_of_create.porting_lib.item.api.client.IItemDecorator;
import io.github.fabricators_of_create.porting_lib.item.api.client.callbacks.ItemDecorationsCallback;
import io.github.fabricators_of_create.porting_lib.event.client.CreateSkullModelsCallback;
import com.enderio.EnderIO;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRenderHandler;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.inventory.InventoryMenu;
import org.jetbrains.annotations.Nullable;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import com.enderio.base.client.model.PaintedBlockGeometry;
import com.enderio.base.client.particle.RangeParticle;
import com.enderio.base.client.renderer.block.EnderSkullRenderer;
import com.enderio.base.client.renderer.glider.ActiveGliderRenderLayer;
import com.enderio.base.client.renderer.item.GlassIconDecorator;
import com.enderio.base.common.block.EnderSkullBlock;
import com.enderio.base.common.init.EIOBlockEntities;
import com.enderio.base.common.init.EIOBlocks;
import com.enderio.base.common.init.EIOItems;
import com.enderio.base.common.init.EIOParticles;
import com.enderio.core.client.item.FluidBarDecorator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ClientSetup {

    public static final Map<Item, BakedModel> GLIDER_MODELS = new HashMap<>();

    public static void register() {
        registerFluidRenderers();

        // Glider models live in models/enderio_glider/<namespace>/<item>.json; load them as extra models.
        PreparableModelLoadingPlugin.register(
            (resourceManager, executor) -> CompletableFuture.supplyAsync(() -> findGliderModels(resourceManager), executor),
            (gliderModels, context) -> {
                context.addModels(gliderModels.keySet());
                context.modifyModelAfterBake().register((model, bakeContext) -> {
                    Item glider = gliderModels.get(bakeContext.id());
                    if (glider != null && model != null) {
                        GLIDER_MODELS.put(glider, model);
                    }
                    return model;
                });
            });

        ItemDecorationsCallback.EVENT.register(decorators -> {
            // Register tools
            addDecorator(decorators, EIOItems.LEVITATION_STAFF.get(), FluidBarDecorator.INSTANCE);
            // Register all glass blocks
            EIOBlocks.GLASS_BLOCKS.values().forEach(blocks -> blocks.getAllBlocks().forEach(block -> addDecorator(decorators, block.get().asItem(), GlassIconDecorator.INSTANCE)));
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                registrationHelper.register(new ActiveGliderRenderLayer(playerRenderer));
            }
        });

        ParticleFactoryRegistry.getInstance().register(EIOParticles.RANGE_PARTICLE.get(), RangeParticle.Provider::new);

        RegisterGeometryLoadersCallback.EVENT.register(loaders -> loaders.put(EnderIO.loc("painted_block"), new PaintedBlockGeometry.Loader()));

        BlockEntityRenderers.register(EIOBlockEntities.ENDER_SKULL.get(), EnderSkullRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(EnderSkullRenderer.ENDER_SKULL, EnderSkullRenderer.EnderSkullModel::createMobHeadLayer);
        CreateSkullModelsCallback.EVENT.register((builder, modelSet) ->
            builder.put(EnderSkullBlock.EIOSkulls.ENDERMAN, new EnderSkullRenderer.EnderSkullModel(modelSet.bakeLayer(EnderSkullRenderer.ENDER_SKULL))));
        SkullBlockRenderer.SKIN_BY_TYPE.put(EnderSkullBlock.EIOSkulls.ENDERMAN, new ResourceLocation("textures/entity/enderman/enderman.png"));
    }

    private static void addDecorator(Map<Item, List<IItemDecorator>> decorators, Item item, IItemDecorator decorator) {
        decorators.computeIfAbsent(item, i -> new ArrayList<>()).add(decorator);
    }

    private static Map<ResourceLocation, Item> findGliderModels(ResourceManager resourceManager) {
        Map<ResourceLocation, Item> models = new HashMap<>();
        Set<ResourceLocation> gliderModels = resourceManager.listResources("models/enderio_glider", rl -> rl.getPath().endsWith(".json")).keySet();
        for (ResourceLocation gliderModelPath : gliderModels) {
            Optional<Item> gliderItem = findGliderForModelRL(gliderModelPath);
            if (gliderItem.isPresent()) {
                ResourceLocation modelLookupLocation = new ResourceLocation(gliderModelPath.getNamespace(),
                    gliderModelPath.getPath().substring("models/".length(), gliderModelPath.getPath().length() - 5));
                models.put(modelLookupLocation, gliderItem.get());
            }
        }
        return models;
    }

    private static Optional<Item> findGliderForModelRL(ResourceLocation rl) {
        String namespace = rl.getNamespace();
        String path = rl.getPath().substring("models/enderio_glider/".length(), rl.getPath().length() - 5);
        // The default (air) means no such item.
        return BuiltInRegistries.ITEM.getOptional(new ResourceLocation(namespace, path));
    }


    /**
     * Fluid sprites resolved at model-bake time, for bucket models (Porting Lib's fluid container model asks for the
     * fluid sprite while baking).
     */
    private static final Map<Fluid, TextureAtlasSprite[]> BAKE_TIME_FLUID_SPRITES = new ConcurrentHashMap<>();

    /**
     * Sprites for EnderIO's fluids in the world, in tanks and in bucket models.
     */
    private static void registerFluidRenderers() {
        Map<Fluid, Material[]> materials = new HashMap<>();
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
            if (id.getNamespace().equals(EnderIO.MODID) && fluid instanceof FlowingFluid flowing && fluid == flowing.getSource()) {
                ResourceLocation still = EnderIO.loc("block/fluid_" + id.getPath() + "_still");
                ResourceLocation flow = EnderIO.loc("block/fluid_" + id.getPath() + "_flowing");
                FluidRenderHandlerRegistry.INSTANCE.register(flowing.getSource(), flowing.getFlowing(), new SimpleFluidRenderHandler(still, flow));

                Material[] pair = { new Material(InventoryMenu.BLOCK_ATLAS, still), new Material(InventoryMenu.BLOCK_ATLAS, flow) };
                for (Fluid variant : List.of(flowing.getSource(), flowing.getFlowing())) {
                    materials.put(variant, pair);
                    // SimpleFluidRenderHandler only gets its sprites after models are baked, which is too late for bucket
                    // models. Before that, hand out the sprites captured during this bake.
                    FluidVariantRendering.register(variant, new FluidVariantRenderHandler() {
                        @Override
                        public TextureAtlasSprite @Nullable [] getSprites(FluidVariant fluidVariant) {
                            TextureAtlasSprite[] baked = BAKE_TIME_FLUID_SPRITES.get(variant);
                            if (baked != null) {
                                return baked;
                            }
                            FluidRenderHandler handler = FluidRenderHandlerRegistry.INSTANCE.get(variant);
                            return handler == null ? null : handler.getFluidSprites(null, null, variant.defaultFluidState());
                        }
                    });
                }
            }
        }

        ModelLoadingPlugin.register(context -> context.modifyModelBeforeBake().register((model, bakeContext) -> {
            ResourceLocation id = bakeContext.id();
            if (id.getNamespace().equals(EnderIO.MODID) && id.getPath().endsWith("_bucket")) {
                materials.forEach((fluid, pair) -> BAKE_TIME_FLUID_SPRITES.put(fluid,
                    new TextureAtlasSprite[] { bakeContext.textureGetter().apply(pair[0]), bakeContext.textureGetter().apply(pair[1]) }));
            }
            return model;
        }));
    }}
