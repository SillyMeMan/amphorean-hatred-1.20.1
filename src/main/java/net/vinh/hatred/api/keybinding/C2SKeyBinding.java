package net.vinh.hatred.api.keybinding;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;

public class C2SKeyBinding extends KeyBinding {
    private final Identifier packetId;

    public C2SKeyBinding(String translationKey, int code, String category, Identifier packetId) {
        this(translationKey, InputUtil.Type.KEYSYM, code, category, packetId);
    }

    public C2SKeyBinding(String translationKey, InputUtil.Type type, int code, String category, Identifier packetId) {
        super(translationKey, type, code, category);
        this.packetId = packetId;
    }

    public Identifier packetId() {
        return packetId;
    }
}