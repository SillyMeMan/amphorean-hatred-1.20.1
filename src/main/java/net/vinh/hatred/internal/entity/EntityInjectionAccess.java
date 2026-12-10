package net.vinh.hatred.internal.entity;

import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import net.vinh.hatred.api.ability.Ability;
import net.vinh.hatred.api.ability.AbilityResult;
import net.vinh.hatred.api.damage.*;
import net.vinh.hatred.api.registry.HatredRegistries;
import net.vinh.hatred.api.util.Args;
import net.vinh.hatred.cca.ModComponents;
import net.vinh.hatred.internal.ability.AbilityExecution;
import net.vinh.hatred.internal.ability.AbilityManager;
import net.vinh.hatred.internal.ability.Cooldowns;

import java.util.Optional;

public interface EntityInjectionAccess {
    default boolean damage(float totalDamage, DamageDistributor distributor, DamageContext ctx) {
        Entity target = (Entity) this;
        return DamageApi.damage(target, totalDamage, distributor, ctx);
    }

    default boolean damage(float damage, DamageContext ctx) {
        return damage(damage, DamageDistributors.FULL_DAMAGE, ctx);
    }

    default void resetAllCooldowns() {
        Entity entity = (Entity) this;
        Cooldowns.resetAllCooldown(entity);
    }

    default void resetCooldown(Ability ability, boolean includeCooldownGroup) {
        Entity entity = (Entity) this;
        Cooldowns.resetCooldown(entity, HatredRegistries.ABILITY.getId(ability), includeCooldownGroup);
    }

    default void setCooldown(Ability ability, long cooldown) {
        Entity entity = (Entity) this;
        Cooldowns.setCooldown(entity, HatredRegistries.ABILITY.getId(ability), cooldown);
    }

    default void cancelAbility(Ability ability, boolean triggerOnCancelled) {
        Entity entity = (Entity) this;

        Identifier id = HatredRegistries.ABILITY.getId(ability);
        MinecraftServer server = entity.getServer();

        if (server == null || id == null) {
            return;
        }

        AbilityManager manager = AbilityManager.get(server);
        manager.cancel(entity, id, triggerOnCancelled);

        ModComponents.ENTITY.get(entity).isUsingAbility = manager.hasActiveExecution(entity);
        ModComponents.ENTITY.sync(entity);
    }

    default void cancelAll(boolean triggerOnCancelled) {
        Entity entity = (Entity) this;
        MinecraftServer server = entity.getServer();

        if (server == null) {
            return;
        }

        AbilityManager manager = AbilityManager.get(server);
        manager.cancelAll(entity, triggerOnCancelled);

        ModComponents.ENTITY.get(entity).isUsingAbility = false;
        ModComponents.ENTITY.sync(entity);
    }

    default AbilityResult castAbility(Ability ability) {
        Entity entity = (Entity) this;

        Identifier id = HatredRegistries.ABILITY.getId(ability);

        if(id == null || !Cooldowns.isReady(entity, id)) {
            return AbilityResult.FAIL;
        }

        MinecraftServer server = entity.getServer();

        if(server == null) {
            return AbilityResult.FAIL;
        }

        Args args = ability.preCast(entity).toImmutable();

        if(!ability.castCondition().test(entity, entity.getWorld(), args)) return AbilityResult.FAIL;

        AbilityManager manager = AbilityManager.get(server);

        if (manager.hasActiveExecution(entity) && !ModComponents.ENTITY.get(entity).noStun) {
            if(manager.hasExecution(entity, id)) {
                return AbilityResult.FAIL;
            }
        }

        AbilityExecution execution = new AbilityExecution(
                entity,
                ability,
                id,
                args
        );

        try {
            execution.initialize();
            manager.start(execution);
        } catch (RuntimeException exception) {
            execution.cancel(false);
            throw exception;
        }

        ModComponents.ENTITY.get(entity).isUsingAbility = true;
        ModComponents.ENTITY.sync(entity);

        return AbilityResult.SUCCESS;
    }

    default boolean reverseAbilityTo(Ability ability, long tick) {
        Entity entity = (Entity) this;
        if(entity.getWorld().isClient()) return false;

        MinecraftServer server = entity.getServer();
        if(server == null) return false;

        Identifier id = HatredRegistries.ABILITY.getId(ability);

        Optional<AbilityExecution> execution = AbilityManager.get(server).getExecution(entity, id);
        if(execution.isEmpty()) return false;

        execution.get().reverseTo(tick);

        return true;
    }

    default boolean skipAbilityTo(Ability ability, long tick) {
        Entity entity = (Entity) this;
        if(entity.getWorld().isClient()) return false;

        MinecraftServer server = entity.getServer();
        if(server == null) return false;

        Identifier id = HatredRegistries.ABILITY.getId(ability);

        Optional<AbilityExecution> execution = AbilityManager.get(server).getExecution(entity, id);
        if(execution.isEmpty()) return false;

        execution.get().skipTo(tick);

        return true;
    }
}
