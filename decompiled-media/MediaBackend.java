package Dev.lyricszymu.media;

import Dev.lyricszymu.config.LZConfig.Source;

public interface MediaBackend {
   Dev.lyricszymu.media.Track poll(Source var1) throws Exception;

   byte[] cover();

   void playPause();

   void next();

   void previous();

   default int repeatMode() {
      return -1;
   }

   default void setRepeat(int mode) {
   }

   default void seek(long ms) {
   }

   String statusKey();

   boolean available();

   void close();
}
