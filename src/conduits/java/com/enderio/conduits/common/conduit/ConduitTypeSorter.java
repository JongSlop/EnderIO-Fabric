package com.enderio.conduits.common.conduit;

import net.minecraft.core.Registry;
import com.enderio.api.conduit.ConduitType;
import com.enderio.api.conduit.TieredConduit;
import com.enderio.conduits.common.init.EIOConduitTypes;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * This class is used to sort conduittypes for display. This is needed, so upgrading conduits doesn't require shifting of types, but just recalculating the current connection
 */
public class ConduitTypeSorter {
    private static final List<ConduitType<?>> SORTED_TYPES = new ArrayList<>();

    /**
     * Call once every conduit type is registered.
     */
    public static void afterRegistryFreeze() {
        SORTED_TYPES.clear();
        Registry<ConduitType<?>> registry = EIOConduitTypes.REGISTRY.get();
        List<ResourceLocation> tieredTypes = new ArrayList<>();
        for (ConduitType<?> value : registry) {
            if (value instanceof TieredConduit<?> tiered && !tieredTypes.contains(tiered.getType())) {
                tieredTypes.add(tiered.getType());
            }
        }
        tieredTypes.sort(ResourceLocation::compareTo);
        for (ResourceLocation tieredType : tieredTypes) {
            List<ConduitType<?>> typesInType = new ArrayList<>();
            for (ConduitType<?> type: registry) {
                if (type instanceof TieredConduit<?> tiered && tiered.getType().equals(tieredType)) {
                    typesInType.add(type);
                }
            }
            typesInType.sort(Comparator.comparing(registry::getKey));
            SORTED_TYPES.addAll(typesInType);
        }
        List<ConduitType<?>> unadded = new ArrayList<>();
        for (ConduitType<?> type: registry) {
            if (!(type instanceof TieredConduit)) {
                unadded.add(type);
            }
        }
        unadded.sort(Comparator.comparing(registry::getKey));
        SORTED_TYPES.addAll(unadded);
    }

    public static int getSortIndex(ConduitType<?> type) {
        return SORTED_TYPES.indexOf(type);
    }
}
