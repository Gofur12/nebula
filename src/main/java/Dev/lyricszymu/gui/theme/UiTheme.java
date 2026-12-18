package Dev.lyricszymu.gui.theme;

public enum UiTheme {
   OBSIDIAN_GOLD(
      "obsidian_gold",
      "Nebula Client",
      "Tema utama Nebula dengan nuansa ungu kosmik dan aksen violet",
      0xE8170F2D,
      0xF0080616,
      0xD9231742,
      0xE6321D5A,
      0xFFA855F7,
      0xFF7C3AED,
      0x806D4AA8,
      0xB08E7BFF,
      0xFFF4EEFF,
      0xFFA99BC7,
      0,
      0xB08E7BFF,
      false,
      false
   ),
   LIQUID_GLASS(
      "liquid_glass",
      "Liquid Glass",
      "Kaca bening iOS dengan specular rim, kilau cembung atas & efek Liquid Ripple",
      1845824278,
      1493370640,
      940053286,
      1376921158,
      -13058568,
      -4528387,
      -855638017,
      -2033665,
      -1,
      -1906448,
      -335544321,
      372817400,
      true,
      false
   ),
   MINIMALIST_LITE(
      "minimalist_lite",
      "Minimalist Lite",
      "Tampilan datar ultra-ringan tanpa gradasi atau animasi untuk performa FPS maksimal",
      -15657438,
      -15657438,
      -15196370,
      -14537923,
      -7035976,
      -10193781,
      858997077,
      -7035976,
      -920071,
      -10193781,
      0,
      0,
      false,
      true
   ),
   TERMINAL(
      "terminal",
      "Terminal",
      "Antarmuka konsol CRT futuristik bernuansa phosphor hijau & cyan tajam",
      -335345402,
      -234748669,
      -536473333,
      -351592940,
      -14483576,
      -14494738,
      1998782344,
      -14483576,
      -2490392,
      -10569595,
      -1440546936,
      1143144328,
      false,
      false
   );

   public final String id;
   public final String displayName;
   public final String description;
   public final int panelBg;
   public final int panelBgBottom;
   public final int cardBg;
   public final int cardBgHover;
   public final int accentPrimary;
   public final int accentSecondary;
   public final int borderNormal;
   public final int borderHover;
   public final int textPrimary;
   public final int textMuted;
   public final int specularRim;
   public final int glowColor;
   public final boolean supportsRipple;
   public final boolean isFlat;

   UiTheme(
      String nullxx,
      String nullxxx,
      String nullxxxx,
      int nullxxxxx,
      int nullxxxxxx,
      int nullxxxxxxx,
      int nullxxxxxxxx,
      int nullxxxxxxxxx,
      int nullxxxxxxxxxx,
      int nullxxxxxxxxxxx,
      int nullxxxxxxxxxxxx,
      int nullxxxxxxxxxxxxx,
      int nullxxxxxxxxxxxxxx,
      int nullxxxxxxxxxxxxxxx,
      int nullxxxxxxxxxxxxxxxx,
      boolean nullxxxxxxxxxxxxxxxxx,
      boolean nullxxxxxxxxxxxxxxxxxx
   ) {
      this.id = nullxx;
      this.displayName = nullxxx;
      this.description = nullxxxx;
      this.panelBg = nullxxxxx;
      this.panelBgBottom = nullxxxxxx;
      this.cardBg = nullxxxxxxx;
      this.cardBgHover = nullxxxxxxxx;
      this.accentPrimary = nullxxxxxxxxx;
      this.accentSecondary = nullxxxxxxxxxx;
      this.borderNormal = nullxxxxxxxxxxx;
      this.borderHover = nullxxxxxxxxxxxx;
      this.textPrimary = nullxxxxxxxxxxxxx;
      this.textMuted = nullxxxxxxxxxxxxxx;
      this.specularRim = nullxxxxxxxxxxxxxxx;
      this.glowColor = nullxxxxxxxxxxxxxxxx;
      this.supportsRipple = nullxxxxxxxxxxxxxxxxx;
      this.isFlat = nullxxxxxxxxxxxxxxxxxx;
   }

   public UiTheme next() {
      UiTheme[] var1 = values();
      return var1[(this.ordinal() + 1) % var1.length];
   }

   public static UiTheme fromId(String var0) {
      if (var0 != null) {
         for (UiTheme var4 : values()) {
            if (var4.id.equalsIgnoreCase(var0) || var4.name().equalsIgnoreCase(var0)) {
               return var4;
            }
         }
      }

      return OBSIDIAN_GOLD;
   }
}
