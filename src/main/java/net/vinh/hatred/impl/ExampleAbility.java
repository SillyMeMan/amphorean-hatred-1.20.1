package net.vinh.hatred.impl;

import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.vinh.hatred.api.ability.Ability;
import net.vinh.hatred.api.ability.AbilityTimeline;
import net.vinh.hatred.api.util.ArgTypes;
import net.vinh.hatred.api.util.Args;
import net.vinh.hatred.api.util.MutableArgs;

import java.util.concurrent.atomic.AtomicReference;

public class ExampleAbility extends Ability {
    public ExampleAbility() {
        super(500, 30, Long.MAX_VALUE);
    }

    private final AtomicReference<Float> damage = new AtomicReference<>(10f);

    @Override
    public void cast(AbilityTimeline timeline, LivingEntity caster, Args args) {
        if(!(caster.getWorld() instanceof ServerWorld world)) return;

        float baseDamage = 5f;

        MutableArgs keeper = Args.ofMutable(10f);

        timeline.atTick(0, () -> {
            caster.teleport(caster.getX(), caster.getY() + 100, caster.getZ());
            caster.movementFreeze();
        });

        timeline.atTick(60, () -> keeper.set(0, keeper.getOrThrow(0, ArgTypes.FLOAT) + baseDamage), AbilityTimeline.KeyframePolicy.REPEATABLE);

        timeline.atTick(80, () -> {
            if(caster instanceof ServerPlayerEntity) {
                timeline.reverseTo(60);
                caster.sendMessage(Text.of(keeper.getOrThrow(0, ArgTypes.FLOAT).toString()));
            } else {
                keeper.set(0, keeper.getOrThrow(0, ArgTypes.FLOAT) * 10);
                timeline.skipTo(Long.MAX_VALUE);
            }
        }, AbilityTimeline.KeyframePolicy.REPEATABLE);

        timeline.atTick(Long.MAX_VALUE, () -> {
            Box doom = caster.getBoundingBox().expand(100);
            world.getOtherEntities(caster, doom).forEach(entity -> entity.damage(caster.getDamageSources().magic(), keeper.getOrThrow(0, ArgTypes.FLOAT)));
        });
    }

    @Override
    public void onFinished(LivingEntity caster, Args args) {
        caster.completeUnfreeze();
    }

    @Override
    public void onCancelled(LivingEntity caster, Args args) {
        caster.completeUnfreeze();
    }
}
