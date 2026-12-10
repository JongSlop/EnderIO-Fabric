package com.enderio.base.common.network;

import com.enderio.core.common.network.CoreNetwork;

public class EIONetwork {
    public static void register() {
        CoreNetwork.registerPacket(new ServerToClientLightUpdate.Handler(), ServerToClientLightUpdate.class);
    }
}
