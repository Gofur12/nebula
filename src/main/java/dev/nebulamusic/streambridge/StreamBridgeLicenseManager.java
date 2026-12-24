package dev.nebulamusicmusic.streambridge;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;

public final class StreamBridgeLicenseManager {
   private StreamBridgeLicenseManager() {
   }

   public static String normalizeKey(String var0) {
      return ZymuKeyValidator.normalizeKeyInput(var0);
   }

   public static boolean isValidKeyFormat(String var0) {
      return ZymuKeyValidator.isKeyFormatValid(var0);
   }

   public static StreamBridgeLicenseManager.LicenseResult activateKey(String var0) {
      NebulaConfig var1 = ConfigManager.get();
      String var2 = var1 != null ? var1.streamTiktokUsername : "";
      return activateKey(var2, var0);
   }

   public static StreamBridgeLicenseManager.LicenseResult activateKey(String var0, String var1) {
      String var2 = ZymuKeyValidator.normalizeTiktokUsername(var0);
      String var3 = ZymuKeyValidator.normalizeKeyInput(var1);
      NebulaConfig var4 = ConfigManager.get();
      if (var4 != null) {
         if (var0 != null) {
            var4.streamTiktokUsername = var0.trim();
            if (!var4.streamTiktokLocalMode) {
               var4.streamTiktokTarget = var4.streamTiktokUsername;
            }
         }

         var4.zymuKey = var3;
         var4.streamBridgeLicenseKey = "";
         var4.streamBridgeLicenseHash = "";
      }

      if (var2.isEmpty()) {
         if (var4 != null) {
            var4.streamBridgeActivated = false;
            ConfigManager.save();
         }

         Nebula.LOG.info("[LyricsZymu-License] Verification status: INVALID (missing TikTok username)");
         return new StreamBridgeLicenseManager.LicenseResult(false, "Isi Username TikTok terlebih dahulu", var3);
      } else if (var3.isEmpty()) {
         if (var4 != null) {
            var4.streamBridgeActivated = false;
            ConfigManager.save();
         }

         Nebula.LOG.info("[LyricsZymu-License] Verification status: INVALID (empty key)");
         return new StreamBridgeLicenseManager.LicenseResult(false, "Masukkan Zymu Key terlebih dahulu", "");
      } else if (!ZymuKeyValidator.isKeyFormatValid(var3)) {
         if (var4 != null) {
            var4.streamBridgeActivated = false;
            ConfigManager.save();
         }

         Nebula.LOG.info("[LyricsZymu-License] Verification status: INVALID");
         return new StreamBridgeLicenseManager.LicenseResult(false, "Format harus ZYMU-XXXX-XXXX-XXXX-XXXX", var3);
      } else {
         boolean var5 = var4 != null && var4.streamBridgeActivated;
         boolean var6 = ZymuKeyValidator.validate(var2, var3);
         if (var4 != null) {
            var4.streamBridgeActivated = var6;
            if (var6 && !var5) {
               var4.wingsEnabled = true;
            }

            ConfigManager.save();
         }

         Nebula.LOG.info("[LyricsZymu-License] Verification status: {}", var6 ? "VALID" : "INVALID");
         return !var6
            ? new StreamBridgeLicenseManager.LicenseResult(false, "Zymu Key tidak cocok untuk akun TikTok ini", var3)
            : new StreamBridgeLicenseManager.LicenseResult(true, "Zymu Key aktif untuk @" + var2, var3);
      }
   }

   public static boolean recalculateActivation() {
      NebulaConfig var0 = ConfigManager.get();
      if (var0 == null) {
         return false;
      }

      boolean var1 = ZymuKeyValidator.validate(var0.streamTiktokUsername, var0.zymuKey);
      var0.streamBridgeActivated = var1;
      var0.streamBridgeLicenseKey = "";
      var0.streamBridgeLicenseHash = "";
      return var1;
   }

   public static boolean isActivated() {
      NebulaConfig var0 = ConfigManager.get();
      if (var0 == null) {
         return false;
      }

      boolean var1 = ZymuKeyValidator.validate(var0.streamTiktokUsername, var0.zymuKey);
      var0.streamBridgeActivated = var1;
      return var1;
   }

   public static void deactivate() {
      NebulaConfig var0 = ConfigManager.get();
      if (var0 != null) {
         var0.streamBridgeActivated = false;
         var0.zymuKey = "";
         var0.streamBridgeLicenseKey = "";
         var0.streamBridgeLicenseHash = "";
         ConfigManager.save();
      }

      Nebula.LOG.info("[LyricsZymu-License] Verification status: INVALID (cleared)");
   }

   public static String maskedActiveKey() {
      return !isActivated() ? "" : "••••••••••••";
   }

   public static final class LicenseResult {
      public final boolean valid;
      public final String message;
      public final String normalizedKey;

      public LicenseResult(boolean var1, String var2, String var3) {
         this.valid = var1;
         this.message = var2 == null ? "" : var2;
         this.normalizedKey = var3 == null ? "" : var3;
      }
   }
}
