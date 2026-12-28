package com.soundify.resource;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import net.minecraft.class_1110;
import net.minecraft.class_1111;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3262;
import net.minecraft.class_3264;
import net.minecraft.class_3298;
import net.minecraft.class_5352;
import net.minecraft.class_5862;
import net.minecraft.class_7367;
import net.minecraft.class_7677;
import net.minecraft.class_9224;
import net.minecraft.class_1111.class_1112;
import net.minecraft.class_3262.class_7664;

public final class RemoteResourcePack {
   private static volatile RemoteResourcePack.CachedPack cachedPack;
   private static final class_3262 PACK_RESOURCES = new RemoteResourcePack.RemotePackResources();
   private static final String PACK_ID = "echonix-remote-resources";
   private static volatile Path packPath;
   private static volatile byte[] memoryPackBytes;
   private static volatile long memoryPackTime;
   private static final String INDEX_ENTRY = "soundify.idx";
   private static volatile Runnable packReadyHook;

   private static byte[] readAll(InputStream var0) throws IOException {
      ByteArrayOutputStream var2 = new ByteArrayOutputStream();
      byte[] var3 = new byte[8192];

      int var1;
      while ((var1 = var0.read(var3)) >= 0) {
         var2.write(var3, 0, var1);
      }

      return var2.toByteArray();
   }

   private static boolean getBoolean(JsonObject var0, String var1, boolean var2) {
      JsonElement var3 = var0.get(var1);
      return var3 == null ? var2 : var3.getAsBoolean();
   }

   private static RemoteResourcePack.CachedPack readPack(Path var0, long var1, byte[] var3) throws IOException {
      JsonObject var4 = null;
      HashMap var5 = new HashMap();
      ZipInputStream var6 = new ZipInputStream(new ByteArrayInputStream(var3));

      ZipEntry var7;
      try {
         while ((var7 = var6.getNextEntry()) != null) {
            if (!var7.isDirectory()) {
               byte[] var8 = readAll(var6);
               if ("soundify.idx".equals(var7.getName())) {
                  var4 = JsonParser.parseString(new String(var8, StandardCharsets.UTF_8)).getAsJsonObject();
               } else {
                  var5.put(var7.getName(), var8);
               }
            }
         }
      } catch (Throwable var11) {
         try {
            var6.close();
         } catch (Throwable var10) {
            var11.addSuppressed(var10);
         }

         throw var11;
      }

      var6.close();
      if (var4 == null) {
         throw new IOException("Remote resource dictionary is missing");
      }

      HashMap var12 = new HashMap();
      JsonObject var13 = var4.getAsJsonObject("entries");
      if (var13 != null) {
         for (Entry var9 : var13.entrySet()) {
            var12.put((String)var9.getKey(), ((JsonElement)var9.getValue()).getAsString());
         }
      }

      return new RemoteResourcePack.CachedPack(var0, var1, var4, var12, var5);
   }

   private RemoteResourcePack() {
   }

   private static Set<String> namespaces(RemoteResourcePack.CachedPack var0) {
      LinkedHashSet var1 = new LinkedHashSet();
      JsonObject var2 = var0.index.getAsJsonObject("soundsJson");
      if (var2 != null) {
         var2.entrySet().forEach(var1x -> var1.add((String)var1x.getKey()));
      }

      return var1;
   }

   public static void applyTo(Map<class_2960, class_3298> var0, BiConsumer<class_2960, class_1110> var1) {
      Path var2 = packPath;
      if (memoryPackBytes != null || var2 != null && Files.isRegularFile(var2)) {
         try {
            RemoteResourcePack.CachedPack var3 = openPack(var2);

            for (String var5 : namespaces(var3)) {
               applyNamespace(var3, var5, var0, var1);
            }
         } catch (Exception var6) {
         }
      }
   }

   private static RemoteResourcePack.CachedPack openPack(Path var0) throws IOException {
      long var1 = memoryPackBytes != null ? memoryPackTime : Files.getLastModifiedTime(var0).toMillis();
      RemoteResourcePack.CachedPack var3 = cachedPack;
      if (var3 != null && (memoryPackBytes != null || var3.path.equals(var0)) && var3.modified == var1) {
         return var3;
      }

      byte[] var4 = memoryPackBytes != null ? (byte[])memoryPackBytes.clone() : ResourceKeyVault.decryptPack(var0);

      try {
         RemoteResourcePack.CachedPack var5;
         cachedPack = var5 = readPack(var0, var1, var4);
         ResourceKeyVault.forgetManifest(var0);
         return var5;
      } finally {
         Arrays.fill(var4, (byte)0);
      }
   }

   private static void applyNamespace(
      RemoteResourcePack.CachedPack var0, String var1, Map<class_2960, class_3298> var2, BiConsumer<class_2960, class_1110> var3
   ) {
      JsonObject var4 = var0.index.getAsJsonObject("soundsJson");
      if (var4 != null && var4.has(var1)) {
         JsonObject var5 = var4.getAsJsonObject(var1);

         for (Entry var7 : var5.entrySet()) {
            JsonObject var8 = ((JsonElement)var7.getValue()).getAsJsonObject();
            JsonArray var9 = var8.getAsJsonArray("sounds");
            if (var9 != null && !var9.isEmpty()) {
               ArrayList var10 = new ArrayList();

               for (JsonElement var12 : var9) {
                  class_1111 var13 = parseSound(var0, var1, var12, var2);
                  if (var13 != null) {
                     var10.add(var13);
                  }
               }

               if (!var10.isEmpty()) {
                  var3.accept(class_2960.method_60655(var1, (String)var7.getKey()), new class_1110(var10, true, null));
               }
            }
         }
      }
   }

