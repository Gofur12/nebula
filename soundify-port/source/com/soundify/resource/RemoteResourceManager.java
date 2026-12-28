package com.soundify.resource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

public final class RemoteResourceManager {
   public static Path ensureResources(Path var0, String var1, String var2) throws IOException {
      return ensureResources(var0, var1, var2, null);
   }

   public static Path ensureResources(Path var0, String var1, String var2, RemoteResourceManager.DownloadProgressCallback var3) throws IOException {
      if (RemoteResourcePack.isReady()) {
         if (var3 != null) {
            var3.onProgress(100L, 100L);
         }

         return null;
      } else {
         try (InputStream var4 = RemoteResourcePack.class.getResourceAsStream("/soundify-sounds.zip")) {
            if (var4 != null) {
               byte[] var5 = var4.readAllBytes();
               RemoteResourcePack.setMemoryPack(var5);
               if (var3 != null) {
                  var3.onProgress(var5.length, var5.length);
               }

               System.out.println("===> [Soundify] Embedded local sound pack loaded into RAM (" + var5.length + " bytes)");
               return null;
            }
         } catch (Throwable var9) {
            System.err.println("===> [Soundify] Error loading embedded sound pack: " + var9.getMessage());
         }

         return null;
      }
   }

   private RemoteResourceManager() {
   }

   public interface DownloadProgressCallback {
      void onProgress(long var1, long var3);
   }
}
