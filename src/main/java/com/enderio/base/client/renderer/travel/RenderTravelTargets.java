package com.enderio.base.client.renderer.travel;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import com.enderio.api.travel.ITravelTarget;
import com.enderio.api.travel.TravelRegistry;
import com.enderio.base.common.handler.TravelHandler;
import com.enderio.base.common.travel.TravelSavedData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RenderTravelTargets {

    public static void register() {
        // Forge rendered this after the tripwire layer, which comes after translucent blocks.
        WorldRenderEvents.AFTER_TRANSLUCENT.register(RenderTravelTargets::renderLevel);
    }

    private static void renderLevel(WorldRenderContext context) {
        ClientLevel level = Minecraft.getInstance().level;
        LocalPlayer player = Minecraft.getInstance().player;
        if (level == null || player == null) {
            return;
        }

        if (!TravelHandler.canTeleport(player)) {
            return;
        }

        boolean itemTeleport = TravelHandler.canItemTeleport(player);
        TravelSavedData data = TravelSavedData.getTravelData(Minecraft.getInstance().level);
        @Nullable
        ITravelTarget activeTarget = TravelHandler.getTeleportAnchorTarget(player).orElse(null);
        for (ITravelTarget target : data.getTravelTargets()) {
            double range = itemTeleport ? target.getItem2BlockRange() : target.getBlock2BlockRange();
            double distanceSquared = target.getPos().distToCenterSqr(player.position());
            if (range * range < distanceSquared
                || distanceSquared < TravelHandler.MIN_TELEPORTATION_DISTANCE_SQUARED
                || TravelHandler.isTeleportPositionClear(level, target.getPos()).isEmpty()) {
                continue;
            }

            PoseStack poseStack = context.matrixStack();
            poseStack.pushPose();
            Camera mainCamera = Minecraft.getInstance().gameRenderer.getMainCamera();
            Vec3 projectedView = mainCamera.getPosition();
            poseStack.translate(-projectedView.x, -projectedView.y, -projectedView.z);

            boolean active = activeTarget == target;
            TravelRegistry.getRenderer(target).render(target, context.worldRenderer(), poseStack, distanceSquared, active);
            poseStack.popPose();
        }
    }
}
