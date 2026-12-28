package com.soundify.mixin.client.gui;

import com.soundify.feature.gui.GuiSoundPlayback;
import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.ScreenSoundData;
import com.soundify.sound.trigger.ScreenSoundRegistry;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1703;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3872;
import net.minecraft.class_3917;
import net.minecraft.class_3935;
import net.minecraft.class_408;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_473;
import net.minecraft.class_481;
import net.minecraft.class_490;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_310.class)
public abstract class ScreenOpenCloseSoundMixin {
   private static final SoundPitch OPEN_PITCH = new SoundPitch(0.9F, 1.1F);
   @Shadow
   private class_437 field_1755;

   @Inject(method = "method_1507", at = @At("HEAD"))
   private void onSetScreen(class_437 var1, CallbackInfo var2) {
      class_437 var3 = this.field_1755;
      if (var3 != var1) {
         boolean var4 = var3 instanceof class_408;
         boolean var5 = var1 instanceof class_408;
         boolean var6 = var1 instanceof class_465;
         boolean var7 = var1 instanceof class_3935 || var1 instanceof class_3872 || var1 instanceof class_473;
         boolean var8 = this.isPlayerInventoryScreen(var3);
         boolean var9 = this.isPlayerInventoryScreen(var1);
         if (var3 == null && var1 != null) {
            if (var5) {
               this.playOpenSound("chatopen");
            } else if (var9) {
               this.playSound("inventory_open");
            } else if (var7) {
               this.playScreenSpecificSound(class_3917.field_17338, var1);
            } else if (var6) {
               this.playScreenSpecificSound((class_465<?>)var1);
            }
         } else if (var3 != null && var1 == null) {
            if (var4) {
               this.playSound("chatclose");
            } else if (var8 && GuiSoundPlayback.isClosedByKey) {
               this.playSound("inventory_close");
            }
         } else if (var3 != null && var1 != null) {
            if (var4 && !var5) {
               this.playSound("chatclose");
            } else if (!var4 && var5) {
               this.playOpenSound("chatopen");
            }
         }

         GuiSoundPlayback.isClosedByKey = false;
      }
   }

   private void playSoundEvent(class_3414 var1, float var2, float var3) {
      SoundPlayback.playUiConfigured(var1, OPEN_PITCH.applyForSound(var1.comp_3319().toString(), var2), var3);
   }

   private void playSound(String var1) {
      this.playSound(var1, 1.0F);
   }

   private void playOpenSound(String var1) {
      this.playSound(var1, OPEN_PITCH.next());
   }

   private boolean playScreenSpecificSound(class_3917<?> var1, class_437 var2) {
      ScreenSoundData var3 = ScreenSoundRegistry.getSoundDataForScreen(var1);
      if (var3 != null) {
         this.playSoundEvent(var3.getSound(), OPEN_PITCH.next(), var3.getVolume());
         return true;
      } else {
         return false;
      }
   }

   private void playSound(String var1, float var2) {
      class_3414 var3 = SoundTriggers.get(var1);
      SoundPlayback.playUiConfigured(var3, OPEN_PITCH.applyForSound(var3.comp_3319().toString(), var2), 1.0F);
   }

   private boolean playScreenSpecificSound(class_465<?> var1) {
      try {
         class_1703 var2 = var1.method_17577();
         if (var2 == null) {
            return false;
         } else {
            class_3917 var3 = var2.method_17358();
            if (var3 == null) {
               return false;
            } else {
               ScreenSoundData var4 = ScreenSoundRegistry.getSoundDataForScreen(var3);
               if (var4 != null) {
                  this.playSoundEvent(var4.getSound(), OPEN_PITCH.next(), var4.getVolume());
                  return true;
               } else {
                  return false;
               }
            }
         }
      } catch (Exception var5) {
         return false;
      }
   }

   private boolean isPlayerInventoryScreen(class_437 var1) {
      return var1 instanceof class_490 || var1 instanceof class_481;
   }
}
