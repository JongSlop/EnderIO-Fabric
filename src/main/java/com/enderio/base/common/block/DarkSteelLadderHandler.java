package com.enderio.base.common.block;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.enderio.base.common.config.BaseConfig;
import com.enderio.base.common.init.EIOBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

public class DarkSteelLadderHandler {

    /**
     * Client only.
     */
    public static void register() {
        ClientTickEvents.START_CLIENT_TICK.register(minecraft -> onTick());
    }

    private static void onTick() {
        if (Minecraft.getInstance().player != null && !Minecraft.getInstance().isPaused()) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player.onClimbable() && player.level().getBlockState(player.blockPosition()).is(EIOBlocks.DARK_STEEL_LADDER.get())) {
                if (!Minecraft.getInstance().options.keyShift.isDown()) {
                    if (Minecraft.getInstance().options.keyUp.isDown()) {
                        player.move(MoverType.SELF, new Vec3(0, BaseConfig.COMMON.BLOCKS.DARK_STEEL_LADDER_BOOST.get(),0));
                    } else {
                        player.move(MoverType.SELF, new Vec3(0,-BaseConfig.COMMON.BLOCKS.DARK_STEEL_LADDER_BOOST.get(),0));
                    }
                }
            }
        }
    }
}
