package com.soundify.mixin.client.audio;

import java.util.Map;
import net.minecraft.class_1110;
import net.minecraft.class_2960;
import net.minecraft.class_3298;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "net/minecraft/class_1144$class_4009")
public interface SoundManagerPreparationsAccessor {
   @Accessor("field_40577")
   Map<class_2960, class_3298> soundify$getSoundCache();

   @Invoker("method_18187")
   void soundify$handleRegistration(class_2960 var1, class_1110 var2);
}
