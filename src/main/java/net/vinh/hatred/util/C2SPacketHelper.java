package net.vinh.hatred.util;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.vinh.hatred.api.keybinding.C2SPacketHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public final class C2SPacketHelper {
    private static final List<C2SPacketHandler> HANDLERS = new ArrayList<>();

    private static final AtomicBoolean initialized = new AtomicBoolean(false);

    private C2SPacketHelper() {}

    public static <T extends C2SPacketHandler> T register(T handler) {
        Objects.requireNonNull(handler.packetId(), "Packet ID cannot be null");

        if(HANDLERS.stream().anyMatch(c2SPacketHandler -> c2SPacketHandler.packetId().equals(handler.packetId()))) throw new IllegalArgumentException("Duplicate C2S handler packet ID: " + handler.packetId());
        HANDLERS.add(handler);
        return handler;
    }

    public static void initializeServer() {
        if(!initialized.compareAndSet(false, true)) throw new IllegalStateException("Server-side is already initialized");

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            for (C2SPacketHandler handler : HANDLERS) {
                ServerPlayNetworking.registerGlobalReceiver(handler.packetId(), (minecraftServer, player, networkHandler, buf, responseSender) -> minecraftServer.execute(() -> handler.onC2SPacket(player)));
            }
        });
    }
}
