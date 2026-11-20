package net.vinh.hatred.networking.afterimage;

import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.vinh.hatred.mixin.accessor.ClientConnectionAccessor;

public class AfterimageClientConnection extends ClientConnection {
    public AfterimageClientConnection(NetworkSide side) {
        super(side);
        ((ClientConnectionAccessor) this).hatred$setChannel(new EmbeddedChannel());
    }

    @Override
    public void disableAutoRead() {}

    @Override
    public void handleDisconnection() {}
}
