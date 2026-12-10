package com.enderio.base.common.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Convention Tags v1 (the 1.20.1 Fabric naming, {@code c:<material>_<form>}) for the few Porting Lib {@code Tags}
 * constants that still use Forge-style {@code c:<form>/<material>} ids, which no Fabric mod fills.
 */
public final class CommonTags {
    private CommonTags() {
    }

    public static final TagKey<Item> GLOWSTONE_DUSTS = item("glowstone_dusts");
    public static final TagKey<Item> REDSTONE_DUSTS = item("redstone_dusts");
    public static final TagKey<Item> PRISMARINE_DUSTS = item("prismarine_dusts");
    public static final TagKey<Item> WHEAT_CROPS = item("wheat_crops");

    private static TagKey<Item> item(String path) {
        return TagKey.create(Registries.ITEM, new ResourceLocation("c", path));
    }
}
