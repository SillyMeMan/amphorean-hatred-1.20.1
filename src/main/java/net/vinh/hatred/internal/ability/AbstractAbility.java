package net.vinh.hatred.internal.ability;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.vinh.hatred.api.ability.AbilityTimeline;
import net.vinh.hatred.api.misc.TriPredicate;
import net.vinh.hatred.api.util.Args;

import java.util.function.Predicate;

public abstract class AbstractAbility {
    public abstract Args preCast(Entity caster);

    public abstract void cast(AbilityTimeline timeline, Entity caster, Args args);

    public TriPredicate<Entity, World, Args> castCondition() {
        return (entity, world, args) -> true;
    }

    /**
     * Can be used to specify a cooldown group.
     * <p>
     * Any ability in the same cooldown group goes on cooldown if
     * any one of the ability in the cooldown group gets put on cooldown
     * @return An identifier of the cooldown group (currently not implemented)
     */
    public Identifier cooldownGroup() {
        return null;
    }

    public void onCancelled(Entity caster, Args args) {

    }

    public void onFinished(Entity caster, Args args) {

    }

    public abstract int cooldown();
    public abstract int interruptCooldown();
    public abstract long duration();
}
