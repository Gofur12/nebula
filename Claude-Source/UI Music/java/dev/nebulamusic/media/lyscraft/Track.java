package dev.nebulamusicmusic.media.lyscraft;

/* Lyscraft 3.2.1 by Dittefly (MIT License). */

public record Track(String id, String title, String channel, int durationSec) {
   public String url() {
      return "https://www.youtube.com/watch?v=" + this.id;
   }

   public String artist() {
      return this.channel == null ? "" : this.channel.replaceAll("(?i)\\s*-\\s*topic$", "").replaceAll("(?i)vevo$", "").trim();
   }

   public String thumbUrl() {
      return "https://i.ytimg.com/vi/" + this.id + "/mqdefault.jpg";
   }

   public String durationText() {
      return this.durationSec <= 0 ? "--:--" : String.format("%d:%02d", this.durationSec / 60, this.durationSec % 60);
   }
}
