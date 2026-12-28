package com.soundify.security;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import net.fabricmc.loader.api.FabricLoader;

public final class NetworkUtils {
   private static volatile boolean lastRequestUnreachable = false;
   private static volatile int preferredHost = 0;
   public static final String DEFAULT_WORKER_URL = "https://senggolbos.my.id";
   public static final String FALLBACK_WORKER_URL = "https://senggolbos.my.id";
   private static String serverBaseUrl = "https://senggolbos.my.id";

   public static void prewarm() {
   }

   public static void applyLoginScreenPatches() {
   }

   public static String filterUiText(String var0) {
      if (var0 == null) {
         return null;
      }

      if (!var0.contains("1 account") && !var0.contains("switch devices") && !var0.contains("HWID")) {
         String var1 = new String(new char[]{'/', 's', 'o', 'u', 'n', 'd', 'i', 'f', 'y'});
         String var2 = new String(new char[]{'S', 'o', 'u', 'n', 'd', 'i', 'f', 'y'});
         String var3 = new String(new char[]{'S', 'O', 'U', 'N', 'D', 'I', 'F', 'Y'});
         if (var0.equals(var1)) {
            return "/echonix";
         }

         if (var0.contains(var2)) {
            var0 = var0.replace(var2, "EchoniX");
         }

         if (var0.contains(var3)) {
            var0 = var0.replace(var3, "ECHONIX");
         }

         return var0;
      } else {
         return "Login with your EchoniX account";
      }
   }

   private static Path getConfigPath() {
      try {
         Path var0 = FabricLoader.getInstance().getConfigDir().resolve("echonix-config.json");
         if (Files.exists(var0)) {
            return var0;
         }
      } catch (Throwable var3) {
      }

      Path var4 = Paths.get("config", "echonix-config.json");
      if (Files.exists(var4)) {
         return var4;
      }

      try {
         return FabricLoader.getInstance().getConfigDir().resolve("echonix-config.json");
      } catch (Throwable var2) {
         return var4;
      }
   }

   private static void loadConfig() {
      try {
         Path var0 = getConfigPath();
         if (Files.exists(var0)) {
            String var1 = Files.readString(var0, StandardCharsets.UTF_8);
            int var2 = var1.indexOf("\"serverUrl\":");
            if (var2 != -1) {
               int var3 = var1.indexOf("\"", var2 + 12);
               int var4 = var1.indexOf("\"", var3 + 1);
               if (var3 != -1 && var4 != -1) {
                  String var5 = var1.substring(var3 + 1, var4).trim();
                  if (!var5.isEmpty() && !var5.contains("127.0.0.1") && !var5.contains("localhost") && !var5.contains("senggolbos.biz.id")) {
                     serverBaseUrl = var5;
                  } else {
                     serverBaseUrl = "https://senggolbos.my.id";
                  }

                  if (serverBaseUrl.endsWith("/")) {
                     serverBaseUrl = serverBaseUrl.substring(0, serverBaseUrl.length() - 1);
                  }
               }
            }
         } else {
            if (var0.getParent() != null) {
               Files.createDirectories(var0.getParent());
            }

            String var7 = "{\n  \"serverUrl\": \"https://senggolbos.my.id\",\n  \"note\": \"Backend Live\"\n}\n";
            Files.writeString(var0, var7, StandardCharsets.UTF_8);
            serverBaseUrl = "https://senggolbos.my.id";
         }
      } catch (Exception var6) {
         serverBaseUrl = "https://senggolbos.my.id";
      }
   }

   public static boolean lastRequestUnreachable() {
      return lastRequestUnreachable;
   }

   public static int preferredHost() {
      return preferredHost;
   }

   public static void preferHost(int var0) {
      preferredHost = var0;
   }

   public static String sendPostRequest(String var0, String var1) {
      if (var0 == null) {
         var0 = "";
      }

      if (!var0.startsWith("/")) {
         var0 = "/" + var0;
      }

      loadConfig();
      String var2 = serverBaseUrl + var0;
      String var3 = "https://senggolbos.my.id" + var0;
      String[] var4 = var2.equals(var3) ? new String[]{var2} : new String[]{var2, var3};

      for (int var5 = 0; var5 < var4.length; var5++) {
         String var6 = var4[var5];

         try {
            URL var7 = URI.create(var6).toURL();
            HttpURLConnection var8 = (HttpURLConnection)var7.openConnection();
            var8.setRequestMethod("POST");
            var8.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            var8.setRequestProperty("User-Agent", "EchoniX-Client/1.4");
            var8.setConnectTimeout(10000);
            var8.setReadTimeout(15000);
            var8.setDoOutput(true);
            byte[] var9 = var1.getBytes(StandardCharsets.UTF_8);

            try (OutputStream var10 = var8.getOutputStream()) {
               var10.write(var9, 0, var9.length);
            }

            int var22 = var8.getResponseCode();
            InputStream var11 = var22 >= 200 && var22 < 400 ? var8.getInputStream() : var8.getErrorStream();
            if (var11 != null) {
               lastRequestUnreachable = false;

               try (BufferedReader var12 = new BufferedReader(new InputStreamReader(var11, StandardCharsets.UTF_8))) {
                  StringBuilder var13 = new StringBuilder();

                  String var14;
                  while ((var14 = var12.readLine()) != null) {
                     var13.append(var14.trim());
                  }

                  return var13.toString();
               }
            }
         } catch (Exception var21) {
            if (var5 < var4.length - 1) {
               try {
                  Thread.sleep(400L);
               } catch (InterruptedException var16) {
               }
            }
         }
      }

      lastRequestUnreachable = true;
      return "{\"success\":false,\"message\":\"Tidak dapat terhubung ke auth server\"}";
   }

   private NetworkUtils() {
   }

   static {
      applyLoginScreenPatches();
      prewarm();
      loadConfig();
   }
}
