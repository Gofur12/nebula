package dev.nebulamusicmusic.media;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.NebulaConfig.Source;
import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.PointerByReference;
import java.util.Locale;

public final class WinSmtcBackend implements dev.nebulamusicmusic.media.MediaBackend {
   private static final String MANAGER_CLASS = "Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager";
   private static final Memory IID_MANAGER_STATICS = dev.nebulamusicmusic.media.Com.guid("2050c4ee-11a0-57de-aed7-c97c70338245");
   private static final long FILETIME_EPOCH_DIFF_MS = 11644473600000L;
   private Pointer manager;
   private Pointer session;
   private boolean failed;
   private String status = "lyricszymu.status.searching";
   private int repeat = -1;

   @Override
   public boolean available() {
      return !this.failed;
   }

   private boolean ensureManager() {
      if (this.manager != null) {
         return true;
      }

      if (this.failed) {
         return false;
      }

      try {
         dev.nebulamusicmusic.media.Com.init();
         Pointer var1 = dev.nebulamusicmusic.media.Com.activationFactory(
            "Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager", IID_MANAGER_STATICS
         );
         if (var1 == null) {
            this.failed = true;
            return false;
         } else {
            Pointer var2 = dev.nebulamusicmusic.media.Com.outPtr(var1, 6);
            dev.nebulamusicmusic.media.Com.release(var1);
            this.manager = dev.nebulamusicmusic.media.Com.await(var2, 5000L);
            if (this.manager == null) {
               this.failed = true;
               return false;
            } else {
               return true;
            }
         }
      } catch (Throwable var3) {
         Nebula.LOG.warn("Windows media controls unavailable", var3);
         this.failed = true;
         return false;
      }
   }

   private static boolean isSpotify(String var0) {
      return var0.toLowerCase(Locale.ROOT).contains("spotify");
   }

