package dev.nebula.client.mixin;

import com.soundify.sound.SoundifyPlayback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Snowball.class, ThrownEgg.class})
public abstract class SoundifyProjectileImpactMixin {
    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void soundify$impact(byte event, CallbackInfo ci) {
        if (event != 3 || !com.soundify.config.SoundifyUiSettings.active()) return;
        Entity entity = (Entity)(Object)this;
        var player = Minecraft.getInstance().player;
        if (player == null || !entity.level().isClientSide()) return;
        com.soundify.feature.item.ProjectileImpactTracker.mark(entity);
        if (entity instanceof Snowball && player.distanceToSqr(entity) <= 256)
            SoundifyPlayback.movement("snowball_break", 1.0F, 0.65F);
        else if (entity instanceof ThrownEgg && player.distanceToSqr(entity) <= 4096)
            SoundifyPlayback.movement("egg_break", 2.0F, 0.325F);
    }
}
