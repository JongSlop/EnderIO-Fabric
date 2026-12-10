package com.enderio.core.data.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;
import io.github.fabricators_of_create.porting_lib.models.generators.CustomLoaderBuilder;
import io.github.fabricators_of_create.porting_lib.models.generators.ModelBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Model builder for Porting Lib's composite model (several child models drawn together).
 */
public class CompositeModelBuilder<T extends ModelBuilder<T>> extends CustomLoaderBuilder<T> {
    private final Map<String, ModelBuilder<?>> children = new LinkedHashMap<>();
    private final List<String> itemRenderOrder = new ArrayList<>();

    public static <T extends ModelBuilder<T>> CompositeModelBuilder<T> begin(T parent, ExistingFileHelper existingFileHelper) {
        return new CompositeModelBuilder<>(parent, existingFileHelper);
    }

    protected CompositeModelBuilder(T parent, ExistingFileHelper existingFileHelper) {
        super(new ResourceLocation("porting_lib", "composite"), parent, existingFileHelper);
    }

    public CompositeModelBuilder<T> child(String name, ModelBuilder<?> modelBuilder) {
        children.put(name, modelBuilder);
        itemRenderOrder.add(name);
        return this;
    }

    @Override
    public JsonObject toJson(JsonObject json) {
        json = super.toJson(json);
        JsonObject childrenJson = new JsonObject();
        children.forEach((name, child) -> childrenJson.add(name, child.toJson()));
        json.add("children", childrenJson);
        JsonArray order = new JsonArray();
        itemRenderOrder.forEach(order::add);
        json.add("item_render_order", order);
        return json;
    }
}
