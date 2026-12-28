package com.soundify.feature.item.projectile;

import com.soundify.sound.trigger.SoundTriggers;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1297;
import net.minecraft.class_1680;
import net.minecraft.class_1681;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import net.minecraft.class_3419;

public final class ProjectileImpactSoundHandler {
   private static final long EVENT_DEDUPE_TICKS = 20L;
   private static final double REMOVE_FALLBACK_MAX_DISTANCE_SQ = 4096.0;
   private static final double SNOWBALL_IMPACT_SOUND_MAX_DISTANCE_SQ = 256.0;
   private static final Map<Integer, Long> RECENT_ENTITY_EVENTS = new HashMap<>();

   private ProjectileImpactSoundHandler() {
   }

   private static void playEggImpact(class_1681 var0) {
      if (var0.method_73183().method_8608()) {
         var0.method_73183()
            .method_8486(
               var0.method_23317(), var0.method_23318(), var0.method_23321(), SoundTriggers.get("egg_break"), class_3419.field_15256, 0.5F, 2.0F, false
            );
      }
   }

   private static boolean shouldPlayRemoveFallback(class_1297 var0) {
      if ((var0 instanceof class_1680 || var0 instanceof class_1681) && var0.method_73183().method_8608()) {
         cleanup(var0.method_73183());
         Long var1 = RECENT_ENTITY_EVENTS.remove(var0.method_5628());
         if (var1 != null && var0.method_73183().method_75260() - var1 <= 20L) {
            return false;
         }

         class_310 var2 = class_310.method_1551();
         return var2.field_1724 != null && var2.field_1724.method_5858(var0) <= 4096.0 && var0.field_6012 > 1;
      } else {
         return false;
      }
   }

   private static void playSnowballImpact(class_1680 var0) {
      if (var0.method_73183().method_8608()) {
         class_310 var1 = class_310.method_1551();
         if (var1.field_1724 != null && !(var1.field_1724.method_5858(var0) > 256.0)) {
            var0.method_73183()
               .method_8486(
                  var0.method_23317(), var0.method_23318(), var0.method_23321(), SoundTriggers.get("snowball_break"), class_3419.field_15256, 1.0F, 1.0F, false
               );
         }
      }
   }

   private static void markEntityEvent(class_1297 var0) {
      RECENT_ENTITY_EVENTS.put(var0.method_5628(), var0.method_73183().method_75260());
      cleanup(var0.method_73183());
   }

   public static void onEggEntityEvent(class_1681 var0) {
      markEntityEvent(var0);
      playEggImpact(var0);
   }

   public static void onEntityRemoved(class_1297 var0) {
      if (shouldPlayRemoveFallback(var0)) {
         if (var0 instanceof class_1680 var1) {
            playSnowballImpact(var1);
         } else if (var0 instanceof class_1681 var2) {
            playEggImpact(var2);
         }
      }
   }

   private static void cleanup(class_1937 var0) {
      long var1 = var0.method_75260();
      RECENT_ENTITY_EVENTS.entrySet().removeIf(var2 -> var1 - var2.getValue() > 20L);
   }

   public static void onSnowballEntityEvent(class_1680 var0) {
      markEntityEvent(var0);
      playSnowballImpact(var0);
   }
}
