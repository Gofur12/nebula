package dev.nebula.client.mixin;

import com.mojang.blaze3d.audio.SoundBuffer;
import com.soundify.sound.replacement.ReplacementRuntime;
import com.soundify.sound.replacement.WaveAudioStream;
import com.soundify.sound.replacement.ReplacementPcm;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundBufferLibrary.class)
public abstract class SoundifyBufferMixin {
    @Inject(method = "getCompleteBuffer", at = @At("HEAD"), cancellable = true)
    private void nebula$buffer(Identifier id, CallbackInfoReturnable<CompletableFuture<SoundBuffer>> cir) {
        var prepared = ReplacementRuntime.prepare(id);
        if (prepared == null) return;
        cir.setReturnValue(prepared.thenApplyAsync(path -> {
            try { return ReplacementPcm.buffer(path); }
            catch (IOException e) { throw new CompletionException(e); }
        }));
    }
    @Inject(method = "getStream", at = @At("HEAD"), cancellable = true)
    private void nebula$stream(Identifier id, boolean loop, CallbackInfoReturnable<CompletableFuture<AudioStream>> cir) {
        var prepared = ReplacementRuntime.prepare(id);
        if (prepared == null) return;
        cir.setReturnValue(prepared.thenApplyAsync(path -> {
            try { return WaveAudioStream.open(path, loop); }
            catch (IOException e) { throw new CompletionException(e); }
        }));
    }
}
