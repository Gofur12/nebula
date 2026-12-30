package com.soundify.feature.bedwars.chat;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

final class ChatSoundPatterns {
   static final Pattern BOW_POWER = pattern("đã mua Bow .*Power I", "You purchased Bow .*Power I", "đã mua Cung \\(Sức Mạnh I\\)");
   static final String[] VOID_BY_CLIENT = new String[]{".*đã bị đẩy xuống void bởi %s.*", ".*đã bị đánh rơi xuống vực bởi %s.*", ".*đã bị đẩy bởi %s.*"};
   static final Pattern NIGHT_VISION = pattern("Đăng nhập thành công!", "You now have night vision!");
   static final Pattern ALREADY_PURCHASED = pattern(
      "Bạn đã mua món đó rồi!",
      "You've already purchased this item!",
      "You already have a higher tier item",
      "You do not have the rank required for this bonus!"
   );
   private static final Map<ChatSoundPatterns.ClientPatternKey, Pattern> CLIENT_PATTERN_CACHE = new ConcurrentHashMap<>();
   static final Pattern ARMOR2 = pattern("đã mua Reinforced Armor II", "purchased Reinforced Armor II", "đã mua nâng cấp Reinforced Armor II");
   static final Pattern ARMOR4 = pattern("đã mua Reinforced Armor IV", "purchased Reinforced Armor IV", "đã mua nâng cấp Reinforced Armor IV");
   static final Pattern DISCONNECTED = pattern("đã thoát", "disconnected", "has quit!");
   static final Pattern CANT_PLACE = pattern(
      "Không thể đặt block",
      "You can.?t place blocks here!",
      "Build height limit reached!",
      "You cannot build any further down!",
      "Không thể đặt khối ở đây!",
      "Đã đạt giới hạn độ cao!"
   );
   static final Pattern IRON_ARMOR = pattern("mua Permanent Iron Armor", "purchased Permanent Iron Armor", "đã mua giáp sắt");
   private static final int MAX_CLIENT_PATTERN_CACHE = 256;
   static final Pattern CHAT_LIMIT = pattern(
      "Hãy chờ .* giây nữa.*",
      "You cannot say the same message twice!",
      "Hãy chờ .* giây trước khi gửi tiếp!",
      "Bạn không thể chọn team và bạn đang ở trong party!",
      "Bạn đã ở trong team này rồi!",
      "Bạn phải chờ .* giây nữa để dùng lệnh này!",
      "Bạn không thể cướp pet của người khác!",
      "Bạn chưa thể nhận phần quà này!",
      "Not all enemy beds are destroyed yet!",
      "Lệnh này không tồn tại!",
      "Bạn không thể mở rương",
      "Please wait 0.5s to use that again",
      "You must wait 2 seconds between spray uses!",
      "You must wait  .* seconds until you can use",
      "You cannot open this Chest as the .* has not been eliminated!",
      "You are not allowed to use that command as a spectator!",
      "You are not allowed to leave this area!",
      "You must wait 3s between uses!",
      "You can't deposit this item!",
      "You need at least 2 items of this type to deposit!",
      "Something went wrong trying to send you to that server!",
      "You don't have to manually start Challenges!",
      "You have not unlocked this challenge yet!",
      "No game to rejoin",
      "No favorite servers available!",
      "You can't start this quest right now!",
      "You have chat disabled!",
      "You can't increase the speed any",
      "You can't report yourself!",
      "Please wait a little before using that!",
      "You already have a booster active!",
      "Bạn đang ở trong party khác rồi!",
      "Bạn đã vượt quá chiều cao giới hạn!",
      "You cannot ride other people's pets!",
      "You must be on ground to use this!",
      "You can't purchase any more traps once your bed is destroyed!",
      "Please wait a bit to start chatting!",
      "Trận đấu hiện tại đã bắt đầu rồi!",
      "You can't use this item while in a party!",
      "Bạn cần có ít nhất hai vật phẩm này để cất!",
      "Bạn không thể cất vật phẩm này!",
      "Bạn không thể làm điều này trong trò chơi.",
      "Bạn đang gửi tin nhắn quá nhanh!.*"
   );
   static final Pattern EMERALD_FORGE = pattern("đã mua Emerald Forge", "purchased Emerald Forge", "đã mua nâng cấp Emerald Forge");
   static final Pattern MINER2 = pattern("đã mua Maniac Miner II", "purchased Maniac Miner II", "đã mua nâng cấp Maniac Miner II");
   static final Pattern COUNTER_TRAP = pattern("đã mua Counter-Offensive Trap", "purchased Counter-Offensive Trap", "đã mua nâng cấp Bẫy phản công");
   static final Pattern TRAP_ACTIVATED = pattern("đã được kích hoạt!", "was set off!", "Đã bị tắt");
   static final Pattern JOINED_TEAM = pattern("Bạn đã tham gia team", "You started the .* Quest ", "Bạn đã chọn đội .*!");
   static final Pattern CANT_BREAK = pattern(
      "Bạn chỉ có thể phá block được đặt bởi người chơi!",
      "Bạn chỉ có thể phá vỡ các khối",
      "You can't break blocks here!",
      "You can only break blocks placed by a player!",
      "You can't destroy your own bed!",
      "You are not allowed to break blocks",
      "phá giường của chính mình!"
   );
   static final Pattern SPECTATOR = pattern("Bạn đang theo dõi phòng", "Your bed was destroyed so you are a spectator!", "You can now see other spectators!");
   static final Pattern QUEST_COMPLETE = pattern(
      "Weekly Quest .*Completed!", "Daily Quest .*Completed!", "Offensive Completed!", "Defensive Completed!", "Support Completed!"
   );
   static final String GAME_JOIN_BY_CLIENT = "%s\\s+đã\\s+tham\\s+gia\\s+trò\\s+chơi.*";
   static final Pattern PLAYER_VIS_ON = pattern("Player visibility enabled!");
   static final Pattern ELIMINATED = pattern("Bạn đã bị loại", "You have been eliminated!");
   static final Pattern ALARM_TRAP = pattern("đã mua Alarm Trap", "purchased Reveal Trap", "đã mua nâng cấp Bẫy báo động");
   static final Pattern ALL_BEDS_DESTROYED = pattern("Tất cả giường đã bị phá hủy!", "All beds have been destroyed!");
   static final Pattern MINER_FATIGUE_TRAP = pattern("đã mua Miner Fatigue Trap", "purchased Miner Fatigue Trap", "đã mua nâng cấp Bẫy đào chậm");
   static final Pattern MINER1 = pattern("đã mua Maniac Miner I", "purchased Maniac Miner I", "đã mua nâng cấp Maniac Miner I");
   static final Pattern BOW_PUNCH = pattern("đã mua Bow .*Punch I", "You purchased Bow .*Punch I", "đã mua cung \\(Sức mạnh I, Bật lùi I\\)");
   static final Pattern XP = pattern("Điểm kinh nghiệm", "Bed Wars XP ", "\\+.* kinh nghiệm.*");
   static final Pattern CLAIMED = pattern("Bạn đã nhận quà", "You successfully claimed");
   static final Pattern ARMOR1 = pattern("đã mua Reinforced Armor I", "purchased Reinforced Armor I", "đã mua nâng cấp Reinforced Armor I");
   static final Pattern PLAYER_VIS_OFF = pattern("Player visibility disabled!");
   static final Pattern ENDER_PEARL = pattern("mua Ender Pearl", "purchased Ender Pearl", "đã mua Ngọc Ender");
   static final Pattern OWN_BED_DESTROYED = pattern(".*Giường của bạn đã bị phá bởi.*");
   static final Pattern DRAGON_BUFF_PATTERN = pattern("đã mua Dragon Buff", "purchased Cushioned Boost", "đã mua nâng cấp Dragon Buff");
   static final Pattern BLINDNESS_TRAP = pattern("đã mua It's a trap!", "purchased Blindness Trap", "đã mua nâng cấp It's a trap!");
   static final Pattern MOLTEN_FORGE = pattern("đã mua Molten Forge", "purchased Molten Forge", "đã mua nâng cấp Molten Forge");
   static final Pattern HEAL_POOL_PATTERN = pattern("đã mua Heal Pool", "purchased Heal Pool", "đã mua nâng cấp Heal Pool");
   static final Pattern SLOW_FALLING_PATTERN = pattern("đã mua nâng cấp Giày đệm êm");
   static final Pattern PROTECT_BED = pattern("Protect your bed and destroy the enemy beds", "Nhiệm vụ của bạn là bảo vệ giường");
   static final Pattern REWARD = pattern("Phần thưởng Chiến Thắng", "You earned .* Mystery Dust!", "Quest.* Completed!");
   static final Pattern INVIS_DISABLED = pattern("Bạn không còn tàng hình nữa!");
   static final Pattern PURCHASED_ALREADY = pattern("món đó rồi!", "already purchased this item!");
   static final Pattern CHAIN_ARMOR = pattern("mua Permanent Chainmail Armor", "purchased Permanent Chainmail Armor", "đã mua giáp xích");
   static final Pattern GENERATORS = pattern("Generators .?.? .?.?.?c n.?ng l.?n .?.?p");
   static final Pattern DIA_SWORD = pattern("mua Diamond Sword", "purchased Diamond Sword", "đã mua kiếm kim cương");
   static final Pattern NO_SEE_SPEC = pattern("You can no longer see other spectators!");
   static final Pattern INVIS_POTION = pattern("mua Invisibility Potion", "purchased Invisibility Potion", "đã mua thuốc tàng hình");
   static final ChatSoundPatterns.ClientSoundRule KILL_BY_CLIENT = new ChatSoundPatterns.ClientSoundRule(
      "kill", ".*đã bị giết bởi %s.*", ".*by %s.*", ".*combat to %s.*", ".*edge with %s.*", ".*drinking contest with %s.*"
   );
   static final Pattern SPEED_BUFF = pattern("You now have Speed");
   static final Pattern OBSIDIAN = pattern("mua Obsidian", "purchased Obsidian", "đã mua Hắc diện thạch");
   static final Pattern NO_LONGER_HAVE = pattern("You no longer have");
   static final Pattern IRON_FORGE = pattern("đã mua Iron Forge", "purchased Iron Forge", "đã mua nâng cấp Iron Forge");
   static final ChatSoundPatterns.ClientSoundRule BED_DESTROYED_BY_CLIENT = new ChatSoundPatterns.ClientSoundRule("bed_dig", ".*Bed đã bị phá hủy bởi %s.*");
   static final Pattern GOLDEN_FORGE = pattern("đã mua Golden Forge", "purchased Golden Forge", "đã mua nâng cấp Golden Forge");
   static final Pattern NO_EMERALD = pattern("Bạn không có Emerald!", "You need to be MVP.* to use this feature!");
   static final Pattern DEPOSITED = pattern("Đã cất .* vào", "Bạn đã gửi .*");
   static final Pattern GAME_ELIMINATION = pattern("ELIMINATION >", "TEAM ELIMINATED >");
   static final Pattern DIA_ARMOR = pattern("mua Permanent Diamond Armor", "purchased Permanent Diamond Armor", "đã mua giáp kim cương");
   private static final int CHAT_PATTERN_FLAGS = 66;
   static final Pattern BRIDGE_EGG = pattern("Bạn đã mua Bridge Egg", "You purchased Bridge Egg");
   static final Pattern ARMOR3 = pattern("đã mua Reinforced Armor III", "purchased Reinforced Armor III", "đã mua nâng cấp Reinforced Armor III");
   static final Pattern PURCHASED = pattern("Bạn đã mua", "You purchased");
   static final Pattern SHARPENED_SWORD = pattern("đã mua Sharpened Sword", "purchased Sharpened Swords", "đã mua nâng cấp Sắc bén");
   static final ChatSoundPatterns.ClientSoundRule HEADSHOT = new ChatSoundPatterns.ClientSoundRule(
      "headshot", ".* bị bắn chết bởi %s.*", ".*đã bị bắn bởi %s.*"
   );
   static final Pattern COMPASS_INFO = pattern("Once you select a player using your compass", "You will now by default use First Person spectating!");
   static final Pattern JUMP_POTION = pattern("mua Jump V Potion", "purchased Jump Boost V Potion", "đã mua thuốc nhảy cao");
   static final Pattern NOT_ENOUGH = pattern("Không đủ tài nguyên! Bạn cần thêm", "You don't have enough", "Bạn không đủ", "Bạn cần thêm");
   static final Pattern RESPAWN = pattern("You will respawn in 10 seconds!", "Bạn sẽ hồi sinh sau 10 giây!");
   static final ChatSoundPatterns.ClientSoundRule INVITED = new ChatSoundPatterns.ClientSoundRule("call", ".*%s đã gọi thêm người chơi.*");
   static final Pattern CREATURE = pattern(
      "Your creature will fight for you for .?.? seconds", "Bạn đã mua Bed Bug", "Bạn đã mua Dream Defender", "Bạn đã mua Bọ rệp", "Bạn đã mua người sắt"
   );
   static final Pattern SPEED_POTION = pattern("mua Speed II Potion", "purchased Speed II Potion", "đã mua thuốc tăng tốc");

