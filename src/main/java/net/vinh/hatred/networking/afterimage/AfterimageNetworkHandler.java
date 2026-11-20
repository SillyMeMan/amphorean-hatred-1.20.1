package net.vinh.hatred.networking.afterimage;

import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.text.Text;
import net.vinh.hatred.api.afterimage.AfterimagePlayerEntity;

import java.util.Set;

public class AfterimageNetworkHandler extends ServerPlayNetworkHandler {
    public AfterimageNetworkHandler(MinecraftServer server, ClientConnection connection, AfterimagePlayerEntity player) {
        super(server, connection, player);
    }

    @Override
    public void sendPacket(final Packet<?> packet) {}

    @Override
    public void disconnect(Text reason) {
        player.discard();
    }

    @Override
    public void requestTeleport(double x, double y, double z, float yaw, float pitch, Set<PositionFlag> flags) {
        super.requestTeleport(x, y, z, yaw, pitch, flags);
        if (player.getServerWorld().getPlayerByUuid(player.getUuid()) != null) {
            syncWithPlayerPosition();
            player.getServerWorld().getChunkManager().updatePosition(player);
        }
    }
}
