package com.soundify.feature.bedwars.chat;

import com.soundify.client.SoundifyClientScheduler;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;

final class NormalChatSoundHandler {
   private static final Pattern BRIDGE_EGG_NAME = ChatSoundPatterns.compileChatPattern(Pattern.quote("Bridge Egg"));
   private boolean eliminatedSoundPending;
   private static final long RULE_COOLDOWN_NANOS = 75000000L;
   private final class_310 mc = class_310.method_1551();
   private final Map<String, Long> lastRuleSoundNanos = new HashMap<>();

   private void scheduleEliminatedSound() {
      if (!this.eliminatedSoundPending) {
         this.eliminatedSoundPending = true;
         SoundifyClientScheduler.schedule(3, () -> {
            try {
               this.playSound(SoundTriggers.get("you_eliminated"), 1.0F);
            } finally {
               this.eliminatedSoundPending = false;
            }
         });
      }
   }

   void process(String var1) {
      String var2 = ChatSoundText.stripControlCodes(var1);
      if (ChatSoundPatterns.BRIDGE_EGG.matcher(var2).find()) {
         this.playSound(SoundTriggers.get("egg_purchase"), 1.0F);
         this.playSound(SoundTriggers.get("yes"), 1.0F);
      } else if (ChatSoundPatterns.ALREADY_PURCHASED.matcher(var2).find()) {
         this.playSound(SoundTriggers.get("no"), 1.0F);
      } else if (ChatSoundPatterns.PURCHASED.matcher(var2).find()
         && !this.containsIgnoreCase(var2, "Bridge Egg")
         && !ChatSoundPatterns.PURCHASED_ALREADY.matcher(var2).find()) {
         this.playSound(SoundTriggers.get("yes"), 1.0F);
      }

      for (ChatSoundRuleRegistry.SoundRule var6 : ChatSoundRuleRegistry.REGISTERED_RULES) {
         if (this.playSoundIfMatches(var2, var6)) {
            break;
         }
      }

      if (ChatSoundPatterns.ELIMINATED.matcher(var2).find()) {
         this.scheduleEliminatedSound();
      }

      if (ChatSoundPatterns.BOW_PUNCH.matcher(var2).find()) {
         this.playSound(SoundTriggers.get("bow_emerald_purchase"), 1.0F);
      } else if (ChatSoundPatterns.BOW_POWER.matcher(var2).find()) {
         this.playSound(SoundTriggers.get("bow_gold_purchase"), 1.0F);
      }
   }

   private boolean containsIgnoreCase(String var1, String var2) {
      return BRIDGE_EGG_NAME.matcher(var1).find();
   }

   private boolean playSound(class_3414 var1, float var2) {
      return SoundPlayback.playAtPlayer(this.mc, var1, class_3419.field_15248, var2, 1.0F);
   }

   private boolean playSoundIfMatches(String var1, ChatSoundRuleRegistry.SoundRule var2) {
      if (!ChatSoundPatterns.matchesAny(var1, var2.patterns())) {
         return false;
      }

      long var3 = System.nanoTime();
      Long var5 = this.lastRuleSoundNanos.get(var2.soundId());
      if (var5 == null || var3 - var5 >= 75000000L) {
         this.lastRuleSoundNanos.put(var2.soundId(), var3);
         this.playSound(SoundTriggers.get(var2.soundId()), 1.0F);
      }

      return true;
   }
}
