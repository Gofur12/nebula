package com.soundify.feature.bedwars.chat;

import java.util.regex.Pattern;

final class ChatSoundRuleRegistry {
   static final ChatSoundRuleRegistry.SoundRule[] REGISTERED_RULES = new ChatSoundRuleRegistry.SoundRule[]{
      rule("no", ChatSoundPatterns.NOT_ENOUGH, ChatSoundPatterns.NO_EMERALD),
      rule("dig_warning", ChatSoundPatterns.CANT_BREAK),
      rule("coin_recieve", ChatSoundPatterns.REWARD),
      rule("sharpness_upgrade", ChatSoundPatterns.SHARPENED_SWORD),
      rule("trap_trigger", ChatSoundPatterns.TRAP_ACTIVATED),
      rule("slow_falling", ChatSoundPatterns.SLOW_FALLING_PATTERN),
      rule("armor_upgrade1", ChatSoundPatterns.ARMOR1),
      rule("armor_upgrade2", ChatSoundPatterns.ARMOR2),
      rule("armor_upgrade3", ChatSoundPatterns.ARMOR3),
      rule("armor_upgrade4", ChatSoundPatterns.ARMOR4),
      rule("mining_upgrade1", ChatSoundPatterns.MINER1),
      rule("mining_upgrade2", ChatSoundPatterns.MINER2),
      rule("heal_pool", ChatSoundPatterns.HEAL_POOL_PATTERN),
      rule("dragon_buff", ChatSoundPatterns.DRAGON_BUFF_PATTERN, ChatSoundPatterns.COMPASS_INFO),
      rule("rejoin", ChatSoundPatterns.RESPAWN),
      rule("trap_alarm", ChatSoundPatterns.ALARM_TRAP),
      rule("trap_counter", ChatSoundPatterns.COUNTER_TRAP),
      rule("trap_alarm2", ChatSoundPatterns.BLINDNESS_TRAP),
      rule("trap_miner", ChatSoundPatterns.MINER_FATIGUE_TRAP),
      rule("forge_upgrade1", ChatSoundPatterns.IRON_FORGE),
      rule("forge_upgrade2", ChatSoundPatterns.GOLDEN_FORGE),
      rule("forge_upgrade3", ChatSoundPatterns.EMERALD_FORGE, ChatSoundPatterns.MOLTEN_FORGE),
      rule("spectate_map", ChatSoundPatterns.SPECTATOR),
      rule("disconnect", ChatSoundPatterns.DISCONNECTED),
      rule("fight", ChatSoundPatterns.PROTECT_BED),
      rule("experience_received", ChatSoundPatterns.XP),
      rule("login", ChatSoundPatterns.NIGHT_VISION),
      rule("diamond_armor_buy", ChatSoundPatterns.DIA_ARMOR),
      rule("chain_armor_buy", ChatSoundPatterns.CHAIN_ARMOR),
      rule("iron_armor_buy", ChatSoundPatterns.IRON_ARMOR),
      rule("potion_purchase", ChatSoundPatterns.SPEED_POTION, ChatSoundPatterns.JUMP_POTION, ChatSoundPatterns.INVIS_POTION),
      rule("ender_pearl_purchase", ChatSoundPatterns.ENDER_PEARL),
      rule("diamond_sword_purchase", ChatSoundPatterns.DIA_SWORD),
      rule("obsidian_purchase", ChatSoundPatterns.OBSIDIAN),
      rule("place_warning", ChatSoundPatterns.CANT_PLACE),
      rule("error", ChatSoundPatterns.CHAT_LIMIT),
      rule("item_put", ChatSoundPatterns.DEPOSITED),
      rule("game_event", ChatSoundPatterns.GENERATORS),
      rule("team_select", ChatSoundPatterns.JOINED_TEAM),
      rule("bed_destroy", ChatSoundPatterns.ALL_BEDS_DESTROYED),
      rule("claim", ChatSoundPatterns.CLAIMED),
      rule("invisibility_disable", ChatSoundPatterns.INVIS_DISABLED),
      rule("inventory_open", ChatSoundPatterns.PLAYER_VIS_ON),
      rule("inventory_close", ChatSoundPatterns.PLAYER_VIS_OFF),
      rule("slowness", ChatSoundPatterns.NO_LONGER_HAVE),
      rule("speed", ChatSoundPatterns.SPEED_BUFF),
      rule("team_eliminated", ChatSoundPatterns.NO_SEE_SPEC, ChatSoundPatterns.GAME_ELIMINATION),
      rule("creature_use", ChatSoundPatterns.CREATURE),
      rule("experience_earned", ChatSoundPatterns.QUEST_COMPLETE)
   };

   private static ChatSoundRuleRegistry.SoundRule rule(String var0, Pattern... var1) {
      return new ChatSoundRuleRegistry.SoundRule(var0, var1);
   }

   private ChatSoundRuleRegistry() {
   }

   record SoundRule(String soundId, Pattern... patterns) {
   }
}
