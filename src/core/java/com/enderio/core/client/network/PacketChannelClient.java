package com.enderio.core.client.network;

import com.enderio.core.common.network.NetworkDirection;
import com.enderio.core.common.network.NetworkEvent;
import com.enderio.core.common.network.PacketChannel;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Client half of {@link PacketChannel}. Call {@link #init()} from the client initializer, after all channels exist.
 */
public final class PacketChannelClient {
    private PacketChannelClient() {
    }

    public static void init() {
        PacketChannel.setClientSender(ClientPlayNetworking::send);
        for (PacketChannel channel : PacketChannel.all()) {
            ClientPlayNetworking.registerGlobalReceiver(channel.getId(), (client, listener, buf, responseSender) ->
                channel.receive(buf, new NetworkEvent.Context(NetworkDirection.PLAY_TO_CLIENT, null, client), NetworkDirection.PLAY_TO_CLIENT));
        }
    }
}
