package com.enderio.core.common.network;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * One Fabric networking channel carrying many packet types, told apart by a leading id byte
 * (what Forge's SimpleChannel did). The client side is wired up by {@code PacketChannelClient}.
 */
public final class PacketChannel {
    private static final Logger LOGGER = LogManager.getLogger("enderio:network");
    private static final List<PacketChannel> CHANNELS = new ArrayList<>();

    /**
     * Set by the client initializer; sends a raw buffer to the server.
     */
    private static BiConsumer<ResourceLocation, FriendlyByteBuf> clientSender = (id, buf) -> {
        throw new IllegalStateException("Tried to send a packet to the server from a dedicated server");
    };

    private final ResourceLocation id;
    private final List<Registration<?>> byId = new ArrayList<>();
    private final Map<Class<?>, Registration<?>> byClass = new HashMap<>();

    private record Registration<P extends Packet>(int id, Class<P> clazz, Packet.PacketHandler<P> handler) {}

    public PacketChannel(ResourceLocation id) {
        this.id = id;
        CHANNELS.add(this);
        ServerPlayNetworking.registerGlobalReceiver(id, (server, player, listener, buf, responseSender) ->
            receive(buf, new NetworkEvent.Context(NetworkDirection.PLAY_TO_SERVER, player, server), NetworkDirection.PLAY_TO_SERVER));
    }

    public ResourceLocation getId() {
        return id;
    }

    public static Collection<PacketChannel> all() {
        return CHANNELS;
    }

    public static void setClientSender(BiConsumer<ResourceLocation, FriendlyByteBuf> sender) {
        clientSender = sender;
    }

    public <P extends Packet> void register(Packet.PacketHandler<P> handler, Class<P> clazz) {
        if (byId.size() > 255) {
            throw new IllegalStateException("Too many packets on channel " + id);
        }
        var registration = new Registration<>(byId.size(), clazz, handler);
        byId.add(registration);
        byClass.put(clazz, registration);
    }

    /**
     * Decode and dispatch a received buffer. Called on the network thread.
     */
    public void receive(FriendlyByteBuf buf, NetworkEvent.Context context, NetworkDirection direction) {
        int packetId = buf.readUnsignedByte();
        if (packetId >= byId.size()) {
            LOGGER.warn("Unknown packet id {} on channel {}", packetId, id);
            return;
        }
        dispatch(byId.get(packetId), buf, context, direction);
    }

    private <P extends Packet> void dispatch(Registration<P> registration, FriendlyByteBuf buf, NetworkEvent.Context context, NetworkDirection direction) {
        Optional<NetworkDirection> allowed = registration.handler().getDirection();
        if (allowed.isPresent() && allowed.get() != direction) {
            LOGGER.warn("Packet {} received in the wrong direction ({})", registration.clazz().getSimpleName(), direction);
            return;
        }
        P packet = registration.handler().fromNetwork(buf);
        registration.handler().accept(packet, context);
    }

    @SuppressWarnings("unchecked")
    private <P extends Packet> FriendlyByteBuf encode(P packet) {
        var registration = (Registration<P>) byClass.get(packet.getClass());
        if (registration == null) {
            throw new IllegalArgumentException("Packet " + packet.getClass() + " is not registered on channel " + id);
        }
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeByte(registration.id());
        registration.handler().toNetwork(packet, buf);
        return buf;
    }

    public <P extends Packet> void sendToServer(P packet) {
        clientSender.accept(id, encode(packet));
    }

    public <P extends Packet> void sendToPlayer(ServerPlayer player, P packet) {
        ServerPlayNetworking.send(player, id, encode(packet));
    }

    public <P extends Packet> void sendToPlayers(Collection<ServerPlayer> players, P packet) {
        if (players.isEmpty()) {
            return;
        }
        FriendlyByteBuf buf = encode(packet);
        for (ServerPlayer player : players) {
            // Each send consumes its buffer, so give every player its own copy.
            ServerPlayNetworking.send(player, id, new FriendlyByteBuf(Unpooled.copiedBuffer(buf)));
        }
    }

    public <P extends Packet> void sendToTracking(LevelChunk chunk, P packet) {
        if (chunk.getLevel() instanceof ServerLevel serverLevel) {
            sendToPlayers(PlayerLookup.tracking(serverLevel, chunk.getPos()), packet);
        }
    }

    public <P extends Packet> void sendToLevel(ServerLevel level, P packet) {
        sendToPlayers(PlayerLookup.world(level), packet);
    }

    public <P extends Packet> void sendToAll(MinecraftServer server, P packet) {
        sendToPlayers(PlayerLookup.all(server), packet);
    }
}
