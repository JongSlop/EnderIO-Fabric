package com.enderio.core.common.network;

import io.github.fabricators_of_create.porting_lib.util.ServerLifecycleHooks;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class CoreNetwork {
    private static PacketChannel CHANNEL;

    /**
     * **MUST** be called by EnderIO before any other networking code.
     */
    public static void networkInit() {
        CHANNEL = new PacketChannel(new ResourceLocation("enderio", "network"));

        // Register core packets.
        registerPacket(new EmitParticlePacket.Handler(), EmitParticlePacket.class);
        registerPacket(new EmitParticlesPacket.Handler(), EmitParticlesPacket.class);
        registerPacket(new S2CDataSlotUpdate.Handler(), S2CDataSlotUpdate.class);
        registerPacket(new C2SDataSlotChange.Handler(), C2SDataSlotChange.class);
    }

    public static <P extends Packet> void sendToServer(P packet) {
        CHANNEL.sendToServer(packet);
    }

    public static <P extends Packet> void sendToPlayer(ServerPlayer player, P packet) {
        CHANNEL.sendToPlayer(player, packet);
    }

    public static <P extends Packet> void sendToTracking(LevelChunk chunk, P packet) {
        CHANNEL.sendToTracking(chunk, packet);
    }

    public static <P extends Packet> void sendToDimension(ResourceKey<Level> dim, P packet) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        ServerLevel level = server == null ? null : server.getLevel(dim);
        if (level != null) {
            CHANNEL.sendToLevel(level, packet);
        }
    }

    public static <P extends Packet> void sendToAll(P packet) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            CHANNEL.sendToAll(server, packet);
        }
    }

    public static <P extends Packet> void registerPacket(Packet.PacketHandler<P> handler, Class<P> clazz) {
        CHANNEL.register(handler, clazz);
    }
}
