package Dev.lyricszymu.streambridge.filtering;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.media.NativeAudioPlayer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class RequestBlacklistManager {
   private volatile List<RequestBlacklistManager.Entry> compiledEntries = List.of();
   private volatile List<String> displayKeywords = List.of();

   public RequestBlacklistManager() {
      this.reloadFromConfig();
   }

   public static String normalizeDisplay(String var0) {
      return var0 == null ? "" : var0.trim().replaceAll("\\s+", " ");
   }

   public static String normalizeSearch(String var0) {
      return var0 == null ? "" : var0.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
   }

   public synchronized void reloadFromConfig() {
      LZConfig var1 = ConfigManager.get();
      if (var1 != null && var1.requestBlacklist != null && !var1.requestBlacklist.isEmpty()) {
         ArrayList var2 = new ArrayList(var1.requestBlacklist.size());
         ArrayList var3 = new ArrayList(var1.requestBlacklist.size());
         ArrayList var4 = new ArrayList(var1.requestBlacklist.size());

         for (String var6 : var1.requestBlacklist) {
            String var7 = normalizeDisplay(var6);
            String var8 = var7.toLowerCase(Locale.ROOT);
            if (!var8.isEmpty() && !var4.contains(var8)) {
               var4.add(var8);
               var2.add(new RequestBlacklistManager.Entry(var7, var8));
               var3.add(var7);
            }
         }

         this.compiledEntries = Collections.unmodifiableList(var2);
         this.displayKeywords = Collections.unmodifiableList(var3);
      } else {
         this.compiledEntries = List.of();
         this.displayKeywords = List.of();
      }
   }

   public synchronized boolean addKeyword(String var1) {
      String var2 = normalizeDisplay(var1);
      String var3 = var2.toLowerCase(Locale.ROOT);
      if (var3.isEmpty()) {
         return false;
      } else {
         LZConfig var4 = ConfigManager.get();
         if (var4 != null) {
            if (var4.requestBlacklist == null) {
               var4.requestBlacklist = new ArrayList<>();
            }

            for (String var6 : var4.requestBlacklist) {
               if (normalizeSearch(var6).equals(var3)) {
                  return false;
               }
            }

            var4.requestBlacklist.add(var2);
            ConfigManager.save();
         }

         this.reloadFromConfig();
         return true;
      }
   }

   public synchronized boolean removeKeyword(String var1) {
      String var2 = normalizeSearch(var1);
      if (var2.isEmpty()) {
         return false;
      } else {
         LZConfig var3 = ConfigManager.get();
         boolean var4 = false;
         if (var3 != null && var3.requestBlacklist != null) {
            var4 = var3.requestBlacklist.removeIf(var1x -> normalizeSearch(var1x).equals(var2));
            if (var4) {
               ConfigManager.save();
            }
         }

         this.reloadFromConfig();
         return var4;
      }
   }

   public synchronized void clearKeywords() {
      LZConfig var1 = ConfigManager.get();
      if (var1 != null && var1.requestBlacklist != null && !var1.requestBlacklist.isEmpty()) {
         var1.requestBlacklist.clear();
         ConfigManager.save();
      }

      this.compiledEntries = List.of();
      this.displayKeywords = List.of();
   }

   public List<String> getKeywords() {
      return this.displayKeywords;
   }

   public boolean isEmpty() {
      return this.compiledEntries.isEmpty();
   }

   public String findMatch(String var1) {
      if (var1 != null && !var1.isBlank()) {
         List var2 = this.compiledEntries;
         if (var2.isEmpty()) {
            return null;
         } else {
            String var3 = normalizeSearch(var1);
            if (var3.isEmpty()) {
               return null;
            } else {
               int var4 = 0;

               for (int var5 = var2.size(); var4 < var5; var4++) {
                  RequestBlacklistManager.Entry var6 = (RequestBlacklistManager.Entry)var2.get(var4);
                  if (var3.contains(var6.lower)) {
                     return var6.display;
                  }
               }

               return null;
            }
         }
      } else {
         return null;
      }
   }

   public String findTrackMatch(String var1, NativeAudioPlayer.NativeTrack var2) {
      List var3 = this.compiledEntries;
      if (var3.isEmpty()) {
         return null;
      } else {
         String var4 = this.findMatch(var1);
         if (var4 != null) {
            return var4;
         } else if (var2 == null) {
            return null;
         } else {
            String var5 = normalizeSearch(var2.title);
            String var6 = normalizeSearch(var2.artist);
            String var7 = !var5.isEmpty() && !var6.isEmpty() ? var5 + " " + var6 : "";
            String var8 = !var5.isEmpty() && !var6.isEmpty() ? var6 + " " + var5 : "";
            String var9 = !var5.isEmpty() && !var6.isEmpty() ? var6 + " - " + var5 : "";
            int var10 = 0;

            for (int var11 = var3.size(); var10 < var11; var10++) {
               RequestBlacklistManager.Entry var12 = (RequestBlacklistManager.Entry)var3.get(var10);
               String var13 = var12.lower;
               if (!var5.isEmpty() && var5.contains(var13)
                  || !var6.isEmpty() && var6.contains(var13)
                  || !var7.isEmpty() && var7.contains(var13)
                  || !var8.isEmpty() && var8.contains(var13)
                  || !var9.isEmpty() && var9.contains(var13)) {
                  return var12.display;
               }
            }

            return null;
         }
      }
   }

   private static final class Entry {
      final String display;
      final String lower;

      Entry(String var1, String var2) {
         this.display = var1;
         this.lower = var2;
      }
   }
}
