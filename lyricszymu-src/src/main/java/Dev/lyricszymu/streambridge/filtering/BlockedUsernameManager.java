package Dev.lyricszymu.streambridge.filtering;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class BlockedUsernameManager {
   private final Set<String> blockedSet = ConcurrentHashMap.newKeySet();

   public BlockedUsernameManager() {
      this.reloadFromConfig();
   }

   public static String normalize(String var0) {
      if (var0 == null) {
         return "";
      } else {
         String var1 = var0.trim().toLowerCase(Locale.ROOT);

         while (var1.startsWith("@")) {
            var1 = var1.substring(1).trim();
         }

         return var1;
      }
   }

   public synchronized void reloadFromConfig() {
      this.blockedSet.clear();
      LZConfig var1 = ConfigManager.get();
      if (var1 != null && var1.streamBlockedUsers != null) {
         for (String var3 : var1.streamBlockedUsers) {
            String var4 = normalize(var3);
            if (!var4.isEmpty()) {
               this.blockedSet.add(var4);
            }
         }
      }
   }

   public boolean isBlocked(String var1, String var2) {
      if (this.blockedSet.isEmpty()) {
         return false;
      } else {
         String var3 = normalize(var1);
         if (!var3.isEmpty() && this.blockedSet.contains(var3)) {
            return true;
         } else {
            String var4 = normalize(var2);
            return !var4.isEmpty() && this.blockedSet.contains(var4);
         }
      }
   }

   public synchronized boolean blockUsername(String var1) {
      String var2 = normalize(var1);
      if (var2.isEmpty()) {
         return false;
      } else {
         boolean var3 = this.blockedSet.add(var2);
         LZConfig var4 = ConfigManager.get();
         if (var4 != null) {
            if (var4.streamBlockedUsers == null) {
               var4.streamBlockedUsers = new ArrayList<>();
            }

            boolean var5 = false;

            for (String var7 : var4.streamBlockedUsers) {
               if (var2.equals(normalize(var7))) {
                  var5 = true;
                  break;
               }
            }

            if (!var5) {
               var4.streamBlockedUsers.add(var2);
               ConfigManager.save();
            }
         }

         return var3;
      }
   }

   public synchronized boolean unblockUsername(String var1) {
      String var2 = normalize(var1);
      if (var2.isEmpty()) {
         return false;
      } else {
         boolean var3 = this.blockedSet.remove(var2);
         LZConfig var4 = ConfigManager.get();
         if (var4 != null && var4.streamBlockedUsers != null) {
            boolean var5 = var4.streamBlockedUsers.removeIf(var1x -> var2.equals(normalize(var1x)));
            if (var5) {
               ConfigManager.save();
               var3 = true;
            }
         }

         return var3;
      }
   }

   public synchronized void clearBlocked() {
      this.blockedSet.clear();
      LZConfig var1 = ConfigManager.get();
      if (var1 != null && var1.streamBlockedUsers != null) {
         var1.streamBlockedUsers.clear();
         ConfigManager.save();
      }
   }

   public List<String> getBlockedUsernames() {
      ArrayList var1 = new ArrayList<>(this.blockedSet);
      Collections.sort(var1);
      return Collections.unmodifiableList(var1);
   }
}
