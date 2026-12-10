package com.enderio.conduits.client.model;

import net.minecraft.client.renderer.block.model.BlockModel;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import io.github.fabricators_of_create.porting_lib.models.geometry.IGeometryLoader;
import io.github.fabricators_of_create.porting_lib.models.geometry.IUnbakedGeometry;

import java.util.function.Function;

public class ConduitGeometry implements IUnbakedGeometry<ConduitGeometry> {

    public ConduitGeometry() {
    }

    @Override
    public BakedModel bake(BlockModel owner, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState,
        ItemOverrides overrides, ResourceLocation modelLocation, boolean isGui3d) {
        return new ConduitBlockModel();
    }

    public static class Loader implements IGeometryLoader<ConduitGeometry> {
        @Override
        public ConduitGeometry read(JsonObject jsonObject, JsonDeserializationContext deserializationContext) throws JsonParseException {
            return new ConduitGeometry();
        }
    }
}