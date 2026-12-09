package net.vinh.hatred.mixin.accessor;

import net.minecraft.entity.Entity;
import net.minecraft.world.entity.EntityChangeListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityAccessor {
    @Accessor("changeListener")
    EntityChangeListener hatred$accessChangeListener();

    @Accessor("removalReason")
    Entity.RemovalReason hatred$accessRemovalReason();

    @Accessor("removalReason")
    void hatred$setRemovalReason(Entity.RemovalReason reason);
}
