package net.vinh.hatred.api.builders;

import net.minecraft.text.Text;
import net.vinh.hatred.api.misc.AbstractBuilder;
import net.vinh.hatred.api.world.WorldCopier;

public final class WorldCopierBuilder extends AbstractBuilder<WorldCopier> {
    private String prefix = "";
    private String suffix = "";
    private String newName = "";
    private boolean sendAllToNewWorld = false;
    private Text disconnectMessage = Text.of("Server stopped to change worlds");

    public WorldCopierBuilder prefix(String prefix) {
        this.prefix = prefix;
        return this;
    }

    public WorldCopierBuilder suffix(String suffix) {
        this.suffix = suffix;
        return this;
    }

    public WorldCopierBuilder newName(String newName) {
        this.newName = newName;
        return this;
    }

    public WorldCopierBuilder sendAllToNewWorld(boolean value) {
        this.sendAllToNewWorld = value;
        return this;
    }

    public WorldCopierBuilder disconnectMessage(Text disconnectMessage) {
        this.disconnectMessage = disconnectMessage;
        return this;
    }

    @Override
    public WorldCopier build() {
        return new WorldCopier(prefix, suffix, newName, sendAllToNewWorld, disconnectMessage);
    }
}
