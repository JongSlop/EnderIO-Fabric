package com.enderio.core.client.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import io.github.fabricators_of_create.porting_lib.models.geometry.IGeometryLoader;
import io.github.fabricators_of_create.porting_lib.models.geometry.IUnbakedGeometry;
import net.fabricmc.loader.api.FabricLoader;

import java.util.function.Function;

/**
 * A geometry loader to change the backed model depending on the mods loaded. Thanks to ThatGravyBoat from the Athena dev team for this idea and the code. It's really appreciated
 */
public class EitherModelLoader implements IGeometryLoader<EitherModelLoader.Unbaked> {

    @Override
    public Unbaked read(JsonObject json, JsonDeserializationContext context) throws JsonParseException {
        final String id = GsonHelper.getAsString(json, "mod");
        final JsonElement element = GsonHelper.getAsJsonObject(json, FabricLoader.getInstance().isModLoaded(id) ? "if" : "else");
        return new Unbaked(context.deserialize(element, BlockModel.class));
    }

    public record Unbaked(BlockModel model) implements IUnbakedGeometry<Unbaked> {

        @Override
        public BakedModel bake(BlockModel owner, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides, ResourceLocation id, boolean isGui3d) {
            return model.bake(baker, model, spriteGetter, modelState, id, true);
        }

        @Override
        public void resolveParents(Function<ResourceLocation, UnbakedModel> modelGetter, BlockModel owner) {
            model.resolveParents(modelGetter);
        }
    }
}

