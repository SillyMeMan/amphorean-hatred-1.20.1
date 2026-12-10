package net.vinh.hatred.cca;

import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import net.vinh.hatred.internal.ability.CooldownEntry;
import net.vinh.hatred.internal.scheduler.EntityScheduler;

import java.util.HashMap;
import java.util.Map;

public class HatredEntityComponent implements AutoSyncedComponent {
    private final Entity entity;

    private EntityScheduler scheduler;
    private final Map<Identifier, CooldownEntry> cooldowns = new HashMap<>();

    public boolean isUsingAbility = false;
    public boolean noStun = false;

    public HatredEntityComponent(Entity entity) {
        this.entity = entity;
    }

    @Override
    public void readFromNbt(NbtCompound nbt) {
        cooldowns.clear();

        NbtCompound cooldownNbt = nbt.getCompound("cooldowns");

        for (String key : cooldownNbt.getKeys()) {
            Identifier id = Identifier.tryParse(key);

            if (id == null) {
                continue;
            }

            NbtCompound sub = cooldownNbt.getCompound(key);
            cooldowns.put(id, new CooldownEntry(sub.getLong("ready")));
        }
    }

    @Override
    public void writeToNbt(NbtCompound nbt) {
        NbtCompound cooldownNbt = new NbtCompound();

        for (var entry : cooldowns.entrySet()) {
            NbtCompound sub = new NbtCompound();
            sub.putLong("ready", entry.getValue().readyTick);
            cooldownNbt.put(entry.getKey().toString(), sub);
        }

        nbt.put("cooldowns", cooldownNbt);
    }

    public EntityScheduler getScheduler() {
        if(scheduler == null) {
            this.scheduler = new EntityScheduler();
        }

        return scheduler;
    }

    public Map<Identifier, CooldownEntry> getCooldowns() {
        return cooldowns;
    }
}
