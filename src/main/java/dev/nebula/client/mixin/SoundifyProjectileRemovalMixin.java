package dev.nebula.client.mixin;

import net.minecraft.world.entity.Entity;
import com.soundify.feature.item.ProjectileImpactTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class SoundifyProjectileRemovalMixin {
    @Inject(method = "setRemoved", at = @At("HEAD"))
    private void soundify$removed(Entity.RemovalReason reason, CallbackInfo ci) {
        if (((Entity)(Object)this).isRemoved()) return;
        ProjectileImpactTracker.removed((Entity)(Object)this);
        if ((Object)this instanceof com.soundify.feature.item.PearlImpact pearl) pearl.soundify$removed();
    }
}
