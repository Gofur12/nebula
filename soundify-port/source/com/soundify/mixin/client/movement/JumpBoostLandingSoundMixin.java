package com.soundify.mixin.client.movement;

import com.soundify.feature.movement.HeadHitSoundHandler;
import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1294;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1309.class)
public class JumpBoostLandingSoundMixin {
   @Unique
   private static final SoundPitch soundify$jumpPitch = new SoundPitch("player_jumpboost");
   @Unique
   private static final int soundify$JOIN_EFFECT_GRACE_TICKS = 20;

   @Inject(method = "method_6043", at = @At("HEAD"))
   private void soundify$onJump(CallbackInfo var1) {
      class_1309 var2 = (class_1309)this;
      if (var2 instanceof class_1657 var3) {
         if (var2.method_73183().method_8608() && var3 == class_310.method_1551().field_1724) {
            if (var3.field_6012 >= 20) {
               HeadHitSoundHandler.onJump(var3);
               if (var3.method_6059(class_1294.field_5913)) {
                  float var4 = soundify$jumpPitch.next(var2.method_73183().method_8409());
                  SoundPlayback.playOnPlayerConfigured(var3, SoundTriggers.get("player_jumpboost"), 0.4F, var4);
               }
            }
         }
      }
   }
}
