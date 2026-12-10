package com.enderio.base.common.network;

import net.minecraft.client.Minecraft;


/**
 * Custom setblock packet to update light
 */
public class ServerToClientLightUpdateHandler {

    public static void handlePacket(ServerToClientLightUpdate message) {
        Minecraft.getInstance().level.setBlock(message.pos, message.state, 3);
    }

}
