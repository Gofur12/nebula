package dev.nebulamusicmusic.streambridge;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.Nebula;

/**
 * Legacy compatibility shim. Nebula Stream Bridge no longer requires a legacy brand key.
 */
public final class StreamBridgeLicenseManager {
   private StreamBridgeLicenseManager() {
   }

   public static String normalizeKey(String value) {
      return "";
   }

   public static boolean isValidKeyFormat(String value) {
      return true;
   }

   public static LicenseResult activateKey(String value) {
      return activateKey("", value);
   }

   public static LicenseResult activateKey(String username, String ignoredKey) {
      NebulaConfig config = ConfigManager.get();
      if (config != null) {
         config.zymuKey = "";
         config.streamBridgeLicenseKey = "";
         config.streamBridgeLicenseHash = "";
         config.streamBridgeActivated = true;
         ConfigManager.save();
      }
      return new LicenseResult(true, "Nebula Stream siap digunakan", "");
   }

   public static boolean recalculateActivation() {
      NebulaConfig config = ConfigManager.get();
      if (config != null) {
         config.zymuKey = "";
         config.streamBridgeLicenseKey = "";
         config.streamBridgeLicenseHash = "";
         config.streamBridgeActivated = true;
      }
      return true;
   }

   public static boolean isActivated() {
      return true;
   }

   public static void deactivate() {
      NebulaConfig config = ConfigManager.get();
      if (config != null) {
         config.zymuKey = "";
         config.streamBridgeLicenseKey = "";
         config.streamBridgeLicenseHash = "";
         config.streamBridgeActivated = true;
         ConfigManager.save();
      }
      Nebula.LOG.info("[Nebula-Stream] Legacy key data cleared; no key required.");
   }

   public static String maskedActiveKey() {
      return "";
   }

   public static final class LicenseResult {
      public final boolean valid;
      public final String message;
      public final String normalizedKey;

      public LicenseResult(boolean valid, String message, String normalizedKey) {
         this.valid = valid;
         this.message = message == null ? "" : message;
         this.normalizedKey = normalizedKey == null ? "" : normalizedKey;
      }
   }
}
