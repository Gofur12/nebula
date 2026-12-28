package com.soundify.mixin.client.network;

import com.soundify.feature.block.RespawnAnchorExplosionTracker;
import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1548;
import net.minecraft.class_1674;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2664;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public abstract class ExplosionSoundReplacementMixin {
   @Unique
   private static final float CRYSTAL_SOUND_DISTANCE_PER_VOLUME = 16.0F;
   @Unique
   private static final class_3414 ANCHOR_BOOM = SoundTriggers.get("anchor_boom");
   @Unique
   private static final SoundPitch CRYSTAL_PITCH = new SoundPitch("crystal_boom");
   @Unique
   private static final class_3414 CREEPER_BOOM = SoundTriggers.get("creeper_boom");
   @Shadow
   private class_638 field_3699;
   @Unique
   private static final float EXPLOSION_SEARCH_RADIUS = 3.0F;
   @Unique
   private float soundify$currentExplosionRadius = 0.0F;
   @Unique
   private static final class_3414 CRYSTAL_BOOM = SoundTriggers.get("crystal_boom");
   @Unique
   private static final double EXPLOSION_CENTER_MAX_DISTANCE = 0.5;
   @Unique
   private static final float MIN_AUDIBLE_CRYSTAL_VOLUME = 0.02F;

   @Unique
   private static class_3414 soundify$getCustomExplosionSound(class_638 var0, double var1, double var3, double var5, float var7) {
      if (RespawnAnchorExplosionTracker.consumeIfMatches(var1, var3, var5)) {
         return ANCHOR_BOOM;
      }

      class_243 var8 = new class_243(var1, var3, var5);
      class_238 var9 = new class_238(var1 - 3.0, var3 - 3.0, var5 - 3.0, var1 + 3.0, var3 + 3.0, var5 + 3.0);
      List var10 = var0.method_8335(null, var9);

      for (class_1297 var12 : var10) {
         if (var12 instanceof class_1674 && var12.method_5805() && !var12.method_31481() && var12.method_5707(var8) <= 1.0) {
            return SoundTriggers.get("fireball_boom");
         }
      }

      for (class_1297 var19 : var10) {
         if (!var19.method_31481() && var19.method_5805()) {
            double var13 = var19.method_5707(var8);
            if (var19 instanceof class_1548 var15) {
               double var16 = Math.sqrt(var13);
               if (var16 > 0.5) {
                  continue;
               }

               if (var15.method_7007() > 0 || var15.method_7000()) {
                  return CREEPER_BOOM;
               }
            }

            if (var19 instanceof class_1511 && var13 <= 9.0) {
               return CRYSTAL_BOOM;
            }
         }
      }

      return var7 >= 5.9F && var7 <= 6.1F ? CRYSTAL_BOOM : null;
   }

   @Unique
   private static float soundify$crystalVolumeFromPacketPosition(double var0, double var2, double var4, float var6) {
      class_310 var7 = class_310.method_1551();
      class_746 var8 = var7.field_1724;
      if (var8 == null) {
         return var6;
      }

      float var9 = Math.max(0.0F, var6);
      float var10 = Math.max(16.0F, 16.0F * var9);
      double var11 = Math.sqrt(var8.method_5649(var0, var2, var4));
      if (var11 >= var10) {
         return 0.0F;
      }

      float var13 = 1.0F - (float)(var11 / var10);
      return var9 * var13;
   }

   @Inject(method = "method_11124", at = @At("HEAD"))
   private void soundify$captureExplosionRadius(class_2664 var1, CallbackInfo var2) {
      this.soundify$currentExplosionRadius = var1.comp_4594();
   }

   @Redirect(
      method = "method_11124",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_638;method_8486(DDDLnet/minecraft/class_3414;Lnet/minecraft/class_3419;FFZ)V")
   )
   private void soundify$redirectExplosionSound(
      class_638 var1, double var2, double var4, double var6, class_3414 var8, class_3419 var9, float var10, float var11, boolean var12
   ) {
      class_3414 var13 = var8.comp_3319().equals(((class_3414)class_3417.field_15152.comp_349()).comp_3319())
         ? soundify$getCustomExplosionSound(var1, var2, var4, var6, this.soundify$currentExplosionRadius)
         : null;
      if (var13 != null) {
         float var15 = var10;
         float var14;
         if (var13 == CRYSTAL_BOOM) {
            var14 = CRYSTAL_PITCH.next();
            var15 = soundify$crystalVolumeFromPacketPosition(var2, var4, var6, var10);
            if (var15 <= 0.02F) {
               return;
            }
         } else {
            var14 = SoundPlayback.applyConfiguredPitch(var13, var11);
         }

         SoundPlayback.playLocalConfigured(var1, var2, var4, var6, var13, var9, var15, var14, var12);
      } else {
         var1.method_8486(var2, var4, var6, var8, var9, var10, var11, var12);
      }
   }
}
