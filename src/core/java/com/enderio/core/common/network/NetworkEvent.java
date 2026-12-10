package com.enderio.core.common.network;

import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Executor;

/**
 * Holder for {@link Context}, kept so packet classes read the same as they did on Forge.
 */
public final class NetworkEvent {
    private NetworkEvent() {
    }

    public static final class Context {
        private final NetworkDirection direction;
        @Nullable
        private final ServerPlayer sender;
        private final Executor mainThread;

        public Context(NetworkDirection direction, @Nullable ServerPlayer sender, Executor mainThread) {
            this.direction = direction;
            this.sender = sender;
            this.mainThread = mainThread;
        }

        public NetworkDirection getDirection() {
            return direction;
        }

        /**
         * The sending player for client-to-server packets, otherwise null.
         */
        @Nullable
        public ServerPlayer getSender() {
            return sender;
        }

        /**
         * Run on the game thread (packets arrive on the network thread).
         */
        public void enqueueWork(Runnable work) {
            mainThread.execute(work);
        }

        /**
         * No-op, kept for source compatibility with Forge packets.
         */
        public void setPacketHandled(boolean handled) {
        }
    }
}
