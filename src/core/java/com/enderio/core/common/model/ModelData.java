package com.enderio.core.common.model;

import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Immutable data a block entity hands to its block model (what Forge's ModelData was). Block entities return it from
 * Fabric's {@code getRenderData()}; dynamic models read it back from the chunk being rendered.
 */
public final class ModelData {
    public static final ModelData EMPTY = new ModelData(Map.of());

    private final Map<ModelProperty<?>, Object> values;

    private ModelData(Map<ModelProperty<?>, Object> values) {
        this.values = values;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * The data attached to a block entity's render data, or {@link #EMPTY}.
     */
    public static ModelData of(@Nullable Object renderData) {
        return renderData instanceof ModelData data ? data : EMPTY;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public <T> T get(ModelProperty<T> property) {
        return (T) values.get(property);
    }

    public boolean has(ModelProperty<?> property) {
        return values.containsKey(property);
    }

    public Builder derive() {
        Builder builder = new Builder();
        builder.values.putAll(values);
        return builder;
    }

    public static final class Builder {
        private final Map<ModelProperty<?>, Object> values = new IdentityHashMap<>();

        public <T> Builder with(ModelProperty<T> property, @Nullable T value) {
            values.put(property, value);
            return this;
        }

        public ModelData build() {
            return values.isEmpty() ? EMPTY : new ModelData(new IdentityHashMap<>(values));
        }
    }
}
