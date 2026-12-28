package com.soundify.mixin.client.combat;

import com.soundify.sound.trigger.SoundTriggers;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1674;
import net.minecraft.class_1792;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_7923;
import net.minecraft.class_9236;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1657.class)
public class ProjectileDeflectSoundMixin {
   @Unique
   private static final Map<Integer, Long> soundify$deflectedEntities = new HashMap<>();
   @Unique
   private static final long DEFLECT_COOLDOWN_MS = 1000L;

   @Unique
   private boolean soundify$isDeflectableProjectile(class_1297 var1) {
      return var1 instanceof class_1674 || var1 instanceof class_9236;
   }

   @Unique
   private boolean soundify$isWeaponDeflectItem(class_1792 var1) {
      String var2 = class_7923.field_41178.method_10221(var1).method_12832();
      return var2.endsWith("_sword")
         || var2.equals("sword")
         || var2.endsWith("_spear")
         || var2.equals("spear")
         || var2.endsWith("_axe")
         || var2.endsWith("_shovel")
         || var2.endsWith("_pickaxe")
         || var2.endsWith("_trident")
         || var2.equals("trident")
         || var2.endsWith("_mace")
         || var2.equals("mace")
         || var2.endsWith("_hoe");
   }

   @Inject(method = "method_7324", at = @At("HEAD"))
   private void soundify$onProjectileDeflect(class_1297 var1, CallbackInfo var2) {
      class_1657 var3 = (class_1657)this;
      if (var3.method_73183().method_8608() && this.soundify$isDeflectableProjectile(var1)) {
         if (var3 == class_310.method_1551().field_1724) {
            int var4 = var1.method_5628();
            long var5 = System.currentTimeMillis();
            Long var7 = soundify$deflectedEntities.get(var4);
            if (var7 == null || var5 - var7 > 1000L) {
               class_3414 var8 = this.soundify$isWeaponDeflectItem(var3.method_6047().method_7909())
                  ? SoundTriggers.get("deflect_weapon")
                  : SoundTriggers.get("deflect_entity");
               soundify$deflectedEntities.put(var4, var5);
               var3.method_73183().method_43128(var3, var1.method_23317(), var1.method_23318(), var1.method_23321(), var8, class_3419.field_15248, 0.7F, 1.0F);
               soundify$deflectedEntities.entrySet().removeIf(var2x -> var5 - var2x.getValue() > 2000L);
            }
         }
      }
   }
}
