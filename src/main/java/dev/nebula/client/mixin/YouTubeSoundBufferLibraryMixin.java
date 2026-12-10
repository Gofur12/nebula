package dev.nebula.client.mixin;

import dev.nebula.client.music.youtube.YouTubeMinecraftAudioBridge;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

/** Supplies Nebula's live PCM stream for its synthetic YouTube sound identifier. */
@Mixin(SoundBufferLibrary.class)
public abstract class YouTubeSoundBufferLibraryMixin {
    @Inject(method = "getStream", at = @At("HEAD"), cancellable = true)
    private void nebula$openYouTubePcmStream(ResourceLocation id, boolean repeatInstantly,
                                               CallbackInfoReturnable<CompletableFuture<AudioStream>> cir) {
        if (!YouTubeMinecraftAudioBridge.matches(id)) return;
        AudioStream stream = YouTubeMinecraftAudioBridge.openStream();
        if (stream != null) cir.setReturnValue(CompletableFuture.completedFuture(stream));
    }
}
