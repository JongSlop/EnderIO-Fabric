package com.enderio.core.common.util;

import com.jamieswhiteshirt.reachentityattributes.ReachEntityAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Block reach like Forge's {@code Player#getBlockReach}/{@code canReach}. Porting Lib's versions read Reach Entity
 * Attributes' REACH attribute as the whole reach, but it is only a bonus on top of vanilla's (0 by default), so they
 * report a reach of 0. This adds the bonus to vanilla's base reach, so reach-changing mods still apply.
 */
public final class PlayerReach {
    private PlayerReach() {
    }

    public static double blockReach(Player player) {
        return ReachEntityAttributes.getReachDistance(player, player.isCreative() ? 5.0 : 4.5);
    }

    public static boolean canReach(Player player, BlockPos pos, double padding) {
        double reach = blockReach(player) + padding;
        return player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) < reach * reach;
    }
}
