package Dev.lyricszymu.media;

import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class TitleCleaner {
   private static final Pattern BRACKETS = Pattern.compile("\\s*[\\(\\[\\{\u3010][^\\)\\]\\}\u3011]*[\\)\\]\\}\u3011]");
   private static final Pattern NOISE = Pattern.compile(
      "(?i)\\b(official\\s*(music\\s*)?(video|audio|mv|lyric(s)?\\s*video|visuali[sz]er)|official\\s*mv|music\\s*video|lyrics?\\s*video|lirik(\\s*lagu)?|terjemahan|sub\\s*indo|color\\s*coded|live\\s*(performance|session|at)?|acoustic\\s*(version)?|karaoke|minus\\s*one|lyrics?|audio|video\\s*clip|clip\\s*officiel|hd|hq|4k|1080p|mv|pv|remaster(ed)?(\\s*\\d{4})?|sped\\s*up|slowed(\\s*\\+?\\s*reverb)?|nightcore|8d\\s*audio|extended|radio\\s*edit|bass\\s*boosted|full\\s*album)\\b"
   );
   private static final Pattern FEAT = Pattern.compile("(?i)\\s*[\\(\\[]?\\s*\\b(feat\\.?|ft\\.?|featuring|with)\\s+[^\\)\\]\\-]*[\\)\\]]?");

   private TitleCleaner() {
   }

   public static String[] splitYoutube(String var0, String var1) {
      if (var0 == null) {
         return new String[]{var1 == null ? "" : var1.trim(), ""};
      }

      String var2 = var0.replaceFirst("^\\(\\d+\\)\\s*", "").trim();
      var2 = var2.replaceAll("(?i)\\s*[-\u2013\u2014|]\\s*youtube(\\s*music)?\\s*$", "").trim();
      String var3 = var1 == null ? "" : var1;
      var3 = var3.replaceAll("(?i)\\s*-\\s*topic$", "").replaceAll("(?i)vevo$", "").replaceAll("(?i)\\s*official(\\s*channel)?$", "").trim();

      for (String var7 : new String[]{" - ", " \u2013 ", " \u2014 ", " | "}) {
         int var8 = var2.indexOf(var7);
         if (var8 > 0) {
            String var9 = var2.substring(0, var8).trim();
            String var10 = var2.substring(var8 + var7.length()).trim();
            if (!var10.isEmpty()) {
               if (var7.equals(" | ")) {
                  return new String[]{var3, var9};
               }

               return new String[]{var9, var10};
            }
         }
      }

      return new String[]{var3, var2};
   }

   public static String clean(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = BRACKETS.matcher(var0).replaceAll(" ");
      var1 = NOISE.matcher(var1).replaceAll(" ");
      var1 = var1.replaceAll("\\s*\\|\\s*.*$", "");
      var1 = var1.replaceAll("\\s+[-\u2013\u2014]\\s*$", "");
      var1 = var1.replaceAll("\\s{2,}", " ").trim();
      return var1.isEmpty() ? var0.trim() : var1;
   }

   public static String mainArtist(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.split("(?i)\\s*(,|&|;|\\bx\\b|\\bfeat\\.?|\\bft\\.?|\\bwith\\b|/)\\s*")[0];
      return var1.trim().isEmpty() ? var0.trim() : var1.trim();
   }

   public static String fold(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.toLowerCase(Locale.ROOT).replace('\u0131', 'i').replace("\u0130", "i");
      return Normalizer.normalize(var1, Form.NFD).replaceAll("\\p{M}+", "");
   }

   public static List<String[]> variants(String var0, String var1) {
      LinkedHashSet<String> var2 = new LinkedHashSet<>();
      ArrayList<String[]> var3 = new ArrayList<>();
      String var4 = var0 == null ? "" : var0;
      String var5 = var1 == null ? "" : var1;
      ArrayList<String[]> var6 = new ArrayList<>();
      var6.add(new String[]{var4, var5});
      var6.add(new String[]{var4, FEAT.matcher(var5).replaceAll(" ").trim()});
      var6.add(new String[]{var4, clean(var5)});
      var6.add(new String[]{mainArtist(var4), clean(FEAT.matcher(var5).replaceAll(" "))});
      if (!var5.contains(" - ") && !var5.contains(" \u2013 ") && !var5.contains(" \u2014 ") && !var5.contains(" | ")) {
         var6.add(new String[]{mainArtist(var4), clean(var5).replaceAll("\\s+-\\s+.*$", "")});
      } else {
         String[] var7 = splitYoutube(var5, var4);
         String var8 = var7[0];
         String var9 = var7[1];
         var6.add(new String[]{var8, var9});
         var6.add(new String[]{var8, clean(var9)});
         var6.add(new String[]{mainArtist(var8), clean(FEAT.matcher(var9).replaceAll(" "))});
      }

      String var15 = clean(FEAT.matcher(var5).replaceAll(" "));
      String var16 = Normalizer.normalize(var15.replace('\u0131', 'i').replace('\u0130', 'I'), Form.NFD).replaceAll("\\p{M}+", "");
      String var17 = Normalizer.normalize(mainArtist(var4).replace('\u0131', 'i').replace('\u0130', 'I'), Form.NFD).replaceAll("\\p{M}+", "");
      var6.add(new String[]{var17, var16});

      for (String[] var11 : var6) {
         String var12 = var11[0] == null ? "" : var11[0].trim();
         String var13 = var11[1] == null ? "" : var11[1].replaceAll("\\s{2,}", " ").trim();
         if (!var13.isEmpty()) {
            String var14 = (var12 + "|" + var13).toLowerCase(Locale.ROOT);
            if (var2.add(var14)) {
               var3.add(new String[]{var12, var13});
            }
         }
      }

      return var3;
   }
}
