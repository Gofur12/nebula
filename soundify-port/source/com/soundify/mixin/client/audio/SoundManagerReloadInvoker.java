package com.soundify.mixin.client.audio;

import net.minecraft.class_1144;
import net.minecraft.class_3300;
import net.minecraft.class_3695;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(class_1144.class)
public interface SoundManagerReloadInvoker {
   @Invoker("method_18788")
   void soundify$apply(Object var1, class_3300 var2, class_3695 var3);

   @Invoker("method_18789")
   Object soundify$prepare(class_3300 var1, class_3695 var2);
}
