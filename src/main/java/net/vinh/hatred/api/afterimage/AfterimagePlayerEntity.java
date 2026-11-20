package net.vinh.hatred.api.afterimage;

import com.mojang.authlib.GameProfile;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySetHeadYawS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.UserCache;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.vinh.hatred.api.builders.DamageContextBuilder;
import net.vinh.hatred.networking.afterimage.AfterimageClientConnection;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicReference;

@SuppressWarnings("all")
public class AfterimagePlayerEntity extends ServerPlayerEntity {
    public Runnable fixStartingPos = () -> {};

    private float visibility = 1.0f;

    private AfterimagePlayerEntity(MinecraftServer server, ServerWorld world, GameProfile profile) {
        super(server, world, profile);
        this.setVelocity(Vec3d.ZERO);
    }

    public static AfterimagePlayerEntity createAndUpdatePositionsAndAngles(String username, @NotNull MinecraftServer server, Vec3d pos, float yaw, float pitch, RegistryKey<World> dimensionId) {
        ServerWorld worldIn = server.getWorld(dimensionId);
        UserCache.setUseRemote(false);
        GameProfile gameProfile;

        try {
            gameProfile = server.getUserCache().findByName(username).orElse(null);
        } finally {
            UserCache.setUseRemote(server.isDedicated() && server.isOnlineMode());
        }

        if(gameProfile == null) {
            gameProfile = new GameProfile(Uuids.getOfflinePlayerUuid(username), username);
        }

        if (gameProfile.getProperties().containsKey("textures")) {
            AtomicReference<GameProfile> result = new AtomicReference<>();
            SkullBlockEntity.loadProperties(gameProfile, result::set);
            gameProfile = result.get();
        }

        AfterimagePlayerEntity afterimagePlayer = new AfterimagePlayerEntity(server, worldIn, gameProfile);
        afterimagePlayer.fixStartingPos = () -> afterimagePlayer.refreshPositionAndAngles(pos.x, pos.y, pos.z, yaw, pitch);
        server.getPlayerManager().onPlayerConnect(new AfterimageClientConnection(NetworkSide.SERVERBOUND), afterimagePlayer);
        afterimagePlayer.teleport(worldIn, pos.x, pos.y, pos.z, (float) yaw, (float) pitch);
        afterimagePlayer.setHealth(20f);
        afterimagePlayer.unsetRemoved();
        afterimagePlayer.interactionManager.changeGameMode(GameMode.CREATIVE);
        server.getPlayerManager().sendToDimension(new EntitySetHeadYawS2CPacket(afterimagePlayer, (byte) (afterimagePlayer.headYaw * 256 / 360)), dimensionId);
        server.getPlayerManager().sendToDimension(new EntityPositionS2CPacket(afterimagePlayer), dimensionId);
        afterimagePlayer.dataTracker.set(PLAYER_MODEL_PARTS, (byte) 0x7f); // show all model layers (incl. capes)
        afterimagePlayer.getAbilities().flying = true;

        return afterimagePlayer;
    }

    public static ServerPlayerEntity respawnAfterimage(MinecraftServer server, ServerWorld world, GameProfile gameProfile) {
        return new AfterimagePlayerEntity(server, world, gameProfile);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource damageSource) {
        return true;
    }

    @Override
    public boolean damage(DamageSource source, float amount) { return false; }

    @Override
    public void kill() {}

    @Override
    public void kill(DamageContextBuilder builder) {}

    @Override
    public void onEquipStack(EquipmentSlot slot, ItemStack previous, ItemStack stack) {
        if (!isUsingItem()) super.onEquipStack(slot, previous, stack);
    }

    public float getVisibility() {
        return visibility;
    }

    public void setVisibility(float percentage) {
        if (!Float.isFinite(percentage) || percentage < 0 || percentage > 1) {
            throw new IllegalArgumentException(
                    "Visibility must be finite and between 0 and 1"
            );
        }

        this.visibility = percentage;
    }
}
