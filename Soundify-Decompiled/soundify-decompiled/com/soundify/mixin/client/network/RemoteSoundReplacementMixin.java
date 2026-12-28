package com.soundify.mixin.client.network;

import com.soundify.config.SoundifyConfig;
import com.soundify.feature.item.arrow.ArrowPlayerHitSoundTracker;
import com.soundify.feature.item.arrow.LocalArrowEntityImpactTracker;
import com.soundify.feature.item.arrow.LocalArrowSoundPacketTracker;
import com.soundify.feature.item.crossbow.CrossbowReadySoundTracker;
import com.soundify.feature.item.crossbow.FireworkCrossbowSoundTracker;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2498;
import net.minecraft.class_2668;
import net.minecraft.class_2680;
import net.minecraft.class_2767;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_6880;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public class RemoteSoundReplacementMixin {
   @Unique
   private static final float soundify$blockSoundMaxDistance = 16.0F;
   @Unique
   private static final String ENDER_CHEST_OPEN_SOUND_ID = "minecraft:block.ender_chest.open";

   @Unique
   private boolean soundify$handleBlockDestroyLevelEvent(class_638 var1, class_2338 var2, int var3) {
      class_310 var4 = class_310.method_1551();
      if (var4.field_1724 == null) {
         return false;
      }

      class_2680 var5 = class_2248.method_9531(var3);
      if (var5.method_26215()) {
         return false;
      }

      class_2498 var6 = var5.method_26231();
      class_3414 var7 = var6.method_10595();
      String var8 = var7.comp_3319().toString();
      class_3414 var9 = this.getReplacementBlockPlaceSound(var8);
      if (var9 == null) {
         return false;
      }

      var1.method_31595(var2, var5);
      float var10 = (var6.method_10597() + 1.0F) / 2.0F;
      float var11 = var6.method_10599() * 0.8F;
      this.soundify$playReplacementBlockSound(
         var4, "LevelEvent", var8, var9, var2.method_10263() + 0.5, var2.method_10264() + 0.5, var2.method_10260() + 0.5, class_3419.field_15245, var10, var11
      );
      return true;
   }

   @Unique
   private class_3414 getReplacementBlockPlaceSound(String var1) {
      switch (var1) {
         case "minecraft:block.wool.break":
         case "minecraft:block.wool.place":
            return class_2498.field_11543.method_10598();
         case "minecraft:block.glass.break":
         case "minecraft:block.glass.place":
            return class_2498.field_11537.method_10598();
         case "minecraft:block.grass.break":
         case "minecraft:block.grass.place":
            return class_2498.field_11535.method_10598();
         case "minecraft:block.gravel.break":
         case "minecraft:block.gravel.place":
            return class_2498.field_11529.method_10598();
         case "minecraft:block.ladder.break":
         case "minecraft:block.ladder.place":
            return class_2498.field_11532.method_10598();
         case "minecraft:block.sand.break":
         case "minecraft:block.sand.place":
            return class_2498.field_11526.method_10598();
         case "minecraft:block.snow.break":
         case "minecraft:block.snow.place":
            return class_2498.field_11548.method_10598();
         case "minecraft:block.stone.break":
         case "minecraft:block.stone.place":
            return class_2498.field_11544.method_10598();
         case "minecraft:block.vine.break":
         case "minecraft:block.vine.place":
            return class_2498.field_23083.method_10598();
         case "minecraft:block.wood.break":
         case "minecraft:block.wood.place":
            return class_2498.field_11547.method_10598();
         default:
            return null;
      }
   }

   @Unique
   private boolean soundify$isArrowHitSound(class_3414 var1) {
      return var1 == class_3417.field_15151 || var1 == class_3417.field_14636;
   }

   @Inject(
      method = "method_11085",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
         shift = Shift.AFTER
      ),
      cancellable = true
   )
   private void soundify$replaceProjectileHitPlayerSound(class_2668 var1, CallbackInfo var2) {
      if (var1.method_11491() == class_2668.field_25651) {
         var2.cancel();
         class_310 var3 = class_310.method_1551();
         this.soundify$playProjectileHitPlayerSound(var3);
      }
   }

   @Unique
   private void soundify$playReplacementBlockSound(
      class_310 var1, String var2, String var3, class_3414 var4, double var5, double var7, double var9, class_3419 var11, float var12, float var13
   ) {
      if (var1.field_1687 != null && var1.field_1724 != null && var4 != null) {
         double var14 = var1.field_1724.method_5649(var5, var7, var9);
         double var16 = 256.0;
         if (!(var14 >= var16)) {
            double var18 = Math.sqrt(var14);
            float var20 = var12 * (1.0F - (float)(var18 / 16.0));
            SoundPlayback.playLocalConfigured(var1.field_1687, var5, var7, var9, var4, var11, var20, SoundPlayback.applyConfiguredPitch(var4, var13), false);
         }
      }
   }

   @Inject(
      method = "method_11146",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
         shift = Shift.AFTER
      ),
      cancellable = true
   )
   private void onPlaySound(class_2767 var1, CallbackInfo var2) {
      class_6880 var3 = var1.method_11894();
      if (var3 != null && var3.comp_349() != null) {
         class_3414 var4 = (class_3414)var3.comp_349();
         String var5 = var4.comp_3319().toString();
         if (var4.comp_3319().equals(((class_3414)class_3417.field_14896.comp_349()).comp_3319())) {
            class_310 var20 = class_310.method_1551();
            class_638 var27 = var20.field_1687;
            Runnable var33 = () -> {
               if (var27 != null && var20.field_1687 == var27) {
                  SoundPlayback.playLocalConfigured(
                     var27,
                     var1.method_11890(),
                     var1.method_11889(),
                     var1.method_11893(),
                     SoundTriggers.get("trident_thunder_extra"),
                     var1.method_11888(),
                     var1.method_11891(),
                     SoundPlayback.applyConfiguredPitch("trident_thunder_extra", var1.method_11892()),
                     false
                  );
               }
            };
            if (var20.method_18854()) {
               var33.run();
            } else {
               var20.execute(var33);
            }
         } else {
            String var6 = switch (var5) {
               case "minecraft:block.wood.fall" -> "wood_fall";
               case "minecraft:block.stone.fall" -> "stone_fall";
               case "minecraft:block.sand.fall" -> "sand_fall";
               case "minecraft:block.grass.fall" -> "dirt_fall";
               default -> null;
            };
            if (var6 != null) {
               var2.cancel();
               class_310 var26 = class_310.method_1551();
               class_638 var32 = var26.field_1687;
               var26.execute(
                  () -> {
                     if (var32 != null && var26.field_1687 == var32) {
                        class_2338 var4x = class_2338.method_49637(var1.method_11890(), var1.method_11889() - 0.2, var1.method_11893());
                        String var5x = var32.method_8320(var4x).method_26164(class_3481.field_15503) ? "leaves_fall" : var6;
                        SoundPlayback.playLocalConfigured(
                           var32,
                           var1.method_11890(),
                           var1.method_11889(),
                           var1.method_11893(),
                           SoundTriggers.get(var5x),
                           var1.method_11888(),
                           var1.method_11891(),
                           SoundPlayback.applyConfiguredPitch(var5x, var1.method_11892()),
                           false
                        );
                     }
                  }
               );
            } else {
               if (this.soundify$isArrowHitSound(var4)) {
                  boolean var21 = LocalArrowSoundPacketTracker.consumeIfRecent(var4, var1.method_11890(), var1.method_11889(), var1.method_11893());
                  LocalArrowEntityImpactTracker.Impact var28 = LocalArrowEntityImpactTracker.consume(
                     var4, var1.method_11890(), var1.method_11889(), var1.method_11893()
                  );
                  class_310 var9 = class_310.method_1551();
                  if (var21) {
                     var2.cancel();
                     return;
                  }

                  if (var28 != null) {
                     var2.cancel();
                     if (!var28.player()) {
                        String var37 = var28.onFire() ? "flame_hit" : "arrow_hit";
                        double var38 = var1.method_11890();
                        double var41 = var1.method_11889();
                        double var47 = var1.method_11893();
                        class_3419 var50 = var1.method_11888();
                        float var18 = var1.method_11891();
                        Runnable var19 = () -> {
                           if (var9.field_1687 != null) {
                              float var10x = SoundifyConfig.get().sampleCodePitch(var37, var9.field_1687.method_8409());
                              SoundPlayback.playLocalConfigured(var9.field_1687, var38, var41, var47, SoundTriggers.get(var37), var50, var18, var10x, false);
                           }
                        };
                        if (var9.method_18854()) {
                           var19.run();
                        } else {
                           var9.execute(var19);
                        }
                     }

                     return;
                  }
               }

               if ("minecraft:block.ender_chest.open".equals(var5)) {
                  var2.cancel();
                  double var25 = var1.method_11890();
                  double var34 = var1.method_11889();
                  double var11 = var1.method_11893();
                  class_3419 var13 = var1.method_11888();
                  float var44 = var1.method_11891();
                  float var46 = var1.method_11892();
                  class_310 var49 = class_310.method_1551();
                  var49.execute(
                     () -> {
                        if (var49.field_1687 != null) {
                           SoundPlayback.playLocalConfigured(
                              var49.field_1687,
                              var25,
                              var34,
                              var11,
                              SoundTriggers.get("ender_chest_open"),
                              var13,
                              var44,
                              SoundPlayback.applyConfiguredPitch("ender_chest_open", var46),
                              false
                           );
                        }
                     }
                  );
               } else {
                  if (var4 == class_3417.field_14626.comp_349()) {
                     class_310 var22 = class_310.method_1551();
                     double var29 = var1.method_11890();
                     double var10 = var1.method_11889();
                     double var12 = var1.method_11893();
                     CrossbowReadySoundTracker.ReadySound var14 = CrossbowReadySoundTracker.consumeReadySound(var22, var29, var10, var12);
                     if (var14 == CrossbowReadySoundTracker.ReadySound.FIREWORK) {
                        var22.execute(() -> {
                           if (var22.field_1724 != null) {
                              SoundPlayback.playOnPlayerConfigured(var22.field_1724, "firework_ready", 0.8F);
                           }
                        });
                     } else if (var14 == CrossbowReadySoundTracker.ReadySound.PIERCING) {
                        var22.execute(() -> {
                           if (var22.field_1724 != null) {
                              SoundPlayback.playOnPlayerConfigured(var22.field_1724, "crossbow_piercing_ready", 0.8F);
                           }
                        });
                     }
                  }

                  if (this.soundify$isFireworkBlastSound(var4)) {
                     class_310 var23 = class_310.method_1551();
                     double var30 = var1.method_11890();
                     double var35 = var1.method_11889();
                     double var39 = var1.method_11893();
                     if (FireworkCrossbowSoundTracker.consumeFireworkBlast(var23, var30, var35, var39)) {
                        var2.cancel();
                        class_3419 var43 = var1.method_11888();
                        float var45 = var1.method_11891();
                        float var48 = var1.method_11892();
                        var23.execute(
                           () -> {
                              if (var23.field_1687 != null) {
                                 SoundPlayback.playLocalConfigured(
                                    var23.field_1687,
                                    var30,
                                    var35,
                                    var39,
                                    SoundTriggers.get("firework_impact"),
                                    var43,
                                    var45,
                                    SoundPlayback.applyConfiguredPitch("firework_impact", var48),
                                    false
                                 );
                              }
                           }
                        );
                        return;
                     }
                  }

                  class_3414 var24 = this.getReplacementBlockPlaceSound(var5);
                  if (var24 != null) {
                     double var31 = var1.method_11890();
                     double var36 = var1.method_11889();
                     double var40 = var1.method_11893();
                     var2.cancel();
                     class_3419 var42 = var1.method_11888();
                     float var15 = var1.method_11891();
                     float var16 = var1.method_11892();
                     class_310 var17 = class_310.method_1551();
                     var17.execute(() -> this.soundify$playReplacementBlockSound(var17, "Packet", var5, var24, var31, var36, var40, var42, var15, var16));
                  }
               }
            }
         }
      }
   }

   @Redirect(method = "method_11098", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_638;method_20290(ILnet/minecraft/class_2338;I)V"))
   private void soundify$replaceBlockBreakLevelEvent(class_638 var1, int var2, class_2338 var3, int var4) {
      if (var2 != 2014 || !this.soundify$handleBlockDestroyLevelEvent(var1, var3, var4)) {
         var1.method_20290(var2, var3, var4);
      }
   }

   @Unique
   private void soundify$playProjectileHitPlayerSound(class_310 var1) {
      if (var1.field_1687 != null && var1.field_1724 != null) {
         ArrowPlayerHitSoundTracker.getInstance().queueServerConfirmedHit(var1.field_1687);
      }
   }

   @Unique
   private boolean soundify$isFireworkBlastSound(class_3414 var1) {
      return var1 == class_3417.field_14917 || var1 == class_3417.field_15090 || var1 == class_3417.field_15188 || var1 == class_3417.field_14612;
   }
}
