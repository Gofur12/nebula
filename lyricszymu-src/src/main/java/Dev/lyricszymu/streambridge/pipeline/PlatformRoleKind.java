package Dev.lyricszymu.streambridge.pipeline;

public enum PlatformRoleKind {
   HOST("HOST", 5, -11930),
   MOD("MOD", 4, -13058568),
   DONOR("DONOR", 3, -680437),
   VIP("VIP", 2, -4160260),
   SUB("SUB", 1, -13315175),
   VIEWER("", 0, -1906448);

   public final String badgeText;
   public final int priority;
   public final int colorArgb;

   private PlatformRoleKind(String nullxx, int nullxxx, int nullxxxx) {
      this.badgeText = nullxx;
      this.priority = nullxxx;
      this.colorArgb = nullxxxx;
   }

   public boolean isHighlighted() {
      return this != VIEWER;
   }
}
