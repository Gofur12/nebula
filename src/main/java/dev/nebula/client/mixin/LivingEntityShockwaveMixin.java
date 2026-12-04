package dev.nebula.client.mixin;

import dev.nebula.server.ShockwaveLanding;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityShockwaveMixin {
    /** Hook the actual 1.21.x fall-damage method; handleFallDamage is not a LivingEntity target. */
    // require = 0 until causeFallDamage(double, float, DamageSource) is confirmed as the
    // 1.21.11 landing hook. Once verified, drop require = 0 so a wrong signature fails
    // visibly at launch instead of silently disabling the shockwave.
    @Inject(method = "causeFallDamage", at = @At("HEAD"), require = 0)
    private void nebulaclient$shockwaveOnLanding(double fallDistance, float damageMultiplier,
                                                  DamageSource damageSource,
                                                  CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer player
                && dev.nebula.client.config.NebulaConfig.get().shockwaveEnabled) {
            ShockwaveLanding.onLanding(player, fallDistance);
        }
    }
}
