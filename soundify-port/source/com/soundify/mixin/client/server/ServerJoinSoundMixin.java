package com.soundify.mixin.client.server;

import com.soundify.feature.gui.hud.JoinHintHandler;
import net.minecraft.class_2678;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public class ServerJoinSoundMixin {
   @Inject(method = "method_11120", at = @At("TAIL"))
   private void soundify$onServerJoin(class_2678 var1, CallbackInfo var2) {
      JoinHintHandler.schedule();
   }
}
