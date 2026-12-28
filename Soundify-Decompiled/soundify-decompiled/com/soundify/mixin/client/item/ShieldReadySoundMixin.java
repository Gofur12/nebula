package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPlayback;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.class_1796;
import net.minecraft.class_1799;
import net.minecraft.class_1819;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1796.class)
public class ShieldReadySoundMixin {
   @Unique
   private final Set<class_2960> soundify$shieldCooldowns = new HashSet<>();

   @Unique
   private boolean soundify$isShieldGroup(class_1799 var1, class_2960 var2) {
      return var1.method_7909() instanceof class_1819 && ((class_1796)this).method_62836(var1).equals(var2);
   }

   @Inject(method = "method_7901", at = @At("TAIL"))
   private void soundify$onShieldReady(class_2960 var1, CallbackInfo var2) {
      if (this.soundify$shieldCooldowns.remove(var1)) {
         class_746 var3 = class_310.method_1551().field_1724;
         if (var3 != null && var3.method_7357() == this && var3.method_5805() && !var3.method_7325()) {
            SoundPlayback.playOnPlayerConfigured(var3, "shield_ready", 1.0F);
         }
      }
   }

   @Inject(method = "method_7902", at = @At("TAIL"))
   private void soundify$onShieldDisabled(class_2960 var1, int var2, CallbackInfo var3) {
      class_746 var4 = class_310.method_1551().field_1724;
      if (var4 != null && var4.method_7357() == this && var2 > 0) {
         if (var1.equals(class_2960.method_60656("shield"))
            || this.soundify$isShieldGroup(var4.method_6047(), var1)
            || this.soundify$isShieldGroup(var4.method_6079(), var1)) {
            this.soundify$shieldCooldowns.add(var1);
         }
      }
   }
}
