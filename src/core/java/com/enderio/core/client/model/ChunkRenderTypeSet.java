package com.enderio.core.client.model;

import net.minecraft.client.renderer.RenderType;

import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The chunk render layers a model draws into for one block (what Forge's ChunkRenderTypeSet was).
 */
public final class ChunkRenderTypeSet implements Iterable<RenderType> {
    private static final ChunkRenderTypeSet NONE = new ChunkRenderTypeSet(Set.of());

    private final Set<RenderType> types;

    private ChunkRenderTypeSet(Set<RenderType> types) {
        this.types = types;
    }

    public static ChunkRenderTypeSet none() {
        return NONE;
    }

    public static ChunkRenderTypeSet all() {
        return new ChunkRenderTypeSet(new LinkedHashSet<>(RenderType.chunkBufferLayers()));
    }

    public static ChunkRenderTypeSet of(RenderType... types) {
        return new ChunkRenderTypeSet(new LinkedHashSet<>(java.util.List.of(types)));
    }

    public static ChunkRenderTypeSet of(Collection<RenderType> types) {
        return new ChunkRenderTypeSet(new LinkedHashSet<>(types));
    }

    public static ChunkRenderTypeSet union(Collection<ChunkRenderTypeSet> sets) {
        Set<RenderType> union = new LinkedHashSet<>();
        for (ChunkRenderTypeSet set : sets) {
            union.addAll(set.types);
        }
        return new ChunkRenderTypeSet(union);
    }

    public static ChunkRenderTypeSet union(ChunkRenderTypeSet... sets) {
        return union(java.util.List.of(sets));
    }

    public boolean isEmpty() {
        return types.isEmpty();
    }

    public boolean contains(RenderType type) {
        return types.contains(type);
    }

    @Override
    public Iterator<RenderType> iterator() {
        return types.iterator();
    }
}
