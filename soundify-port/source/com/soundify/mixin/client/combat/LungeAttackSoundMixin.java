package com.soundify.mixin.client.combat;

import com.soundify.feature.combat.CombatSoundHandler;
import com.soundify.sound.SoundPlayback;
import net.minecraft.class_12125;
import net.minecraft.class_12126;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1893;
import net.minecraft.class_310;
import net.minecraft.class_636;
import net.minecraft.class_7924;
import net.minecraft.class_9334;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_636.class)
public class LungeAttackSoundMixin {
   private static final int MIN_LUNGE_FOOD_LEVEL = 7;

   @Inject(method = "method_75407", at = @At("HEAD"))
   private void onSpearJabWithLunge(class_12126 var1, class_12125 var2, CallbackInfo var3) {
      class_310 var4 = class_310.method_1551();
      if (var4.field_1724 != null && var4.field_1687 != null && !var4.field_1724.method_5765()) {
         class_1799 var5 = var4.field_1724.method_6047();
         int var6 = var5.method_7960()
            ? 0
            : var5.method_58657().method_57536(var4.field_1687.method_30349().method_30530(class_7924.field_41265).method_46747(class_1893.field_63420));
         boolean var7 = var6 > 0 && (var4.field_1724.method_68878() || var4.field_1724.method_7344().method_7586() >= 7);
         CombatSoundHandler.getInstance().onSpearAttack();
         if (var7) {
            SoundPlayback.playOnPlayerConfigured(var4.field_1724, "lunge_attack", 0.5F);
         }
      }
   }

   @Inject(method = "method_2919", at = @At("HEAD"))
   private void onSpearChargeStart(class_1657 var1, class_1268 var2, CallbackInfoReturnable<class_1269> var3) {
      class_310 var4 = class_310.method_1551();
      if (var1 == var4.field_1724 && var2 == class_1268.field_5808) {
         if (var1.method_5998(var2).method_57826(class_9334.field_63632)) {
            CombatSoundHandler.getInstance().onSpearChargeStart();
         }
      }
   }
}
