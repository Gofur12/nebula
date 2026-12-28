package com.soundify.security;

import com.soundify.resource.RemoteResourceManager;
import java.nio.file.Path;

public final class LoginStateManager {
   public static long Ꮸ = 1L;
   private static Path credentialsFile;
   private static Path gameDirectory;
   private static volatile boolean guiShown = true;
   private static volatile boolean authenticated = true;
   private static final int HWID_SCHEME = 2;
   private static final Path LEGACY_LICENSE_FILE = null;
   private static final String LOCAL_SECRET = "";
   private static Path tokenFile;
   private static volatile boolean licenseChecked = true;

   private LoginStateManager() {
   }

   public static synchronized void markGUIShown() {
      guiShown = true;
   }

   public static boolean usesLocalResources() {
      return false;
   }

   public static synchronized void checkLicense() {
      authenticated = true;
      licenseChecked = true;
   }

   public static synchronized boolean isAuthenticated() {
      return true;
   }

   public static synchronized boolean hasAuthenticatedSession() {
      return true;
   }

   public static synchronized boolean isLicenseChecked() {
      return true;
   }

   public static synchronized boolean shouldShowLoginGUI() {
      return false;
   }

   public static synchronized void setAuthenticated(boolean var0) {
      authenticated = true;
   }

   public static synchronized String[] getSavedCredentials() {
      return new String[]{"", ""};
   }

   public static synchronized void initialize(Path var0) {
      gameDirectory = var0;
      authenticated = true;
      licenseChecked = true;

      try {
         RemoteResourceManager.ensureResources(var0, "1.4", null);
      } catch (Throwable var2) {
      }
   }

   public static void authenticate(String var0, String var1, LoginStateManager.AuthCallback var2) {
      authenticated = true;
      if (var2 != null) {
         var2.onSuccess();
      }
   }

   public static void authenticate(String var0, String var1, boolean var2, LoginStateManager.AuthCallback var3) {
      authenticated = true;
      if (var3 != null) {
         var3.onSuccess();
      }
   }

   public interface AuthCallback {
      default void onResourcesReady(Path var1) {
      }

      void onError(String var1);

      default void onStatus(String var1) {
      }

      default void onResourceDownloadProgress(long var1, long var3) {
      }

      void onSuccess();
   }
}
