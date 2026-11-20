package net.vinh.hatred.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.option.KeyBinding;
import net.vinh.hatred.api.keybinding.C2SKeyBinding;
import net.vinh.hatred.mixin.accessor.KeyBindingAccessor;

import java.util.concurrent.atomic.AtomicBoolean;

public final class C2SKeyBindingHelper {
    private static final AtomicBoolean initialized = new AtomicBoolean(false);

    private C2SKeyBindingHelper() {}

    @Environment(EnvType.CLIENT)
    public static void initializeClient() {
        if(!initialized.compareAndSet(false, true)) throw new IllegalStateException("Client-side is already initialized");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (KeyBinding binding : KeyBindingAccessor.hatred$accessKeybindings().values()) {
                if(binding instanceof C2SKeyBinding c2SKeyBinding) {
                    while (c2SKeyBinding.wasPressed()) {
                        ClientPlayNetworking.send(c2SKeyBinding.packetId(), PacketByteBufs.create());
                    }
                }
            }
        });
    }
}
