package dev.nebula.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.HitResult;
import com.soundify.sound.SoundifyPlayback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownEnderpearl.class)
public abstract class SoundifyPearlMixin implements com.soundify.feature.item.PearlImpact {
    @Unique private HitResult soundify$impact;
    @Inject(method = "onHit", at = @At("HEAD"))
    private void soundify$hit(HitResult hit, CallbackInfo ci) {
        if (hit.getType() != HitResult.Type.MISS && soundify$impact == null) soundify$impact = hit;
    }
    @Override
    public void soundify$removed() {
        ThrownEnderpearl pearl = (ThrownEnderpearl)(Object)this;
        var player = Minecraft.getInstance().player;
        if (!pearl.level().isClientSide() || player == null || pearl.getOwner() != player) return;
        // Server bisa menghapus pearl sebelum client mendeteksi tabrakan; pemain sudah pindah ke situ.
        if (soundify$impact != null || player.distanceToSqr(pearl) <= 16) {
            SoundifyPlayback.movement("pearl_break", 1f, 1f);
            soundify$impact = null;
        }
    }
}
