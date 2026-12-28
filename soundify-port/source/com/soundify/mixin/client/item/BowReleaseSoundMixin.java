package com.soundify.mixin.client.item;

import com.soundify.feature.item.arrow.LocalArrowSoundPacketTracker;
import com.soundify.feature.item.bow.BowUseSoundState;
import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1753;
import net.minecraft.class_1799;
import net.minecraft.class_1893;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_7924;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1753.class)
public class BowReleaseSoundMixin {
   private boolean soundify$isStillHoldingReleasedBow(class_1657 var1, class_1799 var2) {
      return var2 == var1.method_5998(class_1268.field_5808) || var2 == var1.method_5998(class_1268.field_5810);
   }

   @Inject(method = "method_7840", at = @At("RETURN"))
   private void onBowShoot(class_1799 var1, class_1937 var2, class_1309 var3, int var4, CallbackInfoReturnable<Boolean> var5) {
      if ((Boolean)var5.getReturnValue()) {
         if (var2.method_8608() && var3 instanceof class_1657 var6 && var6 == class_310.method_1551().field_1724) {
            if (BowUseSoundState.consumeRecentHotbarSwapCancel()) {
               return;
            }

            if (!this.soundify$isStillHoldingReleasedBow(var6, var1)) {
               return;
            }

            if (var6.method_5869()) {
               LocalArrowSoundPacketTracker.recordLocalShot(class_3417.field_14600, 1, var6.method_23317(), var6.method_23318(), var6.method_23321());
               SoundPlayback.playOnPlayerConfigured(var6, "arrow_shoot_underwater", 0.65F);
               return;
            }

            int var7 = var1.method_58657().method_57536(var2.method_30349().method_30530(class_7924.field_41265).method_46747(class_1893.field_9103));
            int var8 = var1.method_58657().method_57536(var2.method_30349().method_30530(class_7924.field_41265).method_46747(class_1893.field_9126));
            boolean var9 = false;
            if (var7 > 0) {
               SoundPlayback.playOnPlayerConfigured(var6, "bow_power", 0.65F);
               var9 = true;
            }

            if (var8 > 0) {
               SoundPlayback.playOnPlayerConfigured(var6, "bow_flame", 0.65F);
               var9 = true;
            }

            if (!var9) {
               SoundPlayback.playOnPlayerConfigured(var6, "bow_shoot", 0.65F);
            }
         }
      }
   }

   @Redirect(
      method = "method_7840",
      require = 0,
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1937;method_43128(Lnet/minecraft/class_1297;DDDLnet/minecraft/class_3414;Lnet/minecraft/class_3419;FF)V"
      )
   )
   private void cancelVanillaSound(
      class_1937 var1, class_1297 var2, double var3, double var5, double var7, class_3414 var9, class_3419 var10, float var11, float var12
   ) {
   }
}
