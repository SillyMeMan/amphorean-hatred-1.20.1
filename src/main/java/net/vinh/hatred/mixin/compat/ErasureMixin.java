package net.vinh.hatred.mixin.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import cyou.rimuru.rimulib.erase.ErasePolicy;
import cyou.rimuru.rimulib.erase.Erasure;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.vinh.hatred.cca.ModComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Erasure.class)
public abstract class ErasureMixin {
    @WrapOperation(method = "strike", at = @At(value = "INVOKE", target = "Lcyou/rimuru/rimulib/erase/ErasePolicy$Intercept;handled(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/entity/damage/DamageSource;)Z"))
    private static boolean hatred$preventStrike(ErasePolicy.Intercept instance, ServerWorld world, LivingEntity entity, DamageSource source, Operation<Boolean> original) {
        if(ModComponents.LIVING_ENTITY.get(entity).isPureInvulnerable) return true;
        return original.call(instance, world, entity, source);
    }

    @Inject(method = "hit", at = @At("HEAD"), cancellable = true)
    private static void hatred$preventHit(ErasePolicy policy, ServerWorld level, Entity victim, ServerPlayerEntity attacker, float damage, CallbackInfo ci) {
        if(!(victim instanceof LivingEntity livingVictim)) return;
        if(ModComponents.LIVING_ENTITY.get(livingVictim).isPureInvulnerable) ci.cancel();
    }
}
