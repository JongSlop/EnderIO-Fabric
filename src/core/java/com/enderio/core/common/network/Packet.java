package com.enderio.core.common.network;

import net.minecraft.network.FriendlyByteBuf;
import org.apache.logging.log4j.LogManager;

import java.util.Optional;

public interface Packet {

    boolean isValid(NetworkEvent.Context context);

    void handle(NetworkEvent.Context context);

    abstract class PacketHandler<MSG extends Packet> {
        public abstract MSG fromNetwork(FriendlyByteBuf buf);

        public abstract void toNetwork(MSG packet, FriendlyByteBuf buf);

        /**
         * Validates on the network thread, then handles on the game thread.
         */
        public void accept(MSG msg, NetworkEvent.Context ctx) {
            if (msg.isValid(ctx)) {
                ctx.enqueueWork(() -> msg.handle(ctx));
            } else {
                logPacketError(ctx, "didn't pass check and is invalid", msg);
            }
        }

        public abstract Optional<NetworkDirection> getDirection();
    }

    static void logPacketError(NetworkEvent.Context context, String error, Packet packet) {
        String sender;
        if (context.getDirection() == NetworkDirection.PLAY_TO_CLIENT || context.getSender() == null) {
            sender = "the server";
        } else {
            sender = context.getSender().getName().getString() + " with IP-Address " + context.getSender().getIpAddress();
        }
        LogManager.getLogger().warn("Packet {} from {}: {}", packet.getClass(), sender, error);
    }
}
