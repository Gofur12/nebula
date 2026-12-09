package Dev.lyricszymu.streambridge.pipeline;

public enum StreamPlatform {
   YOUTUBE("YouTube", "YT", -50384),
   TIKTOK("TikTok", "TT", -14289682),
   SAWERIA("Saweria", "SW", -680437),
   SOCIABUZZ("SociaBuzz", "SB", -8996822),
   SYSTEM("System", "SYS", -13058568);

   public final String displayName;
   public final String shortTag;
   public final int accentColor;

   private StreamPlatform(String nullxx, String nullxxx, int nullxxxx) {
      this.displayName = nullxx;
      this.shortTag = nullxxx;
      this.accentColor = nullxxxx;
   }
}
