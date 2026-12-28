package com.soundify.mixin.client.audio;

import com.soundify.sound.replacement.ExternalAudioStreamFactory;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.class_2960;
import net.minecraft.class_4234;
import net.minecraft.class_4237;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_4237.class)
public abstract class CustomAudioStreamMixin {
   @Inject(method = "method_19744", at = @At("HEAD"), cancellable = true)
   private void soundify$openCustomAudioStream(class_2960 var1, boolean var2, CallbackInfoReturnable<CompletableFuture<class_4234>> var3) {
      if (ExternalAudioStreamFactory.hasSource(var1)) {
         var3.setReturnValue(CompletableFuture.supplyAsync(() -> {
            try {
               return ExternalAudioStreamFactory.open(var1, var2);
            } catch (IOException var3x) {
               throw new CompletionException(var3x);
            }
         }));
      }
   }
}
