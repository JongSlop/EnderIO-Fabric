package com.enderio.base.common.advancement;

import net.minecraft.world.entity.player.Player;
import net.minecraft.advancements.Advancement;
import io.github.fabricators_of_create.porting_lib.event.common.AdvancementCallback;
import com.enderio.EnderIO;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.Map;

public class UseGliderAdvancementBenefit {

    public static final ResourceLocation USE_GLIDER_ADVANCEMENT = EnderIO.loc("adventure/use_glider");

    public static final Map<Integer, Item> PLAYER_BOUND_GLIDERS = new HashMap<>();

    public static void register() {
        AdvancementCallback.EVENT.register(UseGliderAdvancementBenefit::onEarnAdvancement);
    }

    private static void onEarnAdvancement(Player player, Advancement advancement) {
        if (advancement.getId().equals(USE_GLIDER_ADVANCEMENT)) {
            Item item = PLAYER_BOUND_GLIDERS.get(player.getUUID().hashCode());
            if (item != null && !player.addItem(item.getDefaultInstance())) {
                player.drop(item.getDefaultInstance(), false);
            }
        }
    }
}
