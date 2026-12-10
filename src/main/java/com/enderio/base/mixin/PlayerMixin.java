package com.enderio.base.mixin;

import com.enderio.base.common.enchantment.SoulBoundHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Targets LivingEntity#dropEquipment, which Player#dropEquipment calls first, before dropping the inventory.
 */
@Mixin(LivingEntity.class)
public class PlayerMixin {
    @Inject(method = "dropEquipment", at = @At("HEAD"))
    private void enderio$keepSoulboundItems(CallbackInfo ci) {
        if ((Object) this instanceof Player player) {
            SoulBoundHandler.keepSoulboundItems(player);
        }
    }
}
