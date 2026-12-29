package dev.nebula.client.mixin;

import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Saat Soundify ON, suara vanilla ditukar dengan versi di assets/soundify-vanilla.
 * Posisi, volume, pitch, dan kategori suara aslinya tetap; saat OFF semuanya vanilla.
 */
@Mixin(SoundManager.class)
public abstract class SoundifyVanillaMixin {
    @Inject(method = "getSoundEvent", at = @At("HEAD"), cancellable = true)
    private void soundify$replaceVanilla(Identifier id, CallbackInfoReturnable<WeighedSoundEvents> cir) {
        if (!com.soundify.config.SoundifyUiSettings.active() || !"minecraft".equals(id.getNamespace())) return;
        WeighedSoundEvents replacement = ((SoundManager) (Object) this)
                .getSoundEvent(Identifier.fromNamespaceAndPath("soundify-vanilla", id.getPath()));
        if (replacement != null) cir.setReturnValue(replacement);
    }
}
