package dev.nebula.client.mixin;

import dev.nebula.client.perf.Perf;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Membatasi partikel baru per tick supaya ledakan dan efek ramai tidak bikin patah. */
@Mixin(ParticleEngine.class)
public abstract class PerfParticleMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true, require = 0)
    private void nebula$limit(Particle particle, CallbackInfo ci) {
        if (Perf.dropParticle()) ci.cancel();
    }
}
