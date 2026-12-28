package com.soundify.mixin.client.item;

import com.soundify.feature.item.FishingCatchSoundTracker;
import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1536;
import net.minecraft.class_2940;
import net.minecraft.class_310;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1536.class)
public class FishingHookEntitySoundMixin {
   @Final
   @Shadow
   private static class_2940<Boolean> field_23234;
   @Final
   @Shadow
   private static class_2940<Integer> field_7170;
   @Unique
   private boolean soundify$playedEntityReel;
   @Unique
   private boolean soundify$wasBiting;
   @Unique
   private boolean soundify$playedEntityHook;

   @Inject(method = "method_5711", at = @At("HEAD"))
   private void soundify$onEntityReeled(byte var1, CallbackInfo var2) {
      class_1536 var3 = (class_1536)this;
      if (var1 == 31 && var3.method_73183().method_8608() && !this.soundify$playedEntityReel) {
         class_746 var4 = class_310.method_1551().field_1724;
         if (var4 != null && var3.method_24921() == var4) {
            this.soundify$playedEntityReel = true;
            SoundPlayback.playOnPlayerConfigured(var4, "fishing_reel_entity", 1.0F);
         }
      }
   }

   @Inject(method = "method_5674", at = @At("RETURN"))
   private void soundify$onFishBite(class_2940<?> var1, CallbackInfo var2) {
      class_1536 var3 = (class_1536)this;
      if (var3.method_73183().method_8608() && field_23234.equals(var1)) {
         boolean var4 = (Boolean)var3.method_5841().method_12789(field_23234);
         boolean var5 = var4 && !this.soundify$wasBiting;
         this.soundify$wasBiting = var4;
         class_746 var6 = class_310.method_1551().field_1724;
         if (var6 != null && var3.method_24921() == var6) {
            FishingCatchSoundTracker.onBiteUpdated(var3, var4);
            if (var5) {
               SoundPlayback.playOnPlayerConfigured(var6, "fishing_hook_entity", 1.0F);
            }
         }
      }
   }

   @Inject(method = "method_5674", at = @At("RETURN"))
   private void soundify$onEntityHooked(class_2940<?> var1, CallbackInfo var2) {
      class_1536 var3 = (class_1536)this;
      if (var3.method_73183().method_8608() && !this.soundify$playedEntityHook && field_7170.equals(var1)) {
         class_746 var4 = class_310.method_1551().field_1724;
         if (var4 != null && var3.method_24921() == var4 && (Integer)var3.method_5841().method_12789(field_7170) > 0) {
            this.soundify$playedEntityHook = true;
            SoundPlayback.playOnPlayerConfigured(var4, "fishing_hook_entity", 1.0F);
         }
      }
   }
}
