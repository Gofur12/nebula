package Dev.lyricszymu.streambridge.filtering;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class BanwordManager {
   private volatile List<Pattern> compiledPatterns = List.of();
   private volatile List<String> rawTerms = List.of();

   public BanwordManager() {
      this.reloadFromConfig();
   }

   public synchronized void reloadFromConfig() {
      LZConfig var1 = ConfigManager.get();
      if (var1 != null && var1.streamBanwords != null && !var1.streamBanwords.isEmpty()) {
         ArrayList var2 = new ArrayList();
         ArrayList var3 = new ArrayList();

         for (String var5 : var1.streamBanwords) {
            if (var5 != null) {
               String var6 = var5.trim().toLowerCase(Locale.ROOT);
               if (!var6.isEmpty() && !var2.contains(var6)) {
                  var2.add(var6);
                  var3.add(buildPattern(var6));
               }
            }
         }

         this.rawTerms = Collections.unmodifiableList(var2);
         this.compiledPatterns = Collections.unmodifiableList(var3);
      } else {
         this.rawTerms = List.of();
         this.compiledPatterns = List.of();
      }
   }

   private static Pattern buildPattern(String var0) {
      String var1 = Pattern.quote(var0);
      boolean var2 = Character.isLetterOrDigit(var0.charAt(0));
      boolean var3 = Character.isLetterOrDigit(var0.charAt(var0.length() - 1));
      String var4 = (var2 ? "\\b" : "") + var1 + (var3 ? "\\b" : "");
      return Pattern.compile(var4, 66);
   }

   public synchronized boolean addBanword(String var1) {
      if (var1 == null) {
         return false;
      } else {
         String var2 = var1.trim().toLowerCase(Locale.ROOT);
         if (var2.isEmpty()) {
            return false;
         } else {
            LZConfig var3 = ConfigManager.get();
            if (var3 != null) {
               if (var3.streamBanwords == null) {
                  var3.streamBanwords = new ArrayList<>();
               }

               for (String var5 : var3.streamBanwords) {
                  if (var5 != null && var5.trim().equalsIgnoreCase(var2)) {
                     return false;
                  }
               }

               var3.streamBanwords.add(var2);
               ConfigManager.save();
            }

            this.reloadFromConfig();
            return true;
         }
      }
   }

   public synchronized boolean removeBanword(String var1) {
      if (var1 == null) {
         return false;
      } else {
         String var2 = var1.trim().toLowerCase(Locale.ROOT);
         LZConfig var3 = ConfigManager.get();
         boolean var4 = false;
         if (var3 != null && var3.streamBanwords != null) {
            var4 = var3.streamBanwords.removeIf(var1x -> var1x != null && var1x.trim().equalsIgnoreCase(var2));
            if (var4) {
               ConfigManager.save();
            }
         }

         this.reloadFromConfig();
         return var4;
      }
   }

   public synchronized void clearBanwords() {
      LZConfig var1 = ConfigManager.get();
      if (var1 != null && var1.streamBanwords != null) {
         var1.streamBanwords.clear();
         ConfigManager.save();
      }

      this.rawTerms = List.of();
      this.compiledPatterns = List.of();
   }

   public List<String> getBanwords() {
      return this.rawTerms;
   }

   public boolean containsBanword(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         List var2 = this.compiledPatterns;
         if (var2.isEmpty()) {
            return false;
         } else {
            int var3 = 0;

            for (int var4 = var2.size(); var3 < var4; var3++) {
               if (((Pattern)var2.get(var3)).matcher(var1).find()) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public BanwordManager.FilterResult filterMessage(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         List var2 = this.compiledPatterns;
         if (var2.isEmpty()) {
            return BanwordManager.FilterResult.pass(var1);
         } else {
            LZConfig var3 = ConfigManager.get();
            boolean var4 = var3 != null && var3.streamFilterBlockWholeMessage;
            String var5 = var1;
            boolean var6 = false;
            int var7 = 0;

            for (int var8 = var2.size(); var7 < var8; var7++) {
               Matcher var9 = ((Pattern)var2.get(var7)).matcher(var5);
               if (var9.find()) {
                  var6 = true;
                  if (var4) {
                     return BanwordManager.FilterResult.dropped();
                  }

                  StringBuilder var10 = new StringBuilder(var5.length());
                  int var11 = 0;

                  do {
                     var10.append(var5, var11, var9.start());
                     int var12 = Math.max(3, var9.end() - var9.start());

                     for (int var13 = 0; var13 < var12; var13++) {
                        var10.append('*');
                     }

                     var11 = var9.end();
                  } while (var9.find());

                  var10.append(var5, var11, var5.length());
                  var5 = var10.toString();
               }
            }

            return var6 ? BanwordManager.FilterResult.masked(var5) : BanwordManager.FilterResult.pass(var1);
         }
      } else {
         return BanwordManager.FilterResult.pass("");
      }
   }

   public static final class FilterResult {
      public final boolean blocked;
      public final boolean modified;
      public final String filteredText;

      private FilterResult(boolean var1, boolean var2, String var3) {
         this.blocked = var1;
         this.modified = var2;
         this.filteredText = var3;
      }

      public static BanwordManager.FilterResult pass(String var0) {
         return new BanwordManager.FilterResult(false, false, var0);
      }

      public static BanwordManager.FilterResult masked(String var0) {
         return new BanwordManager.FilterResult(false, true, var0);
      }

      public static BanwordManager.FilterResult dropped() {
         return new BanwordManager.FilterResult(true, true, "");
      }
   }
}