   private static boolean isBrowser(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT);
      return var1.contains("chrome")
         || var1.contains("msedge")
         || var1.contains("edge")
         || var1.contains("firefox")
         || var1.contains("308046b0af4a39cb")
         || var1.contains("opera")
         || var1.contains("brave")
         || var1.contains("vivaldi")
         || var1.contains("yandex")
         || var1.contains("arc")
         || var1.contains("zen");
   }

   private static boolean isYtMusic(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT);
      return var1.contains("youtube-music")
         || var1.contains("youtubemusic")
         || var1.contains("youtube music")
         || var1.contains("ytmusic")
         || var1.contains("music.youtube");
   }

   private boolean matches(Source var1, String var2) {
      if (var1 == null) {
         return true;
      }

      return switch (var1) {
         case SPOTIFY -> isSpotify(var2);
         case YOUTUBE -> isBrowser(var2) || var2.toLowerCase(Locale.ROOT).contains("youtube") && !isYtMusic(var2);
         case YTMUSIC -> isYtMusic(var2) || isBrowser(var2);
         case SOUNDCLOUD -> isBrowser(var2);
         case ANY -> true;
         default -> throw new MatchException(null, null);
      };
   }

   @Override
   public dev.nebulamusicmusic.media.Track poll(Source var1) {
      if (!this.ensureManager()) {
         this.status = "lyricszymu.status.unsupported";
         return null;
      }

      Pointer var2 = null;
      int var3 = -1;
      String var4 = "";
      Pointer var5 = dev.nebulamusicmusic.media.Com.outPtr(this.manager, 7);
      if (var5 == null) {
         return null;
      }

      try {
         int var6 = dev.nebulamusicmusic.media.Com.outInt(var5, 7);

         for (int var7 = 0; var7 < var6; var7++) {
            PointerByReference var8 = new PointerByReference();
            if (dev.nebulamusicmusic.media.Com.call(var5, 6, var7, var8) >= 0 && var8.getValue() != null) {
               Pointer var9 = var8.getValue();
               String var10 = dev.nebulamusicmusic.media.Com.hstringProp(var9, 6);
               if (!this.matches(var1, var10)) {
                  dev.nebulamusicmusic.media.Com.release(var9);
               } else {
                  int var11 = playbackStatus(var9);
                  if (var2 != null && (var11 != 4 || var3 == 4)) {
                     dev.nebulamusicmusic.media.Com.release(var9);
                  } else {
                     dev.nebulamusicmusic.media.Com.release(var2);
                     var2 = var9;
                     var3 = var11;
                     var4 = var10;
                  }
               }
            }
         }
      } finally {
         dev.nebulamusicmusic.media.Com.release(var5);
      }

      dev.nebulamusicmusic.media.Com.release(this.session);
      this.session = var2;
      if (var2 == null) {
         this.status = var1 == Source.SPOTIFY ? "lyricszymu.status.open_spotify" : "lyricszymu.status.nothing";
         return null;
      }

      this.repeat = repeatOf(var2);
      Pointer var44 = dev.nebulamusicmusic.media.Com.await(dev.nebulamusicmusic.media.Com.outPtr(var2, 7), 1500L);
      if (var44 == null) {
         return null;
      }

      String var45;
      String var46;
      String var47;
      try {
         var45 = dev.nebulamusicmusic.media.Com.hstringProp(var44, 6);
         var46 = dev.nebulamusicmusic.media.Com.hstringProp(var44, 9);
         var47 = dev.nebulamusicmusic.media.Com.hstringProp(var44, 10);
         if (var46.isEmpty()) {
            var46 = dev.nebulamusicmusic.media.Com.hstringProp(var44, 8);
         }
      } finally {
         dev.nebulamusicmusic.media.Com.release(var44);
      }

      if (var45.isEmpty()) {
         this.status = "lyricszymu.status.nothing";
         return null;
      }

      long var48 = 0L;
      long var12 = 0L;
      long var14 = -1L;
      long var16 = -1L;
      Pointer var18 = dev.nebulamusicmusic.media.Com.outPtr(var2, 8);
      if (var18 != null) {
         try {
            long var19 = dev.nebulamusicmusic.media.Com.outLong(var18, 6);
            long var21 = dev.nebulamusicmusic.media.Com.outLong(var18, 7);
            long var23 = dev.nebulamusicmusic.media.Com.outLong(var18, 10);
            long var25 = dev.nebulamusicmusic.media.Com.outLong(var18, 11);
            if (var21 > 0L && var21 != Long.MIN_VALUE) {
               var48 = (var21 - Math.max(0L, var19)) / 10000L;
            }

            if (var23 != Long.MIN_VALUE) {
               var14 = var12 = var23 / 10000L;
            }

            if (var25 > 0L && var25 != Long.MIN_VALUE) {
               var16 = var25;
            }

            if (var3 == 4 && var25 > 0L && var25 != Long.MIN_VALUE) {
               long var27 = (System.currentTimeMillis() + 11644473600000L) * 10000L;
               long var29 = (var27 - var25) / 10000L;
               if (var29 > 0L && var29 < 21600000L) {
                  var12 += var29;
               }
            }
         } finally {
            dev.nebulamusicmusic.media.Com.release(var18);
         }
      }

      boolean var49 = var3 == 4;
      this.status = var49 ? "lyricszymu.status.playing" : "lyricszymu.status.paused";
      String var20 = isSpotify(var4) ? "Spotify" : (!isYtMusic(var4) && var1 != Source.YTMUSIC ? (isBrowser(var4) ? "Browser" : var4) : "YT Music");
      if (!isSpotify(var4)) {
         String[] var50 = dev.nebulamusicmusic.media.TitleCleaner.splitYoutube(var45, var46);
         var46 = var50[0];
         var45 = var50[1];
      }

      return new dev.nebulamusicmusic.media.Track(var45, var46, var47, var48, var12, var49, var20, var14, var16, System.nanoTime());
   }

   private static int playbackStatus(Pointer var0) {
      Pointer var1 = dev.nebulamusicmusic.media.Com.outPtr(var0, 9);
      if (var1 == null) {
         return -1;
      }

      try {
         return dev.nebulamusicmusic.media.Com.outInt(var1, 7);
      } finally {
         dev.nebulamusicmusic.media.Com.release(var1);
      }
   }

   private static int repeatOf(Pointer var0) {
      Pointer var1 = dev.nebulamusicmusic.media.Com.outPtr(var0, 9);
      if (var1 == null) {
         return -1;
      }

      try {
         Pointer var2 = dev.nebulamusicmusic.media.Com.outPtr(var1, 9);
         if (var2 == null) {
            return -1;
         }

         try {
            return dev.nebulamusicmusic.media.Com.outInt(var2, 6);
         } catch (Throwable var13) {
            return -1;
         } finally {
            dev.nebulamusicmusic.media.Com.release(var2);
         }
      } finally {
         dev.nebulamusicmusic.media.Com.release(var1);
      }
   }

   @Override
   public int repeatMode() {
      return this.repeat;
   }

   @Override
   public void setRepeat(int var1) {
      if (this.session != null) {
         try {
            dev.nebulamusicmusic.media.Com.awaitAction(dev.nebulamusicmusic.media.Com.outPtr(this.session, 21, var1));
         } catch (Throwable var3) {
         }
      }
   }

   @Override
   public byte[] cover() {
      if (this.session == null) {
         return null;
      }

      Pointer var1 = dev.nebulamusicmusic.media.Com.await(dev.nebulamusicmusic.media.Com.outPtr(this.session, 7), 1500L);
      if (var1 == null) {
         return null;
      }

      Pointer var2;
      try {
         var2 = dev.nebulamusicmusic.media.Com.outPtr(var1, 15);
      } finally {
         dev.nebulamusicmusic.media.Com.release(var1);
      }

      if (var2 == null) {
         return null;
      }

      Pointer var3;
      try {
         var3 = dev.nebulamusicmusic.media.Com.await(dev.nebulamusicmusic.media.Com.outPtr(var2, 6), 3000L);
      } finally {
         dev.nebulamusicmusic.media.Com.release(var2);
      }

      if (var3 == null) {
         return null;
      }

      try {
         return dev.nebulamusicmusic.media.Com.readRandomAccessStream(var3, 8388608);
      } catch (Throwable var19) {
         return null;
      } finally {
         dev.nebulamusicmusic.media.Com.release(var3);
      }
   }

   private void action(int var1) {
      if (this.session != null) {
         try {
            dev.nebulamusicmusic.media.Com.awaitAction(dev.nebulamusicmusic.media.Com.outPtr(this.session, var1));
         } catch (Throwable var3) {
         }
      }
   }

   @Override
   public void playPause() {
      this.action(20);
   }

   @Override
   public void next() {
      this.action(16);
   }

   @Override
   public void previous() {
      this.action(17);
   }

   @Override
   public void seek(long var1) {
      if (this.session != null) {
         try {
            dev.nebulamusicmusic.media.Com.awaitAction(dev.nebulamusicmusic.media.Com.outPtr(this.session, 24, Math.max(0L, var1) * 10000L));
         } catch (Throwable var4) {
         }
      }
   }

   @Override
   public String statusKey() {
      return this.status;
   }

   @Override
   public void close() {
      dev.nebulamusicmusic.media.Com.release(this.session);
      this.session = null;
      dev.nebulamusicmusic.media.Com.release(this.manager);
      this.manager = null;
   }
}
