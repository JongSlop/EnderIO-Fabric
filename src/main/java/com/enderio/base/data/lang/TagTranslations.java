package com.enderio.base.data.lang;

import com.enderio.base.common.block.glass.GlassCollisionPredicate;
import com.enderio.base.common.block.glass.GlassIdentifier;
import com.enderio.base.common.block.glass.GlassLighting;
import com.enderio.base.common.tag.CommonTags;
import com.enderio.base.common.tag.EIOTags;
import com.tterrag.registrate.providers.RegistrateLangProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * English names for EnderIO's tags, as shown by recipe viewers (EMI reads {@code tag.<registry>.<namespace>.<path>}).
 * Names are derived from the tag ids, so new tags in {@link EIOTags} are named without extra work.
 */
public final class TagTranslations {
    private TagTranslations() {
    }

    public static void add(RegistrateLangProvider prov) {
        Map<String, String> names = new LinkedHashMap<>();
        for (Class<?> holder : new Class<?>[] { EIOTags.Items.class, EIOTags.Blocks.class, EIOTags.Fluids.class, EIOTags.EntityTypes.class, CommonTags.class }) {
            for (Field field : holder.getFields()) {
                if (Modifier.isStatic(field.getModifiers()) && TagKey.class.isAssignableFrom(field.getType())) {
                    TagKey<?> tag = (TagKey<?>) get(field);
                    names.put(key(tag), nameFromId(tag.location().getPath()));
                }
            }
        }
        // Glass variant tags (also covers the plain clear_glass/fused_quartz tags, with nicer names).
        EIOTags.Items.GLASS_TAGS.forEach((glass, tag) -> names.put(key(tag), glassName(glass)));

        names.forEach(prov::add);
    }

    private static Object get(Field field) {
        try {
            return field.get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    static String key(TagKey<?> tag) {
        ResourceLocation id = tag.location();
        return "tag." + tag.registry().location().getPath() + "." + id.getNamespace() + "." + id.getPath().replace('/', '.');
    }

    /** {@code dark_steel_ingots} -> "Dark Steel Ingots", {@code fluid_fuel/staff_of_levity} -> "Staff of Levity Fuel". */
    static String nameFromId(String path) {
        if (path.startsWith("fluid_fuel/")) {
            return titleCase(path.substring("fluid_fuel/".length())) + " Fuel";
        }
        return titleCase(path.replace('/', '_'));
    }

    private static String titleCase(String snake) {
        String[] words = snake.split("_");
        for (int i = 0; i < words.length; i++) {
            boolean minor = i > 0 && (words[i].equals("of") || words[i].equals("the"));
            words[i] = minor || words[i].isEmpty() ? words[i] : Character.toUpperCase(words[i].charAt(0)) + words[i].substring(1);
        }
        return Arrays.stream(words).collect(Collectors.joining(" "));
    }

    private static String glassName(GlassIdentifier glass) {
        String name = (glass.lighting() == GlassLighting.NONE ? "" : glass.lighting().englishName() + " ")
            + (glass.explosion_resistance() ? "Fused Quartz" : "Clear Glass");
        GlassCollisionPredicate collision = glass.collisionPredicate();
        if (collision == GlassCollisionPredicate.NONE) {
            return name;
        }
        // PLAYERS_PASS -> "Not solid to players", MOBS_BLOCK -> "Only solid to monsters", as in the glass tooltips.
        String[] parts = collision.name().toLowerCase(Locale.ROOT).split("_");
        String who = parts[0].equals("mobs") ? "monsters" : parts[0];
        return name + " (" + (parts[1].equals("pass") ? "Not solid to " : "Only solid to ") + who + ")";
    }
}
