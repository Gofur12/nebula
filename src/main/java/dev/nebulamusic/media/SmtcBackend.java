package dev.nebulamusicmusic.media;

import dev.nebulamusicmusic.config.NebulaConfig.Source;
import java.util.Locale;

public final class SmtcBackend implements dev.nebulamusicmusic.media.MediaBackend {
   private static final boolean IS_WINDOWS = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
   private dev.nebulamusicmusic.media.MediaBackend active;
   private dev.nebulamusicmusic.media.WinSmtcBackend win;
   private dev.nebulamusicmusic.media.MobileBridgeBackend mobile;

   private dev.nebulamusicmusic.media.MediaBackend delegate() {
      if (IS_WINDOWS) {
         if (this.win == null) {
            this.win = new dev.nebulamusicmusic.media.WinSmtcBackend();
         }

         if (this.win.available()) {
            this.active = this.win;
            return this.win;
         }
      }

      if (this.mobile == null) {
         this.mobile = new dev.nebulamusicmusic.media.MobileBridgeBackend();
      }

      this.active = this.mobile;
      return this.mobile;
   }

   @Override
   public boolean available() {
      return this.delegate().available();
   }

   @Override
   public dev.nebulamusicmusic.media.Track poll(Source var1) throws Exception {
      dev.nebulamusicmusic.media.MediaBackend var2 = this.delegate();
      dev.nebulamusicmusic.media.Track var3 = var2.poll(var1);
      if (IS_WINDOWS && var2 == this.win && !this.win.available()) {
         if (this.mobile == null) {
            this.mobile = new dev.nebulamusicmusic.media.MobileBridgeBackend();
         }

         this.active = this.mobile;
         return this.mobile.poll(var1);
      } else {
         return var3;
      }
   }

   @Override
   public byte[] cover() {
      return this.delegate().cover();
   }

   @Override
   public void playPause() {
      this.delegate().playPause();
   }

   @Override
   public void next() {
      this.delegate().next();
   }

   @Override
   public void previous() {
      this.delegate().previous();
   }

   @Override
   public int repeatMode() {
      return this.delegate().repeatMode();
   }

   @Override
   public void setRepeat(int var1) {
      this.delegate().setRepeat(var1);
   }

   @Override
   public void seek(long var1) {
      this.delegate().seek(var1);
   }

   @Override
   public String statusKey() {
      return this.active != null ? this.active.statusKey() : this.delegate().statusKey();
   }

   @Override
   public void close() {
      if (this.win != null) {
         this.win.close();
      }

      if (this.mobile != null) {
         this.mobile.close();
      }
   }
}
