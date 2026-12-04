package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.server.ShockwaveLanding;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Observes every landing that reaches {@code LivingEntity#causeFallDamage} on the logical server
 * and hands server players to {@link ShockwaveLanding}. Block.fallOn calls this for every landing
 * (including reduced-damage surfaces), exactly once, with the real fall distance.
 *
 * <p>Registered in nebulaclient.visual.mixins.json ({@code required}, {@code defaultRequire = 1}),
 * so a wrong target fails visibly at startup instead of the effect silently never firing.</p>
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityShockwaveMixin {
    @Inject(method = "causeFallDamage", at = @At("HEAD"))
    private void nebulaclient$shockwaveOnLanding(double fallDistance, float damageMultiplier,
                                                  DamageSource damageSource,
                                                  CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof ServerPlayer player)) return;
        ShockwaveLanding.noteHook(fallDistance);
        if (NebulaConfig.get().shockwaveEnabled) {
            ShockwaveLanding.onLanding(player, fallDistance);
        }
    }
}
