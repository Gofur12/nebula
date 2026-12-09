package Dev.lyricszymu.streambridge;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class ZymuKeyValidator {
   private static final String ZYMU_SECRET = "GANTI_DENGAN_RAHASIA_KAMU_2026";
   private static final char[] HEX_UPPER = "0123456789ABCDEF".toCharArray();
   private static final Pattern KEY_FORMAT = Pattern.compile("^ZYMU-[A-F0-9]{4}-[A-F0-9]{4}-[A-F0-9]{4}-[A-F0-9]{4}$");
   private static final Pattern HANDLE_URL_PATTERN = Pattern.compile("tiktok\\.com/@([A-Za-z0-9_.]+)");
   public static final String FULL_MASK = "\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022";
   public static final String MISMATCH_WARNING = "Zymu Key tidak cocok untuk akun TikTok ini";

   private ZymuKeyValidator() {
   }

   public static String normalizeTiktokUsername(String var0) {
      return var0 == null ? "" : var0.trim().replaceFirst("^@+", "").toLowerCase(Locale.ROOT);
   }

   public static String extractTiktokTargetUsername(String var0) {
      if (var0 == null) {
         return "";
      } else {
         String var1 = var0.trim();
         if (var1.isEmpty()) {
            return "";
         } else {
            Matcher var2 = HANDLE_URL_PATTERN.matcher(var1);
            if (var2.find()) {
               return normalizeTiktokUsername(var2.group(1));
            } else {
               String var3 = var1;
               int var4 = var1.indexOf(47);
               if (var4 > 0 && !var1.startsWith("http://") && !var1.startsWith("https://") && !var1.startsWith("ws://") && !var1.startsWith("wss://")) {
                  var3 = var1.substring(0, var4);
               }

               return normalizeTiktokUsername(var3);
            }
         }
      }
   }

   public static String normalizeKeyInput(String var0) {
      return var0 == null ? "" : var0.trim().toUpperCase(Locale.ROOT);
   }

   public static boolean isKeyFormatValid(String var0) {
      String var1 = normalizeKeyInput(var0);
      return !var1.isEmpty() && KEY_FORMAT.matcher(var1).matches();
   }

   public static boolean validate(String var0, String var1) {
      String var2 = normalizeTiktokUsername(var0);
      if (var2.isEmpty()) {
         return false;
      } else {
         String var3 = normalizeKeyInput(var1);
         if (!var3.isEmpty() && KEY_FORMAT.matcher(var3).matches()) {
            String var4 = computeExpectedKey(var2);
            return var4.isEmpty() ? false : MessageDigest.isEqual(var4.getBytes(StandardCharsets.UTF_8), var3.getBytes(StandardCharsets.UTF_8));
         } else {
            return false;
         }
      }
   }

   public static boolean isValidForTiktok(String var0) {
      LZConfig var1 = ConfigManager.get();
      if (var1 == null) {
         return false;
      } else {
         String var2 = extractTiktokTargetUsername(var0);
         return var2.isEmpty() ? false : validate(var2, var1.zymuKey);
      }
   }

   public static boolean isValidForCurrentConfig() {
      LZConfig var0 = ConfigManager.get();
      return var0 == null ? false : validate(var0.streamTiktokUsername, var0.zymuKey);
   }

   public static String maskFull(String var0) {
      return var0 != null && !var0.trim().isEmpty() ? "\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022" : "";
   }

   private static String computeExpectedKey(String var0) {
      try {
         Mac var1 = Mac.getInstance("HmacSHA256");
         SecretKeySpec var2 = new SecretKeySpec("GANTI_DENGAN_RAHASIA_KAMU_2026".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
         var1.init(var2);
         byte[] var3 = var1.doFinal(var0.getBytes(StandardCharsets.UTF_8));
         char[] var4 = new char[16];

         for (int var5 = 0; var5 < 8; var5++) {
            int var6 = var3[var5] & 255;
            var4[var5 * 2] = HEX_UPPER[var6 >>> 4 & 15];
            var4[var5 * 2 + 1] = HEX_UPPER[var6 & 15];
         }

         StringBuilder var8 = new StringBuilder(24);
         var8.append("ZYMU-").append(var4, 0, 4).append('-').append(var4, 4, 4).append('-').append(var4, 8, 4).append('-').append(var4, 12, 4);
         return var8.toString();
      } catch (Exception var7) {
         return "";
      }
   }
}
