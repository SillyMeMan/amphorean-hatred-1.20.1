package net.vinh.hatred.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.vinh.hatred.api.afterimage.AfterimagePlayerEntity;
import net.vinh.hatred.networking.afterimage.AfterimageNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerManager.class)
public abstract class PlayerManagerMixin {
    @Inject(method = "loadPlayerData", at = @At(value = "RETURN", shift = At.Shift.BEFORE))
    private void hatred$fixStartingPos(ServerPlayerEntity player, CallbackInfoReturnable<NbtCompound> cir) {
        if(player instanceof AfterimagePlayerEntity) {
            ((AfterimagePlayerEntity) player).fixStartingPos.run();
        }
    }

    @ModifyExpressionValue(method = "onPlayerConnect", at = @At(value = "NEW", target = "(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/network/ClientConnection;Lnet/minecraft/server/network/ServerPlayerEntity;)Lnet/minecraft/server/network/ServerPlayNetworkHandler;"))
    private ServerPlayNetworkHandler hatred$replaceNetworkHandler(ServerPlayNetworkHandler original, ClientConnection connection, ServerPlayerEntity player) {
        if(original.getPlayer() instanceof AfterimagePlayerEntity) {
            return new AfterimageNetworkHandler(original.player.getServer(), connection, (AfterimagePlayerEntity) player);
        } else {
            return original;
        }
    }

    @ModifyExpressionValue(method = "respawnPlayer", at = @At(value = "NEW", target = "(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/world/ServerWorld;Lcom/mojang/authlib/GameProfile;)Lnet/minecraft/server/network/ServerPlayerEntity;"))
    public ServerPlayerEntity makePlayerForRespawn(ServerPlayerEntity original, ServerPlayerEntity player, boolean alive) {
        if (original instanceof AfterimagePlayerEntity) {
            return AfterimagePlayerEntity.respawnAfterimage(player.server, (ServerWorld) original.getWorld(), original.getGameProfile());
        }
        return original;
    }
}
