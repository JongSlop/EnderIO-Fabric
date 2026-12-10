package com.enderio.machines.client;

import net.minecraft.world.phys.HitResult;
import net.minecraft.client.Minecraft;
import io.github.fabricators_of_create.porting_lib.event.client.InteractEvents;
import io.github.fabricators_of_create.porting_lib.client_events.event.client.MovementInputUpdateCallback;
import com.enderio.base.common.handler.TravelHandler;
import net.minecraft.client.player.Input;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

public class MachinesClientEvents {
    private static boolean LAST_JUMPING = false;
    private static boolean LAST_SNEAKING = false;
    private static int JUMP_COOLDOWN = 0;

    public static void register() {
        MovementInputUpdateCallback.EVENT.register(MachinesClientEvents::movementInputUpdate);
        InteractEvents.USE.register(MachinesClientEvents::onUse);
    }

    private static void movementInputUpdate(Player player, Input input) {
        boolean isNewJump = input.jumping && !LAST_JUMPING;
        LAST_JUMPING = input.jumping;
        boolean isNewCrouch = input.shiftKeyDown && !LAST_SNEAKING;
        LAST_SNEAKING = input.shiftKeyDown;

        if (!player.onGround() || !TravelHandler.canBlockTeleport(player)) {
            JUMP_COOLDOWN = 0;
            return;
        }
        if (isNewJump) {
            boolean success = TravelHandler.blockElevatorTeleport(player.level(), player, Direction.UP, true);
            if (!success) {
                success = TravelHandler.blockTeleport(player.level(), player, true);
            }
            if (success) {
                JUMP_COOLDOWN = 7;
            } else {
                JUMP_COOLDOWN = 0;
            }
        } else if (isNewCrouch) {
            boolean success = TravelHandler.blockElevatorTeleport(player.level(), player, Direction.DOWN, true);
            if (!success) {
                TravelHandler.blockTeleport(player.level(), player, true);
            }
        }

        if (JUMP_COOLDOWN > 0) {
            JUMP_COOLDOWN -= 1;
            input.jumping = false;
        }
    }

    /**
     * Right click while standing on a travel anchor: teleport instead of using the block or item.
     */
    private static InteractionResult onUse(Minecraft minecraft, HitResult hitResult, InteractionHand hand) {
        Player player = minecraft.player;
        if (player == null || !TravelHandler.canBlockTeleport(player)) {
            return InteractionResult.PASS;
        }

        if (hitResult.getType() == HitResult.Type.MISS && player.getItemInHand(hand).isEmpty()) {
            // Credit to castcrafter/travel_anchors
            if (!player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND && player.getItemInHand(InteractionHand.OFF_HAND).isEmpty()
                && TravelHandler.blockTeleport(player.level(), player, true)) {
                player.swing(hand, true);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        if (TravelHandler.blockTeleport(player.level(), player, true)) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
