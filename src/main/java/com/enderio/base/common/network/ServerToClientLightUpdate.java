package com.enderio.base.common.network;

import com.enderio.core.common.network.NetworkDirection;
import com.enderio.core.common.network.NetworkEvent;
import com.enderio.core.common.network.Packet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * Custom setblock packet to update light
 */
public class ServerToClientLightUpdate implements Packet {
    public final BlockPos pos;
    public final BlockState state;

    public ServerToClientLightUpdate(BlockPos pos, BlockState state) {
        this.pos = pos;
        this.state = state;
    }

    public ServerToClientLightUpdate(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
        this.state = Block.stateById(buf.readVarInt());
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(this.pos);
        buffer.writeVarInt(Block.getId(this.state));
    }

    @Override
    public boolean isValid(NetworkEvent.Context context) {
        return context.getSender() == null;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        ServerToClientLightUpdateHandler.handlePacket(this);
    }

    public static class Handler extends PacketHandler<ServerToClientLightUpdate> {
        @Override
        public ServerToClientLightUpdate fromNetwork(FriendlyByteBuf buf) {
            return new ServerToClientLightUpdate(buf);
        }

        @Override
        public void toNetwork(ServerToClientLightUpdate packet, FriendlyByteBuf buf) {
            packet.write(buf);
        }

        @Override
        public Optional<NetworkDirection> getDirection() {
            return Optional.of(NetworkDirection.PLAY_TO_CLIENT);
        }
    }
}
