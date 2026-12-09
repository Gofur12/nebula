package Dev.lyricszymu.lyrics;

import Dev.lyricszymu.config.ConfigManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class Lyrics {
   private static final ThreadLocal<Double> SONG_RATE = ThreadLocal.withInitial(() -> 4.5);
   public final List<Lyrics.Line> lines;
   public final boolean synced;
   public final String source;
   public final boolean wordSynced;
   public volatile long matchedDurationMs = -1L;

   public Lyrics withMatchedDurationMs(long var1) {
      if (var1 > 0L) {
         this.matchedDurationMs = var1;
      }

      return this;
   }

   public static String show(String var0) {
      return var0 != null && ConfigManager.get().allCaps ? upper(var0) : var0;
   }

   public static String upper(String var0) {
      if (var0 == null) {
         return null;
      } else {
         Locale var1 = Locale.ROOT;

         try {
            String var2 = Minecraft.getInstance().options.languageCode;
            if (var2 != null && (var2.startsWith("tr") || var2.startsWith("az"))) {
               var1 = Locale.forLanguageTag("tr");
            }
         } catch (Throwable var3) {
         }

         return var0.toUpperCase(var1);
      }
   }

   static int syllables(String var0) {
      int var3 = 0;
      boolean var4 = false;

      for (int var2 = 0; var2 < var0.length(); var2++) {
         char var1 = Character.toLowerCase(var0.charAt(var2));
         boolean var5 = "aeiouy\u0131\u00f6\u00fc\u00e2\u00ea\u00ee\u00f4\u00fb\u00e0\u00e8\u00ec\u00f2\u00f9\u00e1\u00e9\u00ed\u00f3\u00fa\u00e4\u00eb\u00ef\u00e3\u00f5\u00e5\u00e6\u00f8\u0153"
               .indexOf(var1)
            >= 0;
         if (var5 && !var4) {
            var3++;
         }

         var4 = var5;
      }

      if (var3 == 0) {
         int var8 = 0;

         for (int var7 = 0; var7 < var0.length(); var7++) {
            if (Character.isLetterOrDigit(var0.charAt(var7))) {
               var8++;
            }
         }

         var3 = Math.max(1, (int)Math.round(var8 / 2.5));
      }

      return var3;
   }

   private static double songRate(List<long[]> var0, List<String> var1, long var2) {
      ArrayList var4 = new ArrayList();

      for (int var5 = 0; var5 < var1.size(); var5++) {
         long var9 = ((long[])var0.get(var5))[0];
         long var11 = ((long[])var0.get(var5)).length > 1 ? ((long[])var0.get(var5))[1] : (var5 + 1 < var1.size() ? ((long[])var0.get(var5 + 1))[0] : -1L);
         String[] var6;
         long var7;
         if (var11 > var9 && (var7 = var11 - var9) >= 700L && var7 <= 8000L && (var6 = ((String)var1.get(var5)).trim().split("\\s+")).length >= 2) {
            int var13 = 0;

            for (String var17 : var6) {
               var13 += syllables(var17);
            }

            var4.add(var13 / (var7 / 1000.0));
         }
      }

      if (var4.size() < 3) {
         return 4.5;
      } else {
         Collections.sort(var4);
         double var18 = (Double)var4.get(Math.min(var4.size() - 1, (int)(var4.size() * 0.75)));
         return Math.max(2.5, Math.min(10.0, var18 * 1.05));
      }
   }

   public Lyrics(List<long[]> var1, List<String> var2, boolean var3, String var4, long var5) {
      this(var1, var2, var3, var4, var5, null);
   }

   public Lyrics(List<long[]> var1, List<String> var2, boolean var3, String var4, long var5, List<List<Lyrics.Word>> var7) {
      ArrayList var9 = new ArrayList();
      SONG_RATE.set(songRate(var1, var2, var5));

      try {
         for (int var8 = 0; var8 < var2.size(); var8++) {
            long var11 = ((long[])var1.get(var8))[0];
            long var13 = ((long[])var1.get(var8)).length > 1
               ? ((long[])var1.get(var8))[1]
               : (var8 + 1 < var2.size() ? ((long[])var1.get(var8 + 1))[0] : (var5 > var11 ? Math.min(var5, var11 + 6000L) : var11 + 5000L));
            if (var13 - var11 > 9000L) {
               var13 = var11 + 9000L;
            }

            List var10 = var7 != null && var8 < var7.size() ? (List)var7.get(var8) : null;
            if (var10 != null && !var10.isEmpty()) {
               var13 = Math.max(var13, ((Lyrics.Word)var10.get(var10.size() - 1)).end);
            }

            var9.add(new Lyrics.Line(var9.size(), (String)var2.get(var8), var11, var13, var10));
         }
      } finally {
         SONG_RATE.remove();
      }

      this.lines = Collections.unmodifiableList(var9);
      this.synced = var3;
      this.source = var4;
      boolean var19 = var7 != null;
      if (var19) {
         for (List var12 : var7) {
            if (var12 == null || var12.isEmpty()) {
               var19 = false;
               break;
            }
         }
      }

      this.wordSynced = var19 && !var9.isEmpty();
   }

   public int indexOfLastStartedBefore(long var1) {
      List var3 = this.lines;
      if (var3 != null && !var3.isEmpty() && var1 >= ((Lyrics.Line)var3.get(0)).start) {
         int var4 = 0;
         int var5 = var3.size() - 1;
         int var6 = -1;

         while (var4 <= var5) {
            int var7 = var4 + var5 >>> 1;
            Lyrics.Line var8 = (Lyrics.Line)var3.get(var7);
            if (var8.start <= var1) {
               var6 = var7;
               var4 = var7 + 1;
            } else {
               var5 = var7 - 1;
            }
         }

         return var6;
      } else {
         return -1;
      }
   }

   public Lyrics.Line lineAt(long var1) {
      int var3 = this.indexOfLastStartedBefore(var1);
      if (var3 < 0) {
         return null;
      } else {
         Lyrics.Line var4 = this.lines.get(var3);
         return var1 > var4.end ? null : var4;
      }
   }

   public Lyrics.Line lastStartedBefore(long var1) {
      int var3 = this.indexOfLastStartedBefore(var1);
      return var3 < 0 ? null : this.lines.get(var3);
   }

   public static final class Line {
      public final int index;
      public final String text;
      public final long start;
      public final long end;
      public final List<Lyrics.Word> words;
      public final boolean estimated;

      Line(int var1, String var2, long var3, long var5) {
         this(var1, var2, var3, var5, null);
      }

      Line(int var1, String var2, long var3, long var5, List<Lyrics.Word> var7) {
         this.index = var1;
         this.text = var2;
         this.start = var3;
         this.end = var5;
         this.estimated = var7 == null || var7.isEmpty();
         this.words = !this.estimated ? Collections.unmodifiableList(new ArrayList<>(var7)) : splitWords(var2, var3, var5);
      }

      public void retime(double var1) {
         if (this.estimated && !this.words.isEmpty()) {
            long var3 = this.end - 40L;

            for (Lyrics.Word var6 : this.words) {
               var6.start = Math.min(var3, this.start + Math.round((var6.origStart - this.start) * var1));
               var6.end = Math.min(var3, this.start + Math.round((var6.origEnd - this.start) * var1));
            }
         }
      }

      public long guessedEnd() {
         return this.words.isEmpty() ? this.end : this.words.get(this.words.size() - 1).origEnd;
      }

      private static List<Lyrics.Word> splitWords(String var0, long var1, long var3) {
         String[] var5 = var0.trim().split("\\s+");
         ArrayList var6 = new ArrayList();
         if (var5.length != 0 && !var5[0].isEmpty()) {
            long var7 = Math.max(120L, var3 - var1);
            int[] var9 = new int[var5.length];
            int var10 = 0;

            for (int var11 = 0; var11 < var5.length; var11++) {
               var9[var11] = Lyrics.syllables(var5[var11]);
               var10 += var9[var11];
            }

            double var36 = var10 / (var7 / 1000.0);
            double var13 = Lyrics.SONG_RATE.get();
            long var15 = var36 >= var13 * 0.9 ? (long)(var7 * 0.8) : Math.max((long)(var10 / var13 * 1000.0), (long)(var7 * 0.65));
            var15 = Math.max(Math.min(250L, var7), Math.min(var15, (long)(var7 * 0.88)));
            double var17 = 0.0;

            for (int var22 : var9) {
               var17 += var22 + 0.6;
            }

            long var38 = Math.min(130L, Math.max(20L, (var7 - 20L) / Math.max(1, var5.length)));
            long var39 = Math.max(var1, var3 - 25L);
            double var23 = var1;

            for (int var25 = 0; var25 < var5.length; var25++) {
               double var26 = var15 * ((var9[var25] + 0.6) / var17);
               long var28 = var6.isEmpty() ? var1 - var38 : ((Lyrics.Word)var6.get(var6.size() - 1)).start;
               long var30 = var7 < 800L ? 20L : 60L;
               long var32 = var25 == 0 ? var1 : Math.min(var39, Math.max(var28 + var38, (long)var23 - var30));
               long var34 = Math.min(var3, Math.max(var32 + 30L, (long)(var23 + var26) - var30));
               var6.add(new Lyrics.Word(var5[var25], var32, var34));
               var23 += var26;
            }

            return Collections.unmodifiableList(var6);
         } else {
            return var6;
         }
      }

      public static Lyrics.Line notes(int var0, String var1, long var2, long var4) {
         return new Lyrics.Line(var0, var1, var2, var4);
      }

      public int wordAt(long var1) {
         if (!this.words.isEmpty() && var1 >= this.start) {
            int var3 = 0;
            int var4 = this.words.size() - 1;
            int var5 = -1;

            while (var3 <= var4) {
               int var6 = var3 + var4 >>> 1;
               if (this.words.get(var6).start <= var1) {
                  var5 = var6;
                  var3 = var6 + 1;
               } else {
                  var4 = var6 - 1;
               }
            }

            return var5;
         } else {
            return -1;
         }
      }
   }

   public static final class Word {
      public final String text;
      public volatile long start;
      public volatile long end;
      final long origStart;
      final long origEnd;

      Word(String var1, long var2, long var4) {
         this.text = var1;
         this.start = var2;
         this.end = var4;
         this.origStart = var2;
         this.origEnd = var4;
      }

      public static Lyrics.Word of(String var0, long var1, long var3) {
         return new Lyrics.Word(var0, var1, var3);
      }
   }
}
