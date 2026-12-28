package com.soundify.feature.movement;

import com.soundify.client.SoundifyClientScheduler;
import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class HeadHitSoundHandler {
   private static final double UPWARD_VELOCITY_EPSILON = 0.02;
   private static boolean tickScheduled;
   private static final int SOUND_COOLDOWN_TICKS = 4;
   private static int ticksSinceJump = 1000;
   private static class_746 trackedPlayer;
   private static final int NO_RECENT_JUMP = 1000;
   private static int cooldownTicks;
   private static final SoundPitch HEAD_HIT_PITCH = new SoundPitch("headhit");
   private static final int JUMP_WINDOW_TICKS = 12;
   private static boolean roseAfterJump;

   private HeadHitSoundHandler() {
   }

   private static void scheduleTick() {
      if (!tickScheduled) {
         tickScheduled = true;
         SoundifyClientScheduler.schedule(1, HeadHitSoundHandler::onScheduledTick);
      }
   }

   private static void onScheduledTick() {
      tickScheduled = false;
      class_310 var0 = class_310.method_1551();
      class_746 var1 = var0.field_1724;
      if (var1 == null || var1.method_73183() == null) {
         reset();
      } else if (var1 != trackedPlayer) {
         trackedPlayer = var1;
         ticksSinceJump = 1000;
         cooldownTicks = 0;
         roseAfterJump = false;
      } else {
         if (cooldownTicks > 0) {
            cooldownTicks--;
         }

         double var2 = var1.method_18798().field_1351;
         if (var2 > 0.02) {
            roseAfterJump = true;
         }

         if (shouldPlayHeadHit(var1, var2)) {
            float var4 = HEAD_HIT_PITCH.next(var1.method_73183().method_8409());
            SoundPlayback.playOnPlayerConfigured(var1, SoundTriggers.get("headhit"), 0.8F, var4);
            cooldownTicks = 4;
            ticksSinceJump = 1000;
            roseAfterJump = false;
         } else {
            if (ticksSinceJump < 1000) {
               ticksSinceJump++;
               if (ticksSinceJump > 12 || var1.method_24828()) {
                  ticksSinceJump = 1000;
                  roseAfterJump = false;
                  return;
               }
            }

            if (ticksSinceJump < 1000 || cooldownTicks > 0) {
               scheduleTick();
            }
         }
      }
   }

   public static void onJump(class_1657 var0) {
      class_746 var1 = class_310.method_1551().field_1724;
      if (var0 == var1 && var1 != null) {
         trackedPlayer = var1;
         ticksSinceJump = 0;
         cooldownTicks = 0;
         roseAfterJump = true;
         scheduleTick();
      }
   }

   private static boolean shouldPlayHeadHit(class_746 var0, double var1) {
      return cooldownTicks == 0
         && ticksSinceJump <= 12
         && roseAfterJump
         && var0.field_5992
         && !var0.method_24828()
         && var1 <= 0.0
         && !var0.method_5799()
         && !var0.method_5771()
         && !var0.method_6128()
         && !var0.method_5765()
         && !var0.method_7325();
   }

   private static void reset() {
      trackedPlayer = null;
      ticksSinceJump = 1000;
      cooldownTicks = 0;
      roseAfterJump = false;
      tickScheduled = false;
   }
}
