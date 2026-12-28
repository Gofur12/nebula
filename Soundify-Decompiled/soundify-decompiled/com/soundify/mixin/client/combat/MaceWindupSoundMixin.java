package com.soundify.mixin.client.combat;

import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_746;
import net.minecraft.class_7923;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_746.class)
public class MaceWindupSoundMixin {
   @Unique
   private boolean soundify$wasAboveWindupDistance;
   @Unique
   private class_2338 soundify$cachedGroundFeet;
   @Unique
   private class_1937 soundify$cachedGroundLevel;
   @Unique
   private int soundify$cachedGroundDistance;
   @Unique
   private static final SoundPitch soundify$maceWindupPitch = new SoundPitch("mace_windup");
   @Unique
   private static final int soundify$WINDUP_GROUND_DISTANCE = 15;
   @Unique
   private boolean soundify$playedMaceWindup = false;
   @Unique
   private long soundify$cachedGroundTick;
   @Unique
   private static final float soundify$SMASH_FALL_DISTANCE = 1.5F;

   @Unique
   private boolean soundify$isAxeOrSpear(class_1792 var1) {
      String var2 = class_7923.field_41178.method_10221(var1).method_12832();
      return var2.endsWith("_axe") || var2.equals("axe") || var2.endsWith("_spear") || var2.equals("spear");
   }

   public MaceWindupSoundMixin() {
      this.soundify$wasAboveWindupDistance = false;
      this.soundify$cachedGroundTick = Long.MIN_VALUE;
      this.soundify$cachedGroundDistance = -1;
   }

   @Unique
   private int soundify$groundDistanceBelow(class_746 var1) {
      class_2338 var2 = var1.method_24515();
      long var3 = var1.method_73183().method_75260();
      if (var1.method_73183() == this.soundify$cachedGroundLevel && var2.equals(this.soundify$cachedGroundFeet) && var3 - this.soundify$cachedGroundTick <= 2L) {
         return this.soundify$cachedGroundDistance;
      }

      for (int var5 = 1; var5 <= 15; var5++) {
         class_2338 var6 = var2.method_10087(var5);
         if (!var1.method_73183().method_8320(var6).method_26220(var1.method_73183(), var6).method_1110()) {
            this.soundify$cachedGroundFeet = var2;
            this.soundify$cachedGroundLevel = var1.method_73183();
            this.soundify$cachedGroundTick = var3;
            this.soundify$cachedGroundDistance = var5;
            return var5;
         }
      }

      this.soundify$cachedGroundFeet = var2;
      this.soundify$cachedGroundLevel = var1.method_73183();
      this.soundify$cachedGroundTick = var3;
      this.soundify$cachedGroundDistance = -1;
      return -1;
   }

   @Inject(method = "method_5773", at = @At("HEAD"))
   private void onTick(CallbackInfo var1) {
      class_746 var2 = (class_746)this;
      boolean var3 = var2.method_6047().method_31574(class_1802.field_49814);
      boolean var4 = this.soundify$isAxeOrSpear(var2.method_6047().method_7909());
      boolean var5 = var3 || var4 && this.soundify$hasMaceInHotbar(var2);
      boolean var6 = var5 && !var2.method_24828() && !var2.method_5799() && !var2.method_5771() && !var2.method_6128();
      double var7 = var2.method_18798().field_1351;
      boolean var9 = var6 && var7 < 0.0;
      if (var6 && this.soundify$playedMaceWindup && var7 > 0.08) {
         this.soundify$playedMaceWindup = false;
         this.soundify$wasAboveWindupDistance = false;
      }

      if (!var9) {
         if (!var5 || var2.method_24828() || var2.field_6017 <= 0.0) {
            this.soundify$playedMaceWindup = false;
            this.soundify$wasAboveWindupDistance = false;
         }
      } else {
         int var10 = this.soundify$groundDistanceBelow(var2);
         if (var9 && var10 == -1) {
            this.soundify$wasAboveWindupDistance = true;
         }

         boolean var11 = this.soundify$wasAboveWindupDistance && var2.field_6017 > 1.5 && var10 > 0;
         if (var11) {
            if (!this.soundify$playedMaceWindup) {
               float var12 = soundify$maceWindupPitch.next(var2.method_73183().method_8409());
               SoundPlayback.playOnPlayerConfigured(var2, SoundTriggers.get("mace_windup"), 0.8F, var12);
               this.soundify$playedMaceWindup = true;
            }
         } else {
            if (!var5 || var2.method_24828() || var2.field_6017 <= 0.0) {
               this.soundify$playedMaceWindup = false;
               this.soundify$wasAboveWindupDistance = false;
            }
         }
      }
   }

   @Unique
   private boolean soundify$hasMaceInHotbar(class_746 var1) {
      for (int var2 = 0; var2 < 9; var2++) {
         if (var1.method_31548().method_5438(var2).method_31574(class_1802.field_49814)) {
            return true;
         }
      }

      return false;
   }
}
