package com.soundify.mixin.client.effects;

import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.PotionEffectSoundResolver;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_6880;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1309.class)
public abstract class PotionEffectApplySoundMixin {
   @Unique
   private static final int soundify$JOIN_EFFECT_GRACE_TICKS = 40;
   @Unique
   private Set<class_6880<class_1291>> soundify$activeSoundEffects = new HashSet<>();
   @Unique
   private Set<class_6880<class_1291>> soundify$pendingEffects = new HashSet<>();
   @Unique
   private static final int soundify$BEACON_EFFECT_MAX_DURATION_TICKS = 400;
   @Unique
   private boolean soundify$effectSoundScheduled = false;
   @Unique
   private static final SoundPitch soundify$potionPitch = new SoundPitch(0.9F, 1.1F);

   @Inject(method = "method_6111", at = @At("RETURN"))
   private void soundify$removeEffectNoUpdate(class_6880<class_1291> var1, CallbackInfoReturnable<class_1293> var2) {
      if (this instanceof class_1657) {
         if (var2.getReturnValue() != null) {
            this.soundify$forgetActiveEffect(var1);
         }
      }
   }

   @Unique
   private void soundify$playPotionSound(class_6880<class_1291> var1, class_1657 var2) {
      class_3414 var3 = PotionEffectSoundResolver.resolve(var1);
      if (var3 != null) {
         float var4 = soundify$potionPitch.nextForSound(var3.comp_3319().toString(), var2.method_73183().method_8409());
         SoundPlayback.playOnPlayerConfigured(var2, var3, 1.0F, var4);
      }
   }

   @Inject(method = "method_6129", at = @At("HEAD"))
   private void soundify$onEffectsRemoved(Collection<class_1293> var1, CallbackInfo var2) {
      if (this instanceof class_1657) {
         for (class_1293 var4 : var1) {
            this.soundify$forgetActiveEffect(var4.method_5579());
         }
      }
   }

   @Unique
   private boolean soundify$shouldTrackEffect(class_1657 var1, class_1293 var2) {
      class_6880 var3 = var2.method_5579();
      if (var2.method_5584() > 12000) {
         return false;
      } else {
         return var1.method_31549().field_7477 && var3.method_55838(class_1294.field_5920) ? false : PotionEffectSoundResolver.resolve(var2) != null;
      }
   }

   @Inject(method = "method_6009", at = @At("HEAD"))
   private void soundify$onEffectUpdated(class_1293 var1, boolean var2, class_1297 var3, CallbackInfo var4) {
      if (this instanceof class_1657) {
         if (this.soundify$activeSoundEffects == null) {
            this.soundify$activeSoundEffects = new HashSet<>();
         }

         this.soundify$activeSoundEffects.add(var1.method_5579());
      }
   }

   @Unique
   private void soundify$schedulePendingEffects() {
      if (!this.soundify$effectSoundScheduled) {
         this.soundify$effectSoundScheduled = true;
         class_310.method_1551().method_63588(this::soundify$processPendingEffects);
      }
   }

   @Unique
   private void soundify$processPendingEffects() {
      this.soundify$effectSoundScheduled = false;
      class_1309 var1 = (class_1309)this;
      if (!(var1 instanceof class_1657 var2)) {
         if (this.soundify$pendingEffects != null) {
            this.soundify$pendingEffects.clear();
         }
      } else {
         class_6880 var3 = null;
         if (this.soundify$containsEffect(class_1294.field_5907)) {
            var3 = class_1294.field_5907;
         } else if (this.soundify$containsEffect(class_1294.field_5898)) {
            var3 = class_1294.field_5898;
         } else if (this.soundify$pendingEffects != null) {
            Iterator var4 = this.soundify$pendingEffects.iterator();
            if (var4.hasNext()) {
               var3 = (class_6880)var4.next();
            }
         }

         if (var3 != null) {
            this.soundify$playPotionSound(var3, var2);
         }

         if (this.soundify$pendingEffects != null) {
            this.soundify$pendingEffects.clear();
         }
      }
   }

   @Unique
   private void soundify$forgetActiveEffect(class_6880<class_1291> var1) {
      if (this.soundify$activeSoundEffects != null) {
         this.soundify$activeSoundEffects.removeIf(var1x -> var1x.method_55838(var1));
      }

      if (this.soundify$pendingEffects != null) {
         this.soundify$pendingEffects.removeIf(var1x -> var1x.method_55838(var1));
      }
   }

   @Unique
   private void soundify$queueEffectSound(class_1293 var1) {
      class_1309 var2 = (class_1309)this;
      if (var2 instanceof class_1657 var3) {
         if (var2.method_73183().method_8608() && var3 == class_310.method_1551().field_1724) {
            if (var3.field_6012 >= 40) {
               if (this.soundify$shouldTrackEffect(var3, var1)) {
                  if (this.soundify$activeSoundEffects == null) {
                     this.soundify$activeSoundEffects = new HashSet<>();
                  }

                  if (this.soundify$pendingEffects == null) {
                     this.soundify$pendingEffects = new HashSet<>();
                  }

                  class_6880 var4 = var1.method_5579();
                  if (this.soundify$isBeaconEffect(var1)) {
                     this.soundify$activeSoundEffects.add(var4);
                  } else if (this.soundify$activeSoundEffects.add(var4)) {
                     this.soundify$pendingEffects.add(var4);
                     this.soundify$schedulePendingEffects();
                  }
               }
            }
         }
      }
   }

   @Unique
   private boolean soundify$isBeaconEffect(class_1293 var1) {
      return var1.method_5591() && var1.method_5581() && var1.method_5584() <= 400;
   }

   @Inject(method = "method_6020", at = @At("HEAD"))
   private void soundify$onEffectAdded(class_1293 var1, class_1297 var2, CallbackInfo var3) {
      if (this instanceof class_1657) {
         this.soundify$queueEffectSound(var1);
      }
   }

   @Unique
   private boolean soundify$containsEffect(class_6880<class_1291> var1) {
      if (this.soundify$pendingEffects == null) {
         return false;
      }

      for (class_6880 var3 : this.soundify$pendingEffects) {
         if (var3.method_55838(var1)) {
            return true;
         }
      }

      return false;
   }
}
