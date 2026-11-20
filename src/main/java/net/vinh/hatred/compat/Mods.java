package net.vinh.hatred.compat;

import net.fabricmc.loader.api.FabricLoader;

public enum Mods {
    RIMULIB("rimulib");

    private final String modId;

    Mods(String modId) {
        this.modId = modId;
    }

    public boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded(modId);
    }
}
