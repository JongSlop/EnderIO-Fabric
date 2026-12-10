package com.enderio.base.common.integrations;

import net.minecraft.world.InteractionResult;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import com.enderio.base.common.blockentity.IWrenchable;
import com.enderio.base.common.init.EIOItems;
import com.enderio.base.common.tag.EIOTags;
import net.minecraft.world.item.ItemStack;

public class WrenchCompat {
    public static void register() {
        // Wrenches use the block (even while sneaking) instead of the item when clicking an EnderIO wrenchable.
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            ItemStack itemInHand = player.getItemInHand(hand);
            // @formatter:off
            if (itemInHand.is(EIOTags.Items.WRENCH)
                && !itemInHand.is(EIOItems.YETA_WRENCH.get())
                && level.getBlockEntity(hitResult.getBlockPos()) instanceof IWrenchable) {
                // @formatter:on
                InteractionResult result = level.getBlockState(hitResult.getBlockPos()).use(level, player, hand, hitResult);
                return result.consumesAction() ? result : InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
    }
}
