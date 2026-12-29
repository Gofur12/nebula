package dev.nebula.client.mixin;

import com.soundify.sound.CombatCueTracker;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class SoundifyHealthMixin {
    @Inject(method = "setHealth", at = @At("HEAD"))
    private void soundify$health(float health, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity)(Object)this;
        if (entity.level().isClientSide()) {
            CombatCueTracker.healthChanged(entity, entity.getHealth(), health);
        }
    }
}
