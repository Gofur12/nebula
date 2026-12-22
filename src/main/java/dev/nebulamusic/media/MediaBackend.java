package dev.nebulamusicmusic.media;

import dev.nebulamusicmusic.config.NebulaConfig.Source;

public interface MediaBackend {
   dev.nebulamusicmusic.media.Track poll(Source var1) throws Exception;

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
