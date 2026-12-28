package com.soundify.feature.inventory;

import com.soundify.config.SoundifyConfig;
import com.soundify.sound.SoundPlayback;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class CraftingSoundRegistry {
   private static boolean initialized;
   private static Map<class_1792, List<CraftingSoundMappings.ResolvedAction>> itemSounds = Map.of();
   private static long lastPlayTime;
   private static final long COOLDOWN_MILLIS = 45L;

   private CraftingSoundRegistry() {
   }

   public static void init() {
      if (!initialized) {
         itemSounds = CraftingSoundMappings.resolve(CraftingSoundMappings.load());
         initialized = true;
      }
   }

   static boolean claimPlayback(long var0) {
      if (var0 - lastPlayTime < 45L) {
         return false;
      }

      lastPlayTime = var0;
      return true;
   }

   public static void playCraftSound(class_1799 var0) {
      if (SoundifyConfig.get().craftingSoundsEnabled() && var0 != null && !var0.method_7960()) {
         long var1 = System.currentTimeMillis();
         if (claimPlayback(var1)) {
            List var3 = itemSounds.get(var0.method_7909());
            if (var3 != null) {
               class_310 var4 = class_310.method_1551();
               class_746 var5 = var4.field_1724;
               if (var5 != null) {
                  for (CraftingSoundMappings.ResolvedAction var7 : var3) {
                     SoundPlayback.playOnPlayerConfigured(var5, var7.sound(), var7.volume(), SoundPlayback.applyConfiguredPitch(var7.sound(), var7.pitch()));
                  }
               }
            }
         }
      }
   }
}
