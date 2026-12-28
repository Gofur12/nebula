package com.soundify.mixin.client.gui;

import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import java.util.regex.Pattern;
import net.minecraft.class_1109;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_329.class)
public class TitleMessageSoundMixin {
   private static final Pattern AFK = soundify$pattern("AFK");
   private static final Pattern MATCH = soundify$pattern("TỬ CHIẾN", "SUDDEN DEATH!");
   private static final Pattern REVIVE = soundify$pattern("ĐÃ HỒI SINH!", "RESPAWNED!");
   private static final Pattern VICTORY = soundify$pattern("CHIẾN THẮNG", "VICTORY");
   private static final Pattern FIGHT = soundify$pattern("BẮT ĐẦU");
   private static final Pattern BED = soundify$pattern("GIƯỜNG ĐÃ BỊ PHÁ", "BED DESTROYED!");
   private static final Pattern DIE = soundify$pattern("BẠN ĐÃ CHẾT!", "YOU DIED!");
   private static final Pattern DEFEAT = soundify$pattern("KẾT THÚC", "GAME OVER!");
   @Unique
   private String soundify$lastCleanTitle = null;
   @Unique
   private static final int soundify$TITLE_PATTERN_FLAGS = 66;
   private static final Pattern LEAVE = soundify$pattern("Đã thoát chế độ theo dõi", "Exiting Spectator mode");
   private static final Pattern SPEC = soundify$pattern("Đang theo dõi", "Spectating");

   @Inject(method = "method_34004", at = @At("HEAD"))
   private void onTitleSet(class_2561 var1, CallbackInfo var2) {
      if (var1 != null) {
         String var3 = var1.getString();
         if (!var3.isEmpty()) {
            String var4 = this.stripFormatting(var3);
            if (!var4.equals(this.soundify$lastCleanTitle)) {
               this.soundify$lastCleanTitle = var4;
               if (VICTORY.matcher(var4).find()) {
                  this.playSound(SoundTriggers.get("victory"), 1.0F);
               } else if (DEFEAT.matcher(var4).find()) {
                  this.playSound(SoundTriggers.get("defeat"), 1.0F);
               } else if (FIGHT.matcher(var4).find()) {
                  this.playSound(SoundTriggers.get("fight"), 1.0F);
               } else if (MATCH.matcher(var4).find()) {
                  this.playSound(SoundTriggers.get("deathmatch"), 1.0F);
               } else if (SPEC.matcher(var4).find()) {
                  this.playSound(SoundTriggers.get("spectate_player"), 1.0F);
               } else if (REVIVE.matcher(var4).find()) {
                  this.playSound(SoundTriggers.get("revive"), 1.0F);
               } else if (LEAVE.matcher(var4).find()) {
                  this.playSound(SoundTriggers.get("spectate_map"), 1.0F);
               } else if (BED.matcher(var4).find()) {
                  this.playSound(SoundTriggers.get("bed_destroy"), 1.0F);
               } else if (AFK.matcher(var4).find()) {
                  this.playSound(SoundTriggers.get("afk"), 1.0F);
               } else if (DIE.matcher(var4).find()) {
                  this.playSound(SoundTriggers.get("player_died"), 1.0F);
               }
            }
         }
      }
   }

   @Unique
   private void playSound(class_3414 var1, float var2) {
      class_310 var3 = class_310.method_1551();
      if (var3.field_1724 != null && var3.field_1687 != null && var1 != null) {
         SoundPlayback.playInstance(
            new class_1109(
               var1,
               class_3419.field_15248,
               var2,
               1.0F,
               var3.field_1687.method_8409(),
               var3.field_1724.method_23317(),
               var3.field_1724.method_23318(),
               var3.field_1724.method_23321()
            )
         );
      }
   }

   @Unique
   private static Pattern soundify$compileTitlePattern(String var0) {
      return Pattern.compile(var0, 66);
   }

   @Unique
   private static Pattern soundify$pattern(String... var0) {
      return soundify$compileTitlePattern(String.join("|", var0));
   }

   @Unique
   private String stripFormatting(String var1) {
      return var1 == null ? null : var1.replaceAll("§.", "");
   }
}
