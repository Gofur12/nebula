package com.soundify.feature.movement;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_10255;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1688;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class LocalPlayerMountSoundHandler {
   private static final String BOAT_RIDE_SOUND = "boat_ride";
   private static boolean wasSleeping;
   private static final float VOLUME = 0.8F;
   private static final String BED_SLEEP_SOUND = "bed_sleep";
   private static class_746 trackedPlayer;
   private static class_1297 previousVehicle;
   private static final String MOB_RIDE_SOUND = "mob_ride";
   private static final String MINECART_RIDE_SOUND = "minecart_ride";

   private static String rideSoundId(class_1297 var0) {
      if (var0 instanceof class_10255) {
         return "boat_ride";
      } else if (var0 instanceof class_1688) {
         return "minecart_ride";
      } else {
         return var0 instanceof class_1309 ? "mob_ride" : null;
      }
   }

   private static void play(class_746 var0, String var1) {
      SoundPlayback.playOnPlayerConfigured(var0, var1, 0.8F);
   }

   public static void onClientTick(class_310 var0) {
      class_746 var1 = var0 == null ? null : var0.field_1724;
      if (var1 == null || var1.method_73183() == null) {
         reset();
      } else if (var1 != trackedPlayer) {
         trackedPlayer = var1;
         previousVehicle = var1.method_5854();
         wasSleeping = var1.method_6113();
      } else {
         boolean var2 = var1.method_6113();
         if (!wasSleeping && var2) {
            play(var1, "bed_sleep");
         }

         class_1297 var3 = var1.method_5854();
         if (var3 != previousVehicle && var3 != null) {
            String var4 = rideSoundId(var3);
            if (var4 != null) {
               play(var1, var4);
            }
         }

         wasSleeping = var2;
         previousVehicle = var3;
      }
   }

   private LocalPlayerMountSoundHandler() {
   }

   private static void reset() {
      trackedPlayer = null;
      previousVehicle = null;
      wasSleeping = false;
   }
}
