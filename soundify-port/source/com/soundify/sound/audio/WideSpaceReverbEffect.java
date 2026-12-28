package com.soundify.sound.audio;

import com.soundify.SoundifyReborn;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.EXTEfx;

public final class WideSpaceReverbEffect {
   private static final Map<Integer, WideSpaceReverbEffect.Sends> SOURCES = new HashMap<>();
   private static int filter;
   private static WideSpaceReverbEffect.Bus air;
   private static final float SILENCE = 1.0E-4F;
   private static boolean unavailable;
   private static WideSpaceReverbEffect.Bus water;
   private static long context;

   private static void disable(String var0) {
      SoundifyReborn.LOGGER.warn("Soundify reverb disabled for this audio context: {}", var0);
      release();
      unavailable = true;
   }

   public static void reset() {
      release();
      forget();
   }

   public static void clearSource(int var0) {
      if (SOURCES.remove(var0) != null && context == ALC10.alcGetCurrentContext()) {
         detach(var0, 0);
         if (water != null) {
            detach(var0, 1);
         }
      }
   }

   private static void attach(int var0, int var1, int var2, float var3, float var4) {
      if (var3 <= 1.0E-4F) {
         detach(var0, var1);
      } else {
         EXTEfx.alFilterf(filter, 1, var3);
         EXTEfx.alFilterf(filter, 2, var4);
         AL11.alSource3i(var0, 131078, var2, var1, filter);
      }
   }

   private WideSpaceReverbEffect() {
   }

   private static void forget() {
      SOURCES.clear();
      context = 0L;
      unavailable = false;
      air = null;
      water = null;
      filter = 0;
   }

   private static void detach(int var0, int var1) {
      AL11.alSource3i(var0, 131078, 0, var1, 0);
   }

   private static boolean ensureResources() {
      long var0 = ALC10.alcGetCurrentContext();
      if (var0 == 0L) {
         return false;
      }

      if (context != var0) {
         forget();
         context = var0;
      }

      if (unavailable) {
         return false;
      }

      if (air != null) {
         return true;
      }

      try {
         long var2 = ALC10.alcGetContextsDevice(context);
         if (!ALC10.alcIsExtensionPresent(var2, "ALC_EXT_EFX")) {
            disable("EFX is not supported by this device");
            return false;
         }

         int var4 = ALC10.alcGetInteger(var2, 131075);
         if (var4 < 1) {
            disable("no auxiliary sends available");
            return false;
         }

         AL10.alGetError();
         air = WideSpaceReverbEffect.Bus.create();
         if (air == null) {
            disable("creating the reverb bus");
            return false;
         }

         if (var4 >= 2) {
            water = WideSpaceReverbEffect.Bus.create();
         }

         AL10.alGetError();
         filter = EXTEfx.alGenFilters();
         EXTEfx.alFilteri(filter, 32769, 1);
         if (filter != 0 && AL10.alGetError() == 0) {
            return true;
         }

         disable("creating the send filter");
         return false;
      } catch (RuntimeException | LinkageError var5) {
         disable("initializing EFX");
         return false;
      }
   }

   public static void applyToSource(int var0, float var1, float var2, float var3, ReverbAcoustics.Frame var4) {
      float var5 = var4.submersion();
      float var6 = ReverbAcoustics.clamp(var3 * 0.5F);
      float var7 = ReverbAcoustics.clamp(var1 * 0.5F) * (var6 > 0.0F ? 1.0F - var5 : 1.0F);
      if (var7 <= 1.0E-4F && var6 <= 1.0E-4F) {
         clearSource(var0);
      } else if (ensureResources()) {
         try {
            AL10.alGetError();
            air.update(water == null ? var4.air().blend(var4.water(), var5) : var4.air());
            if (water != null) {
               water.update(var4.water());
            }

            if (AL10.alGetError() != 0) {
               disable("updating reverb parameters");
               return;
            }

            float var8 = 1.0F - ReverbAcoustics.clamp(var2) * 0.92F;
            if (water == null) {
               var8 = Math.min(var8, 1.0F - var5 * 0.94F);
               var7 = ReverbAcoustics.clamp(var7 + var6);
               var6 = 0.0F;
            }

            WideSpaceReverbEffect.Sends var9 = new WideSpaceReverbEffect.Sends(var7, var6, var8);
            if (var9.equals(SOURCES.get(var0))) {
               return;
            }

            attach(var0, 0, air.slot, var7, var8);
            if (water != null) {
               attach(var0, 1, water.slot, var6, 0.12F);
            }

            if (AL10.alGetError() == 0) {
               SOURCES.put(var0, var9);
            } else {
               detach(var0, 0);
               if (water != null) {
                  detach(var0, 1);
               }

               SOURCES.remove(var0);
               AL10.alGetError();
            }
         } catch (RuntimeException | LinkageError var10) {
            disable("applying source reverb");
         }
      }
   }