   static boolean containsClientPattern(String var0, String var1, String var2) {
      return clientPattern(var1, var2, false).matcher(var0).find();
   }

   static boolean matchesAny(String var0, Pattern... var1) {
      for (Pattern var5 : var1) {
         if (var5.matcher(var0).find()) {
            return true;
         }
      }

      return false;
   }

   static Pattern compileChatPattern(String var0) {
      return Pattern.compile(var0, 66);
   }

   static Pattern pattern(String... var0) {
      return compileChatPattern(String.join("|", var0));
   }

   private ChatSoundPatterns() {
   }

   static boolean matchesClientPattern(String var0, String var1, String var2) {
      return clientPattern(var1, var2, true).matcher(var0).matches();
   }

   static boolean matchesAnyClientPattern(String var0, String var1, String... var2) {
      for (String var6 : var2) {
         if (matchesClientPattern(var0, var6, var1)) {
            return true;
         }
      }

      return false;
   }

   private static Pattern clientPattern(String var0, String var1, boolean var2) {
      ChatSoundPatterns.ClientPatternKey var3 = new ChatSoundPatterns.ClientPatternKey(var0, var1 == null ? "" : var1, var2);
      if (!CLIENT_PATTERN_CACHE.containsKey(var3) && CLIENT_PATTERN_CACHE.size() >= 256) {
         CLIENT_PATTERN_CACHE.clear();
      }

      return CLIENT_PATTERN_CACHE.computeIfAbsent(var3, var0x -> {
         String var1x = Pattern.quote(var0x.clientName());
         String var2x = var0x.template().replace("%s", var1x);
         return compileChatPattern(var2x);
      });
   }

   private record ClientPatternKey(String template, String clientName, boolean fullMatch) {
   }

   record ClientSoundRule(String soundId, String... patternTemplates) {
   }
}