   private static float getFloat(JsonObject var0, String var1, float var2) {
      JsonElement var3 = var0.get(var1);
      return var3 == null ? var2 : var3.getAsFloat();
   }

   public static boolean isReady() {
      if (memoryPackBytes != null) {
         return true;
      }

      Path var0 = packPath;
      if (var0 != null && Files.isRegularFile(var0)) {
         try {
            openPack(var0);
            return true;
         } catch (Exception var2) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static class_2960 parseIdentifier(String var0, String var1) {
      int var2 = var1.indexOf(58);
      return var2 >= 0 ? class_2960.method_60655(var1.substring(0, var2), var1.substring(var2 + 1)) : class_2960.method_60655(var0, var1);
   }

   private static int getInt(JsonObject var0, String var1, int var2) {
      JsonElement var3 = var0.get(var1);
      return var3 == null ? var2 : var3.getAsInt();
   }

   private static class_1111 parseSound(RemoteResourcePack.CachedPack var0, String var1, JsonElement var2, Map<class_2960, class_3298> var3) {
      float var8 = 1.0F;
      float var9 = 1.0F;
      int var10 = 1;
      boolean var11 = false;
      boolean var12 = false;
      int var13 = 16;
      class_1112 var14 = class_1112.field_5474;
      String var7;
      if (var2.isJsonPrimitive()) {
         var7 = var2.getAsString();
      } else {
         JsonObject var6 = var2.getAsJsonObject();
         JsonElement var5 = var6.get("type");
         if (var5 != null && (var14 = class_1112.method_4773(var5.getAsString())) == null) {
            return null;
         }

         JsonElement var4 = var6.get("name");
         if (var4 == null) {
            return null;
         }

         var7 = var4.getAsString();
         var8 = getFloat(var6, "volume", var8);
         var9 = getFloat(var6, "pitch", var9);
         var10 = getInt(var6, "weight", var10);
         var11 = getBoolean(var6, "stream", var11);
         var12 = getBoolean(var6, "preload", var12);
         var13 = getInt(var6, "attenuation_distance", var13);
      }

      class_2960 var15 = parseIdentifier(var1, var7);
      if (var14 == class_1112.field_5473) {
         return new class_1111(var15, class_5862.method_33908(var8), class_5862.method_33908(var9), var10, class_1112.field_5473, var11, var12, var13);
      }

      String var16 = "assets/" + var15.method_12836() + "/sounds/" + var15.method_12832() + ".ogg";
      byte[] var17 = null;
      if (var0.dictionary != null && !var0.dictionary.isEmpty()) {
         String var18 = var0.dictionary.get(var16);
         if (var18 != null) {
            var17 = var0.entries.get(var18);
         }
      }

      if (var17 == null) {
         var17 = var0.entries.get(var16);
      }

      if (var17 == null) {
         return null;
      }

      byte[] var19 = var17;
      var3.put(class_1111.field_40575.method_45112(var15), new class_3298(PACK_RESOURCES, () -> new ByteArrayInputStream(var19)));
      return new class_1111(var15, class_5862.method_33908(var8), class_5862.method_33908(var9), var10, var14, var11, var12, var13);
   }

   public static void setPack(Path var0) {
      Path var1 = packPath;
      packPath = var0 == null ? null : var0.toAbsolutePath().normalize();
      if (memoryPackBytes == null) {
         cachedPack = null;
      }

      if (var1 != null && !var1.equals(packPath)) {
         ResourceKeyVault.forgetManifest(var1);
      }
   }

   public static void setPackReadyHook(Runnable var0) {
      packReadyHook = var0;
   }

   public static void setMemoryPack(byte[] var0) {
      memoryPackBytes = var0;
      memoryPackTime = System.currentTimeMillis();
      cachedPack = null;
      Runnable var1 = packReadyHook;
      if (var1 != null) {
         try {
            var1.run();
         } catch (Throwable var3) {
         }
      }
   }

   static {
      try (InputStream var0 = RemoteResourcePack.class.getResourceAsStream("/soundify-sounds.zip")) {
         if (var0 != null) {
            byte[] var1 = var0.readAllBytes();
            setMemoryPack(var1);
            System.out.println("===> [Soundify] Embedded local sound pack initialized (" + var1.length + " bytes)");
         }
      } catch (Throwable var5) {
         System.err.println("===> [Soundify] Error loading embedded pack in RemoteResourcePack: " + var5.getMessage());
      }
   }

   private static final class CachedPack {
      final Map<String, byte[]> entries;
      final JsonObject index;
      final Path path;
      final Map<String, String> dictionary;
      final long modified;

      CachedPack(Path var1, long var2, JsonObject var4, Map<String, String> var5, Map<String, byte[]> var6) {
         this.path = var1;
         this.modified = var2;
         this.index = var4;
         this.dictionary = var5;
         this.entries = var6;
      }
   }

   private static final class RemotePackResources implements class_3262 {
      private final class_9224 location = new class_9224(
         "echonix-remote-resources", class_2561.method_43470("EchoniX Remote Resources"), class_5352.field_25348, Optional.empty()
      );

      public void method_14408(class_3264 var1, String var2, String var3, class_7664 var4) {
      }

      public void close() {
      }

      public Set<String> method_14406(class_3264 var1) {
         return Set.of("minecraft", "soundify-reborn");
      }

      public class_7367<InputStream> method_14405(class_3264 var1, class_2960 var2) {
         return null;
      }

      public class_7367<InputStream> method_14410(String... var1) {
         return null;
      }

      public class_9224 method_56926() {
         return this.location;
      }

      public <T> T method_14407(class_7677<T> var1) {
         return null;
      }
   }
}
