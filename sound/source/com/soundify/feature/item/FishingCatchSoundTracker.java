package com.soundify.feature.item;

import com.soundify.sound.SoundPlayback;
import java.lang.ref.WeakReference;
import java.util.UUID;
import net.minecraft.class_1299;
import net.minecraft.class_1536;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2604;
import net.minecraft.class_310;

public final class FishingCatchSoundTracker {
   private static FishingCatchSoundTracker.PendingCatch pending;
   private static WeakReference<class_1536> bitingHook = new WeakReference<>(null);

   public static void onReel(class_1657 var0) {
      class_1536 var1 = var0.field_7513;
      if (pending == null || var1 == null || !pending.hookId().equals(var1.method_5667()) || expired(pending)) {
         pending = null;
         if (var1 != null && var1 == bitingHook.get() && !var1.method_31481() && var1.method_24921() == var0) {
            pending = new FishingCatchSoundTracker.PendingCatch(
               var1.method_5667(), new WeakReference<>(var0), var1.method_73189(), var0.method_73189(), System.nanoTime()
            );
         }
      }
   }

   private static boolean expired(FishingCatchSoundTracker.PendingCatch var0) {
      return System.nanoTime() - var0.startedAt() > 5000000000L;
   }

   public static void onLootSpawn(class_2604 var0) {
      if (pending != null) {
         class_310 var1 = class_310.method_1551();
         if (var1.field_1724 == null || pending.player().get() != var1.field_1724 || var1.field_1687 != var1.field_1724.method_73183() || expired(pending)) {
            pending = null;
         } else if (var0.method_11169() == class_1299.field_6052) {
            class_243 var2 = new class_243(var0.method_11175(), var0.method_11174(), var0.method_11176());
            if (!(var2.method_1025(pending.position()) > 1.0)) {
               class_243 var3 = pending.playerPosition().method_1020(var2);
               class_243 var4 = var3.method_1021(0.1).method_1031(0.0, Math.sqrt(var3.method_1033()) * 0.08, 0.0);
               if (!(var0.method_73084().method_1025(var4) > 0.04)) {
                  pending = null;
                  bitingHook.clear();
                  SoundPlayback.playOnPlayerConfigured(var1.field_1724, "fishing_reel_entity", 1.0F);
               }
            }
         }
      }
   }

   public static void onBiteUpdated(class_1536 var0, boolean var1) {
      if (var1) {
         bitingHook = new WeakReference<>(var0);
      } else if (bitingHook.get() == var0) {
         bitingHook.clear();
      }
   }

   private FishingCatchSoundTracker() {
   }

   private record PendingCatch(UUID hookId, WeakReference<class_1657> player, class_243 position, class_243 playerPosition, long startedAt) {
   }
}
