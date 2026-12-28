package com.soundify.mixin.client.item;

import com.soundify.feature.item.projectile.EnderPearlImpactSound;
import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1675;
import net.minecraft.class_1684;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1684.class)
public class EnderPearlImpactSoundMixin implements EnderPearlImpactSound {
   @Unique
   private boolean soundify$playedImpact;
   @Unique
   private class_239 soundify$firstImpact;

   @Inject(method = "method_7488", at = @At("HEAD"))
   private void soundify$onPearlImpact(class_239 var1, CallbackInfo var2) {
      class_1684 var3 = (class_1684)this;
      if (var3.method_73183().method_8608() && this.soundify$firstImpact == null && var1.method_17783() != class_240.field_1333) {
         this.soundify$firstImpact = var1;
      }
   }

   @Unique
   @Override
   public void soundify$onServerRemoval() {
      class_1684 var1 = (class_1684)this;
      class_746 var2 = class_310.method_1551().field_1724;
      if (var1.method_73183() instanceof class_638 var3 && !this.soundify$playedImpact && var2 != null && var1.method_24921() == var2) {
         class_239 var6 = this.soundify$firstImpact;
         if (var6 == null) {
            var6 = class_1675.method_49997(var1, var1x -> var1x.method_5863() && !var1x.method_7325() && var1x != var1.method_24921());
         }

         if (var6.method_17783() != class_240.field_1333) {
            this.soundify$playedImpact = true;
            class_243 var5 = var6.method_17784();
            SoundPlayback.playLocalConfigured(
               var3, var5.method_10216(), var5.method_10214(), var5.method_10215(), "pearl_break", class_3419.field_15248, 1.0F, false
            );
         }
      }
   }
}
