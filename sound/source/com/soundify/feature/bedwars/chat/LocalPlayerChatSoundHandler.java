package com.soundify.feature.bedwars.chat;

import com.soundify.client.SoundifyClientScheduler;
import com.soundify.config.SoundifyConfig;
import com.soundify.feature.bedwars.BedwarsSoundConditions;
import com.soundify.feature.combat.KillstreakSoundHandler;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;

final class LocalPlayerChatSoundHandler {
   private static final int GAME_JOIN_RETRY_LIMIT_TICKS = 100;
   private static final float VOID_PITCH_MAX = 1.5F;
   private long lastVoidTriggerTime;
   private static final float VOID_PITCH_DEFAULT = 1.0F;
   private static final long VOID_RESET_DELAY_MS = 10000L;
   private final class_310 mc = class_310.method_1551();
   private int pendingGameJoinRetries;
   private boolean pendingGameJoin;
   private static final float VOID_PITCH_INCREMENT = 0.05F;
   private float voidPitch = 1.0F;

   private void playKillSound(String var1) {
      KillstreakSoundHandler.KillSoundSelection var2 = KillstreakSoundHandler.getInstance().selectKillSounds(var1);
      this.playSound(var2.originalSound(), 1.0F);
      this.playSound(var2.killstreakSound(), 1.0F);
   }

   private boolean playGameJoinSound() {
      return this.playSound(SoundTriggers.get("game_join"), 1.0F);
   }

   private void playVoidSound() {
      long var1 = System.currentTimeMillis();
      if (var1 - this.lastVoidTriggerTime > 10000L) {
         this.voidPitch = 1.0F;
      }

      this.playSoundWithPitch(SoundTriggers.get("void"), SoundifyConfig.get().mapCodePitchOverride("void", this.voidPitch, 1.0F, 1.5F));
      this.voidPitch = Math.min(this.voidPitch + 0.05F, 1.5F);
      this.lastVoidTriggerTime = var1;
   }

   private void scheduleGameJoinRetry() {
      SoundifyClientScheduler.schedule("bedwars-local-game-join", 1, this::tryPendingGameJoinSound);
   }

   private void tryPendingGameJoinSound() {
      if (this.pendingGameJoin) {
         if (this.playGameJoinSound()) {
            this.pendingGameJoin = false;
         } else {
            this.pendingGameJoinRetries--;
            if (this.pendingGameJoinRetries > 0) {
               this.scheduleGameJoinRetry();
            } else {
               this.pendingGameJoin = false;
            }
         }
      }
   }

   private boolean matchesClientRule(String var1, String var2, ChatSoundPatterns.ClientSoundRule var3) {
      return ChatSoundPatterns.matchesAnyClientPattern(var1, var2, var3.patternTemplates());
   }

   private void playSoundWithPitch(class_3414 var1, float var2) {
      SoundPlayback.playOnPlayerConfigured(this.mc.field_1724, var1, 1.0F, var2);
   }

   LocalPlayerChatSoundHandler() {
      this.lastVoidTriggerTime = 0L;
   }

   private boolean playSound(class_3414 var1, float var2) {
      return SoundPlayback.playAtPlayer(this.mc, var1, class_3419.field_15248, var2, 1.0F);
   }

   void process(String var1, String var2) {
      String var3 = ChatSoundText.stripControlCodes(var1);
      if (!this.pendingGameJoin && ChatSoundPatterns.containsClientPattern(var3, "%s\\s+đã\\s+tham\\s+gia\\s+trò\\s+chơi.*", var2) && !this.playGameJoinSound()
         )
       {
         this.pendingGameJoin = true;
         this.pendingGameJoinRetries = 100;
         this.scheduleGameJoinRetry();
      }

      if (this.matchesClientRule(var1, var2, ChatSoundPatterns.HEADSHOT)) {
         if (BedwarsSoundConditions.isBedwars(this.mc.field_1687)) {
            return;
         }

         this.playSound(SoundTriggers.get("headshot"), 1.0F);
         this.playKillSound("arrow_kill_player");
      } else if (this.matchesClientRule(var1, var2, ChatSoundPatterns.INVITED)) {
         this.playSound(SoundTriggers.get("call"), 1.0F);
      } else if (ChatSoundPatterns.matchesAnyClientPattern(var1, var2, ChatSoundPatterns.VOID_BY_CLIENT)) {
         this.playVoidSound();
      } else if (this.matchesClientRule(var1, var2, ChatSoundPatterns.BED_DESTROYED_BY_CLIENT) || ChatSoundPatterns.OWN_BED_DESTROYED.matcher(var1).matches()) {
         this.playSound(SoundTriggers.get("bed_dig"), 1.0F);
      } else if (this.matchesClientRule(var1, var2, ChatSoundPatterns.KILL_BY_CLIENT)) {
         this.playKillSound("kill");
      }
   }
}
