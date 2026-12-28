package com.soundify.mixin.client.audio;

import java.nio.IntBuffer;
import net.minecraft.class_4225;
import org.lwjgl.BufferUtils;
import org.lwjgl.openal.ALC10;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(class_4225.class)
public abstract class AudioLibraryAuxiliarySendsMixin {
   @ModifyArgs(method = "method_19661", at = @At(value = "INVOKE", target = "Lorg/lwjgl/openal/ALC10;alcCreateContext(JLjava/nio/IntBuffer;)J"))
   private void soundify$requestAuxiliarySend(Args var1) {
      long var2 = (Long)var1.get(0);
      if (ALC10.alcIsExtensionPresent(var2, "ALC_EXT_EFX")) {
         int var4 = Math.min(2, ALC10.alcGetInteger(var2, 131075));
         if (var4 >= 1) {
            IntBuffer var5 = (IntBuffer)var1.get(1);
            IntBuffer var6 = var5 == null ? BufferUtils.createIntBuffer(0) : var5.duplicate();
            IntBuffer var7 = BufferUtils.createIntBuffer(var6.remaining() + 3);

            while (var6.remaining() >= 2) {
               int var8 = var6.get();
               if (var8 == 0) {
                  break;
               }

               int var9 = var6.get();
               if (var8 != 131075) {
                  var7.put(var8).put(var9);
               }
            }

            var7.put(131075).put(var4).put(0);
            var7.flip();
            var1.set(1, var7);
         }
      }
   }
}
