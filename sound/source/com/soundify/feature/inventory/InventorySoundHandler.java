package com.soundify.feature.inventory;

import com.soundify.config.SoundifyConfig;
import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import net.minecraft.class_310;
import net.minecraft.class_3419;

public class InventorySoundHandler {
   private long suppressDropItemSoundUntil;
   private static final float PITCH_INCREMENT = 0.1F;
   private static final SoundPitch RANDOM_PITCH = new SoundPitch("place_inventory_slot");
   private final class_310 mc = class_310.method_1551();
   private static final SoundPitch HOLD_PITCH = new SoundPitch("hold_item");
   private static final float SWAP_PITCH = 1.0F;
   private float popPitch = 0.5F;
   private static final SoundPitch OFFHAND_SWAP_PITCH = new SoundPitch("swap_hand");
   private static final float MAX_PITCH = 1.5F;
   private long lastPopTime = 0L;
   private static final long POP_DECAY_DELAY = 300L;
   private static final InventorySoundHandler INSTANCE = new InventorySoundHandler();
   private static final float MIN_PITCH = 0.5F;

   public void playDropSound() {
      this.playSound("inventory_place", 0.3F, this.randomPitch());
   }

   public InventorySoundHandler() {
      this.suppressDropItemSoundUntil = 0L;
   }

   public void clearDropItemSoundSuppression() {
      this.suppressDropItemSoundUntil = 0L;
   }

   public void resetPitch() {
      this.popPitch = 0.5F;
      this.lastPopTime = 0L;
   }

   private float holdPitch() {
      return this.mc.field_1687 == null ? HOLD_PITCH.next() : HOLD_PITCH.next(this.mc.field_1687.method_8409());
   }

   public void playDropItemSound() {
      long var1 = System.currentTimeMillis();
      if (var1 <= this.suppressDropItemSoundUntil) {
         this.suppressDropItemSoundUntil = 0L;
      } else {
         this.suppressDropItemSoundUntil = 0L;
         long var3 = var1 - this.lastPopTime;
         if (var3 > 300L) {
            long var5 = var3 / 300L;
            this.popPitch = Math.max(this.popPitch - (float)var5 * 0.1F, 0.5F);
         }

         this.playSound("drop_item", 1.5F, SoundifyConfig.get().mapCodePitchOverride("drop_item", this.popPitch, 0.5F, 1.5F));
         this.popPitch = Math.min(this.popPitch + 0.1F, 1.5F);
         this.lastPopTime = var1;
      }
   }

   public void playOffhandSwapSound() {
      this.playSound("swap_hand", 0.8F, this.offhandSwapPitch());
   }

   public void playInteraction(InventoryInteractionSounds.Sound var1) {
      if (var1.triggerId() != null) {
         float var2 = SoundPlayback.applyConfiguredPitch(var1.triggerId(), 1.0F);
         SoundPlayback.playUiConfigured(var1.triggerId(), var2, 0.45F);
      } else {
         switch (var1) {
            case HOLD:
               this.playHoldSound();
               break;
            case PLACE:
               this.playDropSound();
               break;
            case SWAP:
               this.playSwapSound();
               break;
            case OFFHAND_SWAP:
               this.playOffhandSwapSound();
               break;
            case DROP:
               this.playDropItemSound();
         }
      }
   }

   public static InventorySoundHandler getInstance() {
      return INSTANCE;
   }

   public void playPopSound() {
      this.playDropItemSound();
   }

   private float offhandSwapPitch() {
      return this.mc.field_1687 == null ? OFFHAND_SWAP_PITCH.next() : OFFHAND_SWAP_PITCH.next(this.mc.field_1687.method_8409());
   }

   public void playHoldSound() {
      this.playSound("inventory_hold", 0.6F, this.holdPitch());
   }

   private float randomPitch() {
      return this.mc.field_1687 == null ? RANDOM_PITCH.next() : RANDOM_PITCH.next(this.mc.field_1687.method_8409());
   }

   public void suppressDropItemSoundOnce() {
      this.suppressDropItemSoundUntil = System.currentTimeMillis() + 100L;
   }

   public void playSwapSound() {
      this.playSound("inventory_swap", 0.5F, SoundifyConfig.get().mapCodePitchOverride("swap_slot", 1.0F, 1.0F, 1.0F));
   }

   private void playSound(String var1, float var2, float var3) {
      SoundPlayback.playAtPlayerConfigured(var1, class_3419.field_15248, var2, var3);
   }
}
