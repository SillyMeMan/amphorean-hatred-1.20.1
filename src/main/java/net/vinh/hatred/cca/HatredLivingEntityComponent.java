package net.vinh.hatred.cca;

import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;

public class HatredLivingEntityComponent implements AutoSyncedComponent {
    private final LivingEntity entity;

    public boolean movementFrozen = false;
    public boolean rotationLocked = false;

    public boolean isInvulnerable = false;
    public boolean isPureInvulnerable = false;

    public HatredLivingEntityComponent(LivingEntity entity) {
        this.entity = entity;
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        movementFrozen = nbt.getBoolean("movement_frozen");
        rotationLocked = nbt.getBoolean("rotation_locked");

        isInvulnerable = nbt.getBoolean("is_invulnerable");
        isPureInvulnerable = nbt.getBoolean("is_pure_invulnerable");
    }

    @Override
    public void writeToNbt(NbtCompound nbt) {
        nbt.putBoolean("movement_frozen", movementFrozen);
        nbt.putBoolean("rotation_locked", rotationLocked);

        nbt.putBoolean("is_invulnerable", isInvulnerable);
        nbt.putBoolean("is_pure_invulnerable", isPureInvulnerable);
    }
}
