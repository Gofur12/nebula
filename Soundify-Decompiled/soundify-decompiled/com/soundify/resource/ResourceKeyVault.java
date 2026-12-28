package com.soundify.resource;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ResourceKeyVault {
   public static byte[] decryptPack(Path var0) throws IOException {
      return Files.readAllBytes(var0);
   }

   public static void forgetManifest(Path var0) {
   }

   public static ResourceKeyVault.Handshake newHandshake() throws IOException {
      return new ResourceKeyVault.Handshake();
   }

   public static JsonObject sanitizedManifest(JsonObject var0) {
      return var0;
   }

   public static void rememberManifest(Path var0, JsonObject var1, ResourceKeyVault.Handshake var2, String var3, String var4) {
   }

   private ResourceKeyVault() {
   }

   public static final class Handshake {
      public String publicKeyBase64(int var1) {
         return "WkVFRF9MT0NBTF9IQVRF";
      }

      public void wipe(int var1) {
      }
   }
}
