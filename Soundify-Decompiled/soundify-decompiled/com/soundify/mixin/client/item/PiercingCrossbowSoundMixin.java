package com.soundify.mixin.client.item;

import com.soundify.feature.item.arrow.LocalArrowSoundPacketTracker;
import com.soundify.feature.item.crossbow.CrossbowReadySoundTracker;
import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1893;
import net.minecraft.class_1937;
import net.minecraft.class_2378;
import net.minecraft.class_310;
import net.minecraft.class_3417;
import net.minecraft.class_7924;
import net.minecraft.class_9278;
import net.minecraft.class_9334;
import net.minecraft.class_6880.class_6883;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1764.class)
public class PiercingCrossbowSoundMixin {
   @Inject(method = "method_7836", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1657;method_6019(Lnet/minecraft/class_1268;)V"))
   private void soundify$trackPiercingCrossbowLoad(class_1937 var1, class_1657 var2, class_1268 var3, CallbackInfoReturnable<class_1269> var4) {
      try {
         if (var1 == null || !var1.method_8608() || var2 != class_310.method_1551().field_1724) {
            return;
         }

         class_1799 var5 = var2.method_5998(var3);
         class_1799 var6 = var2.method_18808(var5);
         if (var6 != null && var6.method_31574(class_1802.field_8639)) {
            return;
         }

         class_2378 var7 = var1.method_30349().method_30530(class_7924.field_41265);
         class_6883 var8 = var7.method_46747(class_1893.field_9132);
         int var9 = var5.method_58657().method_57536(var8);
         if (var9 > 0) {
            CrossbowReadySoundTracker.recordPiercingLoad();
         }
      } catch (Throwable var10) {
      }
   }

   @Inject(method = "method_7777", at = @At("HEAD"))
   private void onCrossbowShoot(
      class_1937 var1, class_1309 var2, class_1268 var3, class_1799 var4, float var5, float var6, @Nullable class_1309 var7, CallbackInfo var8
   ) {
      try {
         if (var1 == null || !var1.method_8608() || !(var2 instanceof class_1657) || var2 != class_310.method_1551().field_1724) {
            return;
         }

         class_1657 var9 = (class_1657)var2;
         if (var4 == null) {
            return;
         }

         class_9278 var10 = (class_9278)var4.method_58695(class_9334.field_49649, class_9278.field_49298);
         int var11 = 0;
         if (var10 != null) {
            for (class_1799 var13 : var10.method_57437()) {
               if (var13 != null && !var13.method_31574(class_1802.field_8639)) {
                  var11++;
               }
            }
         }

         if (var9.method_5869() && var11 > 0) {
            LocalArrowSoundPacketTracker.recordLocalShot(class_3417.field_15187, var11, var9.method_23317(), var9.method_23318(), var9.method_23321());

            for (int var20 = 0; var20 < var11; var20++) {
               SoundPlayback.playOnPlayerConfigured(var9, "arrow_shoot_underwater", 0.65F);
            }

            return;
         }

         class_2378 var19 = var1.method_30349().method_30530(class_7924.field_41265);
         int var21 = 0;
         int var14 = 0;

         try {
            class_6883 var15 = var19.method_46747(class_1893.field_9132);
            var21 = var4.method_58657().method_57536(var15);
         } catch (Throwable var17) {
         }

         try {
            class_6883 var22 = var19.method_46747(class_1893.field_9108);
            var14 = var4.method_58657().method_57536(var22);
         } catch (Throwable var16) {
         }

         if (var21 > 0) {
            SoundPlayback.playOnPlayerConfigured(var9, "crossbow_piercing", 0.65F);
         }

         if (var14 > 0) {
            SoundPlayback.playOnPlayerConfigured(var9, "crossbow_multishoot", 0.65F);
         }
      } catch (Throwable var18) {
      }
   }
}
