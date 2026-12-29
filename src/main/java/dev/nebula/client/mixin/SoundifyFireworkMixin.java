package dev.nebula.client.mixin;

import com.soundify.sound.CrossbowFireworkTracker;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FireworkRocketEntity.class)
public abstract class SoundifyFireworkMixin {
    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void soundify$markExplosion(byte event, CallbackInfo ci) {
        if (event == 17) {
            var rocket = (FireworkRocketEntity)(Object)this;
            if (CrossbowFireworkTracker.matches(rocket)) {
                com.soundify.sound.SoundifyPlayback.movement("firework_impact", 1.0F, 0.65F);
            }
        }
    }
}