   private static void release() {
      if (context != 0L && context == ALC10.alcGetCurrentContext()) {
         for (int var1 : SOURCES.keySet()) {
            detach(var1, 0);
            if (water != null) {
               detach(var1, 1);
            }
         }

         SOURCES.clear();
         if (filter != 0) {
            EXTEfx.alDeleteFilters(filter);
         }

         if (air != null) {
            air.delete();
         }

         if (water != null) {
            water.delete();
         }

         filter = 0;
         air = null;
         water = null;
         AL10.alGetError();
      }
   }

   private static final class Bus {
      private ReverbAcoustics.Parameters applied;
      private final int effect;
      private final int slot;
      private final boolean eax;

      private Bus(int var1, int var2, boolean var3) {
         this.effect = var1;
         this.slot = var2;
         this.eax = var3;
      }

      private void set(int var1, int var2, float var3) {
         EXTEfx.alEffectf(this.effect, this.eax ? var2 : var1, var3);
      }

      void update(ReverbAcoustics.Parameters var1) {
         if (!var1.equals(this.applied)) {
            this.set(1, 1, var1.density());
            this.set(2, 2, var1.diffusion());
            this.set(3, 3, var1.gain());
            this.set(4, 4, var1.brightness());
            this.set(5, 6, var1.decay());
            this.set(6, 7, var1.hfDecay());
            this.set(7, 9, var1.earlyGain());
            this.set(8, 10, var1.earlyDelay());
            this.set(9, 12, var1.lateGain());
            this.set(10, 13, var1.lateDelay());
            this.set(11, 19, 0.994F);
            EXTEfx.alEffecti(this.effect, this.eax ? 23 : 13, 0);
            if (this.eax) {
               EXTEfx.alEffectf(this.effect, 5, var1.bass());
               EXTEfx.alEffectf(this.effect, 8, var1.lfDecay());
            }

            EXTEfx.alAuxiliaryEffectSloti(this.slot, 1, this.effect);
            this.applied = var1;
         }
      }

      static WideSpaceReverbEffect.Bus create() {
         int var0 = EXTEfx.alGenEffects();
         int var1 = EXTEfx.alGenAuxiliaryEffectSlots();
         if (var0 != 0 && var1 != 0 && AL10.alGetError() == 0) {
            EXTEfx.alEffecti(var0, 32769, 32768);
            boolean var2 = AL10.alGetError() == 0;
            if (!var2) {
               EXTEfx.alEffecti(var0, 32769, 1);
            }

            WideSpaceReverbEffect.Bus var3 = new WideSpaceReverbEffect.Bus(var0, var1, var2);
            EXTEfx.alAuxiliaryEffectSlotf(var1, 2, 0.85F);
            EXTEfx.alAuxiliaryEffectSloti(var1, 3, 1);
            if (AL10.alGetError() != 0) {
               var3.delete();
               return null;
            } else {
               return var3;
            }
         } else {
            if (var1 != 0) {
               EXTEfx.alDeleteAuxiliaryEffectSlots(var1);
            }

            if (var0 != 0) {
               EXTEfx.alDeleteEffects(var0);
            }

            return null;
         }
      }

      void delete() {
         EXTEfx.alDeleteAuxiliaryEffectSlots(this.slot);
         EXTEfx.alDeleteEffects(this.effect);
      }
   }

   private record Sends(float air, float water, float highFrequency) {
   }
}
