package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.Keys;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.lyrics.Lyrics;
import dev.nebulamusicmusic.media.AppVolume;
import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.NativeMusicHub;
import dev.nebulamusicmusic.media.NebulaDownloader;
import dev.nebulamusicmusic.media.PlaylistManager;
import dev.nebulamusicmusic.media.Track;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.render.Hud;
import dev.nebulamusicmusic.render.Themes;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

/**
 * Pemutar musik: rel menu di kiri, konten di tengah, dok kontrol di bawah.
 * Semua tombol didaftarkan saat digambar, jadi posisi klik selalu sama dengan tampilannya.
 */
public class PlayerScreen extends class_437 {
   private static final int LYRICS = 0;
   private static final int PLAYLIST = 1;
   private static final int YTMUSIC = 2;
   private static final int LOCAL = 3;
   private static final int QUEUE = 4;
   private static final int LIBRARY = 5;
   private static final int[] NAV_ORDER = {YTMUSIC, PLAYLIST, LOCAL, LIBRARY, QUEUE, LYRICS};
   private static final String[] NAV_LABEL = {"Lirik", "Playlist YT", "Cari Lagu", "Musik HP", "Antrean", "Koleksiku"};
   private static final String[] NAV_ICON = {"lyrics", "music", "source", "download", "display", "saved"};
   private static final float HEADER = 26.0F;
   private static final float DOCK = 52.0F;
   private static final float ROW = 27.0F;

   private interface Press {
      void at(double x, double y);
   }

   private record Hit(float x, float y, float w, float h, boolean drag, Press press) {
      boolean has(double mx, double my) {
         return mx >= x && my >= y && mx < x + w && my < y + h;
      }
   }

   private final class_437 parent;
   private final boolean blur;
   private final List<Hit> hits = new ArrayList<>();
   private final float[] rowHover = new float[64];
   private int tab;
   private float openT;
   private boolean closing;
   private float pageT;
   private float navY = -1.0F;
   private float playPop;
   private float alpha;
   private double mx;
   private double my;

   private float scroll;
   private float scrollShown;
   private float scrollMax;
   private float sideScroll;
   private float sideMax;
   private float sideRight;

   private String query = "";
   private boolean typingSearch;
   private String newName = "";
   private boolean typingName;
   private NativeAudioPlayer.NativeTrack picking;
   private String confirmDelete = "";

   private Hit dragging;
   private Hit pressed;
   private double pressX;
   private double pressY;
   private float pressScroll;
   private boolean moved;
   private float seekFrac = -1.0F;
   private long seekSentAt;
   private boolean seekDrag;

   private Lyrics shownLyrics;
   private float lyricScroll;
   private double lyricTouched = -10.0;
   private float lyricManual;

   public PlayerScreen() {
      this(null, false, -1);
   }

   public PlayerScreen(class_437 parent, boolean blur) {
      this(parent, blur, -1);
   }

   public PlayerScreen(class_437 parent, boolean blur, int tab) {
      super(class_2561.method_43471("nebula.player.title"));
      this.parent = parent;
      this.blur = blur;
      int start = tab >= 0 ? Math.min(LIBRARY, tab) : NativeAudioPlayer.get().isActive() ? LYRICS : YTMUSIC;
      this.open(start);
   }

   public static void openTab(class_437 parent, int tab) {
      class_310.method_1551().method_1507(new PlayerScreen(parent, false, tab));
   }

   private NativeMusicHub.Channel channel() {
      return this.tab == PLAYLIST ? NativeMusicHub.Channel.PLAYLIST
         : this.tab == LOCAL ? NativeMusicHub.Channel.LOCAL : NativeMusicHub.Channel.YTMUSIC;
   }

   private boolean searchable() {
      return this.tab == PLAYLIST || this.tab == YTMUSIC || this.tab == LOCAL;
   }

   private void open(int next) {
      this.tab = next;
      this.pageT = 0.0F;
      this.scroll = 0.0F;
      this.scrollShown = 0.0F;
      this.sideScroll = 0.0F;
      this.typingSearch = false;
      this.typingName = false;
      this.picking = null;
      this.confirmDelete = "";
      if (this.searchable()) {
         this.query = NativeMusicHub.lastQuery(this.channel());
         if (this.query.contains("list=")) {
            this.query = "";
         }

         NativeMusicHub.ensureInitial(this.channel(), null);
         if (next != LOCAL) {
            NebulaDownloader.warmIndexAsync();
         }
      }
   }

   public void method_25426() {
      UiSounds.play(UiSounds.OPEN, 0.9F);
   }

   public boolean method_25421() {
      return false;
   }

   public boolean method_25422() {
      return false;
   }

   public void method_25420(class_332 g, int mouseX, int mouseY, float delta) {
      if (ThemeRenderer.usesClientSkin()) {
         if (this.field_22787 == null || this.field_22787.field_1687 == null) {
            super.method_25420(g, mouseX, mouseY, delta);
         }
      } else if (this.blur && !Gfx.isUltraPerf()) {
         this.method_57734(g);
      }
   }

   // ------------------------------------------------------------------ gambar

   private int tone(int color) {
      return Col.alpha(color, this.alpha);
   }

   private int text() {
      return this.tone(ThemeRenderer.getTextPrimary());
   }

   private int muted() {
      return this.tone(ThemeRenderer.getTextMuted());
   }

   private int accent() {
      return this.tone(ThemeRenderer.getAccent());
   }

   private boolean over(float x, float y, float w, float h) {
      return Ui.inside(this.mx, this.my, x, y, w, h);
   }

   private void hit(float x, float y, float w, float h, Runnable action) {
      this.hits.add(new Hit(x, y, w, h, false, (px, py) -> action.run()));
   }

   private void slider(float x, float y, float w, float h, Press press) {
      this.hits.add(new Hit(x, y, w, h, true, press));
   }

   private void label(class_332 g, String s, boolean bold, float x, float y, float size, float maxW, int color) {
      String font = bold ? Ui.FB : Ui.F;
      Gfx.text(g, Gfx.ellipsize(s == null ? "" : s, font, size, Math.max(8.0F, maxW)), font, x, y, size, color);
   }

   private float chip(class_332 g, String s, float x, float y, float h, boolean active, Runnable action) {
      float w = Gfx.textWidth(s, Ui.FB, 6.0F) + 14.0F;
      boolean hover = this.over(x, y, w, h);
      int fill = active ? ThemeRenderer.getAccent() : hover ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg();
      Gfx.round(g, x, y, w, h, h / 2.0F, this.tone(fill));
      Gfx.textCentered(g, s, Ui.FB, x + w / 2.0F, y + (h - 6.0F) / 2.0F, 6.0F, active ? this.tone(0xFFFFFFFF) : this.text());
      this.hit(x, y, w, h, () -> {
         UiSounds.play(UiSounds.CLICK, 1.1F);
         action.run();
      });
      return w;
   }

   private void iconButton(class_332 g, String icon, float cx, float cy, float r, boolean lit, Runnable action) {
      boolean hover = this.over(cx - r, cy - r, r * 2.0F, r * 2.0F);
      float size = r * (hover ? 1.08F : 1.0F);
      if (hover) {
         Gfx.circle(g, cx, cy, size, this.tone(ThemeRenderer.getSurfaceHoverBg()));
      }

      Icons.draw(g, icon, cx, cy, size * 1.15F, lit ? this.accent() : this.text());
      this.hit(cx - r, cy - r, r * 2.0F, r * 2.0F, () -> {
         UiSounds.play(UiSounds.CLICK, 1.15F);
         action.run();
      });
   }

   public void method_25394(class_332 g, int mouseX, int mouseY, float delta) {
      ThemeRenderer.syncClientPalette();
      Anim.frame();
      this.openT = Anim.approach(this.openT, this.closing ? 0.0F : 1.0F, this.closing ? 16.0F : 9.0F);
      if (this.closing && this.openT < 0.02F) {
         if (this.field_22787 != null) {
            this.field_22787.method_1507(this.parent);
         }

         return;
      }

      this.alpha = Anim.easeOutCubic(this.openT);
      this.pageT = Anim.approach(this.pageT, 1.0F, 11.0F);
      this.playPop = Anim.approach(this.playPop, 0.0F, 8.0F);
      this.mx = mouseX;
      this.my = mouseY;
      this.hits.clear();
      HubThumbCache.beginFrame();
      if (!ThemeRenderer.drawClientBackdrop(g, this.field_22789, this.field_22790)) {
         Themes.Theme theme = Themes.current();
         Gfx.gradientV(g, 0.0F, 0.0F, this.field_22789, this.field_22790,
            Col.alpha(Col.withAlpha(Col.darken(theme.skyTop(), 0.3F), 224), this.alpha), Col.alpha(0xF0060510, this.alpha));
      }

      float pw = Math.min(640.0F, this.field_22789 - 14.0F);
      float ph = Math.min(372.0F, this.field_22790 - 10.0F);
      float px = (this.field_22789 - pw) / 2.0F;
      float py = (this.field_22790 - ph) / 2.0F + (1.0F - this.alpha) * 22.0F;
      ThemeRenderer.drawClientWindow(g, px, py, pw, ph, ThemeRenderer.radius(16.0F, 3.5F), this.alpha);

      this.drawHeader(g, px, py, pw);
      float rail = pw < 380.0F ? 34.0F : 84.0F;
      float top = py + HEADER + 2.0F;
      float bottom = py + ph - DOCK - 6.0F;
      this.drawRail(g, px + 6.0F, top, rail, bottom - top);

      float cx = px + rail + 12.0F;
      float cw = pw - rail - 18.0F;
      ThemeRenderer.drawGlassContainer(g, cx, top, cw, bottom - top, ThemeRenderer.radius(12.0F, 3.0F), this.alpha);
      // Halaman baru meluncur dari kanan sambil memudar masuk.
      float base = this.alpha;
      float ease = Anim.easeOutCubic(this.pageT);
      this.alpha = base * ease;
      float slide = (1.0F - ease) * 18.0F;
      g.method_44379((int)cx, (int)top, (int)Math.ceil(cx + cw), (int)Math.ceil(bottom));
      try {
         float x = cx + 8.0F + slide;
         float w = cw - 16.0F;
         if (this.tab == LYRICS) {
            this.drawLyrics(g, x, top + 4.0F, w, bottom - top - 8.0F);
         } else if (this.tab == LIBRARY) {
            this.drawLibrary(g, x, top + 6.0F, w, bottom - 4.0F);
         } else if (this.tab == QUEUE) {
            this.drawQueue(g, x, top + 6.0F, w, bottom - 4.0F);
         } else {
            this.drawBrowse(g, x, top + 6.0F, w, bottom - 4.0F);
         }
      } finally {
         g.method_44380();
         this.alpha = base;
      }

      this.drawDock(g, px + 6.0F, py + ph - DOCK - 2.0F, pw - 12.0F);
      if (this.picking != null) {
         this.drawPicker(g, cx, top, cw, bottom - top);
      }
   }

   private void drawHeader(class_332 g, float px, float py, float pw) {
      Icons.draw(g, "music", px + 16.0F, py + 14.0F, 11.0F, this.accent());
      this.label(g, "Nebula Music", true, px + 26.0F, py + 9.5F, 8.6F, 90.0F, this.text());
      float right = px + pw - 16.0F;
      this.iconButton(g, "close", right, py + 14.0F, 8.0F, false, this::method_25419);
      String theme = ThemeRenderer.getTheme().displayName;
      float tw = Gfx.textWidth(theme, Ui.FB, 6.0F) + 14.0F;
      float chipX = right - 14.0F - tw;
      this.chip(g, theme, chipX, py + 7.0F, 14.0F, false, () -> {
         ConfigManager.get().uiTheme = ThemeRenderer.getTheme().next();
         ThemeRenderer.syncReGlassCache();
         ConfigManager.save();
      });

      if (!this.searchable()) {
         return;
      }

      float x = px + 122.0F;
      float w = chipX - x - 6.0F;
      if (w < 70.0F) {
         x = px + 26.0F;
         w = chipX - x - 6.0F;
         Gfx.round(g, x - 4.0F, py + 5.0F, 100.0F, 18.0F, 9.0F, this.tone(ThemeRenderer.getSurfaceBg()));
      }

      Gfx.round(g, x, py + 5.0F, w, 18.0F, 9.0F, this.tone(ThemeRenderer.getInputBg()));
      Gfx.roundOutline(g, x, py + 5.0F, w, 18.0F, 9.0F, this.typingSearch ? 1.0F : 0.5F,
         this.typingSearch ? this.accent() : this.tone(ThemeRenderer.getBorder()));
      String hint = this.tab == PLAYLIST ? "Cari playlist / tempel link..." : this.tab == LOCAL ? "Saring lagu HP..." : "Cari lagu atau artis...";
      String shown = this.query.isEmpty() && !this.typingSearch ? hint : this.query + this.caret(this.typingSearch);
      this.label(g, shown, false, x + 9.0F, py + 10.6F, 6.8F, w - 58.0F, this.query.isEmpty() ? this.muted() : this.text());
      float fx = x;
      float fw = w;
      this.hit(x, py + 5.0F, w, 18.0F, () -> this.typingSearch = true);
      this.iconButton(g, "paste", fx + fw - 34.0F, py + 14.0F, 7.5F, false, () -> {
         String clip = class_310.method_1551().field_1774.method_1460();
         if (clip != null) {
            this.query = clip.replaceAll("[\\r\\n]", "").trim();
            this.search();
         }
      });
      float goW = 20.0F;
      Gfx.round(g, fx + fw - goW - 2.0F, py + 7.0F, goW, 14.0F, 7.0F, this.accent());
      Gfx.textCentered(g, "Cari", Ui.FB, fx + fw - goW / 2.0F - 2.0F, py + 11.0F, 5.6F, this.tone(0xFFFFFFFF));
      this.hit(fx + fw - goW - 2.0F, py + 5.0F, goW + 2.0F, 18.0F, this::search);
   }

   private String caret(boolean on) {
      return on && System.currentTimeMillis() / 450L % 2L == 0L ? "|" : "";
   }

   private void search() {
      this.typingSearch = false;
      this.scroll = 0.0F;
      this.pageT = 0.0F;
      UiSounds.play(UiSounds.TAB, 1.1F);
      NativeMusicHub.search(this.channel(), this.query, null);
   }

   private void drawRail(class_332 g, float x, float y, float w, float h) {
      float step = Math.min(27.0F, h / NAV_ORDER.length);
      int selected = 0;
      for (int i = 0; i < NAV_ORDER.length; i++) {
         if (NAV_ORDER[i] == this.tab) {
            selected = i;
         }
      }

      float target = y + selected * step;
      this.navY = this.navY < 0.0F ? target : Anim.approach(this.navY, target, 16.0F);
      Gfx.round(g, x, this.navY + 1.0F, w, step - 2.0F, 8.0F, this.tone(Col.withAlpha(ThemeRenderer.getAccent(), 70)));
      Gfx.round(g, x, this.navY + 5.0F, 2.5F, step - 10.0F, 1.2F, this.accent());
      boolean wide = w > 40.0F;
      for (int i = 0; i < NAV_ORDER.length; i++) {
         int id = NAV_ORDER[i];
         float iy = y + i * step;
         boolean active = id == this.tab;
         if (!active && this.over(x, iy, w, step)) {
            Gfx.round(g, x, iy + 1.0F, w, step - 2.0F, 8.0F, this.tone(ThemeRenderer.getSurfaceHoverBg()));
         }

         float ix = wide ? x + 14.0F : x + w / 2.0F;
         Icons.draw(g, NAV_ICON[id], ix, iy + step / 2.0F, 10.0F, active ? this.accent() : this.muted());
         if (wide) {
            this.label(g, NAV_LABEL[id], active, x + 24.0F, iy + step / 2.0F - 3.2F, 6.4F, w - 27.0F, active ? this.text() : this.muted());
         }

         this.hit(x, iy, w, step, () -> {
            if (this.tab != id) {
               UiSounds.play(UiSounds.TAB, 1.1F);
               this.open(id);
            }
         });
      }
   }

   /** Area gulir bersama; mengembalikan posisi y baris pertama. */
   private float scrollArea(int count, float rowH, float top, float bottom) {
      this.scrollMax = Math.max(0.0F, count * rowH - (bottom - top));
      this.scroll = Math.max(0.0F, Math.min(this.scrollMax, this.scroll));
      this.scrollShown = Anim.approach(this.scrollShown, this.scroll, 18.0F);
      return top - this.scrollShown;
   }

   private void scrollBar(class_332 g, float x, float top, float bottom, float rowsHeight) {
      if (this.scrollMax <= 1.0F) {
         return;
      }

      float h = bottom - top;
      float thumb = Math.max(14.0F, h * h / rowsHeight);
      Gfx.round(g, x, top + (h - thumb) * (this.scrollShown / this.scrollMax), 2.0F, thumb, 1.0F, this.tone(Col.withAlpha(ThemeRenderer.getAccent(), 170)));
   }

   /** Satu baris lagu dengan tombol aksi di kanan. */
   private void songRow(class_332 g, int slot, float x, float y, float w, float top, float bottom, String cover, String title, String sub,
                        String right, boolean playing, Runnable tap, String[] icons, Runnable[] actions) {
      boolean hover = this.over(x, Math.max(y, top), w, Math.min(y + ROW - 2.0F, bottom) - Math.max(y, top));
      int s = slot & 63;
      this.rowHover[s] = Anim.approach(this.rowHover[s], hover ? 1.0F : 0.0F, 16.0F);
      float lift = this.rowHover[s];
      int base = playing ? Col.withAlpha(ThemeRenderer.getAccent(), 55) : ThemeRenderer.getSurfaceBg();
      Gfx.round(g, x, y, w, ROW - 2.0F, 7.0F, this.tone(Col.lerp(base, ThemeRenderer.getSurfaceHoverBg(), lift)));
      float art = ROW - 8.0F;
      float ax = x + 3.0F + lift * 2.0F;
      if (cover == null || cover.isEmpty() || !HubThumbCache.drawOrRequest(g, cover, ax, y + 3.0F, art, this.alpha)) {
         Gfx.round(g, ax, y + 3.0F, art, art, 4.0F, this.tone(ThemeRenderer.getSurfaceAltBg()));
         Icons.draw(g, "music", ax + art / 2.0F, y + 3.0F + art / 2.0F, art * 0.55F, this.muted());
      }

      float tx = ax + art + 6.0F;
      float buttons = icons.length * 17.0F;
      float space = x + w - tx - buttons - 40.0F;
      this.label(g, title, true, tx, y + 4.6F, 7.0F, space, playing ? this.accent() : this.text());
      this.label(g, sub, false, tx, y + 14.0F, 5.8F, space, this.muted());
      float endX = x + w - buttons - 4.0F;
      if (playing && MediaManager.get().isPlaying()) {
         double t = Anim.seconds();
         for (int i = 0; i < 4; i++) {
            float bar = 3.0F + (float)(Math.abs(Math.sin(t * (5.0 + i) + i)) * 8.0);
            Gfx.round(g, endX - 22.0F + i * 4.0F, y + 18.0F - bar, 2.5F, bar, 1.0F, this.accent());
         }
      } else {
         Gfx.text(g, right, Ui.F, endX - Gfx.textWidth(right, Ui.F, 5.8F) - 4.0F, y + 9.6F, 5.8F, this.muted());
      }

      if (y + ROW > top && y < bottom) {
         float hy = Math.max(y, top);
         float hh = Math.min(y + ROW - 2.0F, bottom) - hy;
         this.hit(x, hy, w - buttons - 2.0F, hh, tap);
         for (int i = 0; i < icons.length; i++) {
            float bx = x + w - buttons + i * 17.0F;
            boolean over = this.over(bx, hy, 16.0F, hh);
            if (over) {
               Gfx.circle(g, bx + 8.0F, y + 12.5F, 8.0F, this.tone(ThemeRenderer.getSurfaceAltBg()));
            }

            Icons.draw(g, icons[i], bx + 8.0F, y + 12.5F, 9.0F, over ? this.accent() : this.muted());
            Runnable action = actions[i];
            this.hit(bx, hy, 17.0F, hh, () -> {
               UiSounds.play(UiSounds.CLICK, 1.15F);
               action.run();
            });
         }
      }
   }

   private static String time(long ms) {
      return ms > 0L ? Gfx.formatTime(ms) : "";
   }

   private boolean isCurrent(String title) {
      NativeAudioPlayer.NativeTrack now = NativeAudioPlayer.get().activeTrack();
      return NativeAudioPlayer.get().isActive() && now != null && now.title.equals(title);
   }

   private void drawBrowse(class_332 g, float x, float y, float w, float bottom) {
      NativeMusicHub.Channel channel = this.channel();
      List<NativeAudioPlayer.NativeTrack> tracks = NativeMusicHub.tracks(channel);
      float cx = x;
      if (this.tab == PLAYLIST) {
         cx += this.chip(g, "Simpan ke Koleksiku", cx, y, 13.0F, false, NativeMusicHub::saveOpenPlaylist) + 5.0F;
      } else if (this.tab == LOCAL) {
         cx += this.chip(g, "Pindai ulang", cx, y, 13.0F, false, () -> NativeMusicHub.search(channel, "", null)) + 5.0F;
      } else {
         cx += this.chip(g, "Top hits", cx, y, 13.0F, false, () -> {
            this.query = "";
            this.search();
         }) + 5.0F;
      }

      this.label(g, NativeMusicHub.status(), false, cx, y + 3.6F, 5.8F, x + w - cx, this.muted());
      float top = y + 17.0F;
      if (NativeMusicHub.loading() && tracks.isEmpty()) {
         for (int i = 0; i < 6; i++) {
            float pulse = 0.35F + 0.3F * (float)Math.sin(Anim.seconds() * 4.0 - i * 0.6);
            Gfx.round(g, x, top + i * ROW, w, ROW - 2.0F, 7.0F, Col.alpha(ThemeRenderer.getSurfaceHoverBg(), this.alpha * pulse));
         }

         return;
      }

      boolean more = channel != NativeMusicHub.Channel.LOCAL && NativeMusicHub.hasMore(channel);
      int count = tracks.size() + (more ? 1 : 0);
      float first = this.scrollArea(count, ROW, top, bottom);
      g.method_44379((int)x - 1, (int)top, (int)Math.ceil(x + w + 1.0F), (int)Math.ceil(bottom));
      try {
         for (int i = 0; i < tracks.size(); i++) {
            float ry = first + i * ROW;
            if (ry + ROW < top || ry > bottom) {
               continue;
            }

            NativeAudioPlayer.NativeTrack t = tracks.get(i);
            boolean list = NativeMusicHub.isPlaylist(t);
            String[] icons = list ? new String[0] : channel == NativeMusicHub.Channel.LOCAL
               ? new String[]{"saved", "display"} : new String[]{"saved", "display", "download"};
            Runnable[] actions = list ? new Runnable[0] : channel == NativeMusicHub.Channel.LOCAL
               ? new Runnable[]{() -> this.picking = t, () -> NativeAudioPlayer.get().enqueue(t)}
               : new Runnable[]{() -> this.picking = t, () -> NativeAudioPlayer.get().enqueue(t), () -> NebulaDownloader.download(t)};
            this.songRow(g, i, x, ry, w - 4.0F, top, bottom, t.coverUrl, t.title, list ? "Playlist · ketuk untuk membuka" : t.artist,
               time(t.durationMs), !list && this.isCurrent(t.title), () -> {
                  UiSounds.play(UiSounds.SONG, 1.0F);
                  if (list) {
                     this.scroll = 0.0F;
                     this.pageT = 0.0F;
                  }

                  NativeMusicHub.play(t, channel);
               }, icons, actions);
         }

         float ry = first + tracks.size() * ROW;
         if (more && ry < bottom) {
            boolean busy = NativeMusicHub.loadingMore(channel);
            this.chip(g, busy ? "Memuat..." : "Muat lebih banyak", x + w / 2.0F - 36.0F, ry + 5.0F, 15.0F, false, () -> {
               if (!busy) {
                  NativeMusicHub.loadMore(channel, null);
               }
            });
         }
      } finally {
         g.method_44380();
      }

      this.scrollBar(g, x + w - 1.0F, top, bottom, count * ROW);
   }

   private void drawQueue(class_332 g, float x, float y, float w, float bottom) {
      NativeAudioPlayer player = NativeAudioPlayer.get();
      List<NativeAudioPlayer.NativeTrack> queue = player.queue();
      this.label(g, queue.size() + " lagu di antrean", true, x, y + 3.0F, 7.0F, w - 80.0F, this.text());
      this.chip(g, "Kosongkan", x + w - 56.0F, y, 13.0F, false, player::clearQueue);
      float top = y + 17.0F;
      if (queue.isEmpty()) {
         Gfx.textCentered(g, "Antrean masih kosong", Ui.F, x + w / 2.0F, (top + bottom) / 2.0F, 7.0F, this.muted());
         return;
      }

      float first = this.scrollArea(queue.size(), ROW, top, bottom);
      g.method_44379((int)x - 1, (int)top, (int)Math.ceil(x + w + 1.0F), (int)Math.ceil(bottom));
      try {
         for (int i = 0; i < queue.size(); i++) {
            float ry = first + i * ROW;
            if (ry + ROW < top || ry > bottom) {
               continue;
            }

            int index = i;
            NativeAudioPlayer.NativeTrack t = queue.get(i);
            this.songRow(g, i, x, ry, w - 4.0F, top, bottom, t.coverUrl, t.title, t.artist, time(t.durationMs),
               player.isActive() && i == player.queueIndex(), () -> player.playQueueIndex(index),
               new String[]{"trash"}, new Runnable[]{() -> player.removeQueueIndex(index)});
         }
      } finally {
         g.method_44380();
      }

      this.scrollBar(g, x + w - 1.0F, top, bottom, queue.size() * ROW);
   }

   private void drawLibrary(class_332 g, float x, float y, float w, float bottom) {
      PlaylistManager manager = PlaylistManager.get();
      List<PlaylistManager.Playlist> lists = manager.playlists();
      PlaylistManager.Playlist selected = manager.selectedPlaylist();
      float side = Math.min(120.0F, w * 0.34F);
      this.sideRight = x + side;
      Gfx.round(g, x, y, side - 20.0F, 16.0F, 8.0F, this.tone(ThemeRenderer.getInputBg()));
      this.label(g, this.newName.isEmpty() && !this.typingName ? "Nama baru..." : this.newName + this.caret(this.typingName),
         false, x + 6.0F, y + 5.0F, 6.0F, side - 32.0F, this.newName.isEmpty() ? this.muted() : this.text());
      this.hit(x, y, side - 20.0F, 16.0F, () -> this.typingName = true);
      Gfx.circle(g, x + side - 9.0F, y + 8.0F, 8.0F, this.accent());
      Gfx.textCentered(g, "+", Ui.FB, x + side - 9.0F, y + 4.0F, 9.0F, this.tone(0xFFFFFFFF));
      this.hit(x + side - 17.0F, y, 16.0F, 16.0F, this::createPlaylist);

      float listTop = y + 20.0F;
      this.sideMax = Math.max(0.0F, lists.size() * 19.0F - (bottom - listTop));
      this.sideScroll = Math.max(0.0F, Math.min(this.sideMax, this.sideScroll));
      g.method_44379((int)x - 1, (int)listTop, (int)Math.ceil(x + side), (int)Math.ceil(bottom));
      try {
         for (int i = 0; i < lists.size(); i++) {
            PlaylistManager.Playlist list = lists.get(i);
            float ry = listTop + i * 19.0F - this.sideScroll;
            if (ry + 19.0F < listTop || ry > bottom) {
               continue;
            }

            boolean on = selected != null && selected.id.equals(list.id);
            Gfx.round(g, x, ry, side - 2.0F, 17.0F, 6.0F, this.tone(on ? Col.withAlpha(ThemeRenderer.getAccent(), 80)
               : this.over(x, ry, side, 17.0F) ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()));
            this.label(g, list.name + "  " + list.tracks.size(), on, x + 6.0F, ry + 5.4F, 6.2F, side - 12.0F, this.text());
            float hy = Math.max(ry, listTop);
            this.hit(x, hy, side - 2.0F, Math.min(ry + 17.0F, bottom) - hy, () -> {
               manager.selectPlaylist(list.id);
               this.scroll = 0.0F;
               this.confirmDelete = "";
               UiSounds.play(UiSounds.CLICK, 1.1F);
            });
         }
      } finally {
         g.method_44380();
      }

      float rx = x + side + 6.0F;
      float rw = w - side - 6.0F;
      if (selected == null) {
         Gfx.textCentered(g, "Buat playlist dulu", Ui.F, rx + rw / 2.0F, (y + bottom) / 2.0F, 7.0F, this.muted());
         return;
      }

      float cx = rx + this.chip(g, "Putar semua", rx, y, 14.0F, true, () -> {
         if (!selected.tracks.isEmpty()) {
            manager.playPlaylist(selected.id, 0);
         }
      }) + 5.0F;
      cx += this.chip(g, "+ Lagu ini", cx, y, 14.0F, false, () -> manager.addCurrentTrack(selected.id)) + 5.0F;
      boolean sure = selected.id.equals(this.confirmDelete);
      this.chip(g, sure ? "Yakin hapus?" : "Hapus", cx, y, 14.0F, sure, () -> {
         if (sure) {
            manager.deletePlaylist(selected.id);
            this.confirmDelete = "";
         } else {
            this.confirmDelete = selected.id;
         }
      });

      float top = y + 19.0F;
      List<PlaylistManager.PlaylistTrack> tracks = selected.tracks;
      if (tracks.isEmpty()) {
         Gfx.textCentered(g, "Belum ada lagu", Ui.F, rx + rw / 2.0F, (top + bottom) / 2.0F, 7.0F, this.muted());
         return;
      }

      float first = this.scrollArea(tracks.size(), ROW, top, bottom);
      g.method_44379((int)rx - 1, (int)top, (int)Math.ceil(rx + rw + 1.0F), (int)Math.ceil(bottom));
      try {
         for (int i = 0; i < tracks.size(); i++) {
            float ry = first + i * ROW;
            if (ry + ROW < top || ry > bottom) {
               continue;
            }

            int index = i;
            PlaylistManager.PlaylistTrack t = tracks.get(i);
            this.songRow(g, i, rx, ry, rw - 4.0F, top, bottom, t.coverUrl, t.title, t.artist, time(t.durationMs),
               this.isCurrent(t.title), () -> manager.playPlaylist(selected.id, index),
               new String[]{"trash"}, new Runnable[]{() -> manager.removeTrack(selected.id, index)});
         }
      } finally {
         g.method_44380();
      }

      this.scrollBar(g, rx + rw - 1.0F, top, bottom, tracks.size() * ROW);
   }

   private void createPlaylist() {
      PlaylistManager.Playlist made = PlaylistManager.get().createPlaylist(this.newName);
      if (this.picking != null && made != null) {
         PlaylistManager.get().addTrack(made.id, this.picking);
         this.picking = null;
      }

      this.newName = "";
      this.typingName = false;
      UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
   }

   private void drawPicker(class_332 g, float x, float y, float w, float h) {
      this.hits.clear();
      Gfx.round(g, x, y, w, h, 12.0F, this.tone(0xC0000000));
      this.hit(0.0F, 0.0F, this.field_22789, this.field_22790, () -> this.picking = null);
      List<PlaylistManager.Playlist> lists = PlaylistManager.get().playlists();
      int shown = Math.min(lists.size(), Math.max(1, (int)((h - 50.0F) / 18.0F)));
      float bw = Math.min(180.0F, w - 20.0F);
      float bh = 40.0F + shown * 18.0F;
      float bx = x + (w - bw) / 2.0F;
      float by = y + (h - bh) / 2.0F;
      Gfx.round(g, bx, by, bw, bh, 10.0F, this.tone(Col.withAlpha(ThemeRenderer.getSurfaceAltBg(), 255)));
      this.hit(bx, by, bw, bh, () -> { });
      this.label(g, "Tambahkan ke playlist", true, bx + 9.0F, by + 8.0F, 7.0F, bw - 18.0F, this.text());
      for (int i = 0; i < shown; i++) {
         PlaylistManager.Playlist list = lists.get(i);
         float ry = by + 20.0F + i * 18.0F;
         Gfx.round(g, bx + 6.0F, ry, bw - 12.0F, 16.0F, 6.0F,
            this.tone(this.over(bx + 6.0F, ry, bw - 12.0F, 16.0F) ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()));
         this.label(g, list.name, false, bx + 12.0F, ry + 5.0F, 6.2F, bw - 24.0F, this.text());
         this.hit(bx + 6.0F, ry, bw - 12.0F, 16.0F, () -> {
            PlaylistManager.get().addTrack(list.id, this.picking);
            this.picking = null;
            UiSounds.play(UiSounds.TOGGLE_ON, 1.15F);
         });
      }

      this.chip(g, "+ Playlist baru", bx + 6.0F, by + bh - 18.0F, 14.0F, true, this::createPlaylist);
   }

   private void drawLyrics(class_332 g, float x, float y, float w, float h) {
      MediaManager media = MediaManager.get();
      Track track = media.track();
      Lyrics lyrics = media.lyrics();
      float art = Math.min(h - 44.0F, w * 0.34F);
      if (art > 40.0F) {
         float ax = x + 4.0F;
         float ay = y + (h - art) / 2.0F - 8.0F;
         float pulse = media.isPlaying() ? Hud.beat : 0.0F;
         if (!Gfx.isUltraPerf()) {
            Gfx.glow(g, ax, ay, art, art, 12.0F, 8.0F, Col.alpha(ThemeRenderer.getAccent(), this.alpha * (0.2F + 0.3F * pulse)));
         }

         if (CoverArt.ready()) {
            CoverArt.draw(g, ax, ay, art, this.alpha);
         } else {
            Gfx.round(g, ax, ay, art, art, 12.0F, this.tone(ThemeRenderer.getSurfaceAltBg()));
            Icons.draw(g, "music", ax + art / 2.0F, ay + art / 2.0F, art * 0.4F, this.muted());
         }

         // Koreksi waktu lirik.
         float sy = ay + art + 6.0F;
         float sx = ax;
         sx += this.chip(g, "-0.5s", sx, sy, 12.0F, false, () -> media.adjustSongLyricOffsetMs(-500)) + 3.0F;
         sx += this.chip(g, String.format(Locale.ROOT, "%+.1f", media.songLyricOffsetMs() / 1000.0), sx, sy, 12.0F, false,
            media::resetSongLyricOffsetMs) + 3.0F;
         this.chip(g, "+0.5s", sx, sy, 12.0F, false, () -> media.adjustSongLyricOffsetMs(500));
         x += art + 14.0F;
         w -= art + 14.0F;
      }

      if (lyrics == null || lyrics.lines.isEmpty()) {
         String status = track == null ? Ui.tr("nebula.hero.preview_idle")
            : media.lyricsState() == MediaManager.LyricsState.SEARCHING ? Ui.tr("nebula.lyrics.searching") : Ui.tr("nebula.lyrics.not_found");
         Gfx.textCentered(g, status, Ui.FB, x + w / 2.0F, y + h / 2.0F - 4.0F, 8.0F, this.muted());
         return;
      }

      if (lyrics != this.shownLyrics) {
         this.shownLyrics = lyrics;
         this.lyricScroll = 0.0F;
         this.lyricTouched = -10.0;
      }

      long now = !media.isPlaybackReady() && !media.hasPlaybackStarted() ? -1L : media.position();
      int active = lyrics.indexOfLastStartedBefore(now);
      float size = Math.max(7.0F, Math.min(10.0F, w / 26.0F));
      List<List<String>> wrapped = new ArrayList<>();
      float[] tops = new float[lyrics.lines.size() + 1];
      for (int i = 0; i < lyrics.lines.size(); i++) {
         List<String> rows = wrap(Lyrics.show(lyrics.lines.get(i).text), size, w - 8.0F);
         wrapped.add(rows);
         tops[i + 1] = tops[i] + rows.size() * (size + 3.0F) + 6.0F;
      }

      boolean manual = Anim.seconds() - this.lyricTouched < 3.0;
      float target = manual ? this.lyricManual : active >= 0 && active < wrapped.size() ? tops[active] - h * 0.36F : -h * 0.2F;
      this.lyricScroll = Anim.approach(this.lyricScroll, target, 9.0F);
      g.method_44379((int)x, (int)y, (int)Math.ceil(x + w), (int)Math.ceil(y + h));
      try {
         for (int i = 0; i < wrapped.size(); i++) {
            float ly = y + tops[i] - this.lyricScroll;
            float lh = tops[i + 1] - tops[i];
            if (ly + lh < y || ly > y + h) {
               continue;
            }

            Lyrics.Line line = lyrics.lines.get(i);
            boolean current = i == active;
            // Memudar di tepi atas dan bawah.
            float edge = Math.max(0.15F, Math.min(1.0F, Math.min(ly + lh - y, y + h - ly) / 30.0F));
            int color = Col.alpha(current ? ThemeRenderer.getTextPrimary() : ThemeRenderer.getTextMuted(), this.alpha * edge * (current ? 1.0F : 0.7F));
            float sweep = !current || line.end <= line.start ? 0.0F
               : Math.max(0.0F, Math.min(1.0F, (now - line.start) / (float)(line.end - line.start)));
            List<String> rows = wrapped.get(i);
            for (int r = 0; r < rows.size(); r++) {
               float ty = ly + r * (size + 3.0F);
               String row = rows.get(r);
               Gfx.text(g, row, current ? Ui.FB : Ui.F, x + 4.0F, ty, size, color);
               float part = sweep * rows.size() - r;
               if (current && part > 0.0F) {
                  float rw = Gfx.textWidth(row, Ui.FB, size) * Math.min(1.0F, part);
                  g.method_44379((int)x, (int)ty - 2, (int)(x + 4.0F + rw), (int)(ty + size + 4.0F));
                  Gfx.text(g, row, Ui.FB, x + 4.0F, ty, size, Col.alpha(ThemeRenderer.getAccent(), this.alpha * edge));
                  g.method_44380();
               }
            }

            float hy = Math.max(ly, y);
            this.hit(x, hy, w, Math.min(ly + lh, y + h) - hy, () -> {
               media.seek(Math.max(0L, line.start));
               this.lyricTouched = -10.0;
            });
         }
      } finally {
         g.method_44380();
      }
   }

   private static List<String> wrap(String text, float size, float width) {
      List<String> rows = new ArrayList<>();
      String rest = text == null ? "" : text.trim();
      while (Gfx.textWidth(rest, Ui.FB, size) > width && rest.length() > 1) {
         int cut = rest.length() - 1;
         while (cut > 1 && Gfx.textWidth(rest.substring(0, cut), Ui.FB, size) > width) {
            cut--;
         }

         int space = rest.lastIndexOf(' ', cut);
         if (space > 0) {
            cut = space;
         }

         rows.add(rest.substring(0, cut).trim());
         rest = rest.substring(cut).trim();
      }

      rows.add(rest.isEmpty() ? "♪" : rest);
      return rows;
   }

   private void drawDock(class_332 g, float x, float y, float w) {
      MediaManager media = MediaManager.get();
      NativeAudioPlayer player = NativeAudioPlayer.get();
      Track track = media.track();
      ThemeRenderer.drawGlassContainer(g, x, y, w, DOCK, ThemeRenderer.radius(14.0F, 3.0F), this.alpha);

      float art = DOCK - 14.0F;
      float infoW = Math.max(art, Math.min(160.0F, w * 0.28F));
      if (CoverArt.ready()) {
         CoverArt.draw(g, x + 7.0F, y + 7.0F, art, this.alpha);
      } else {
         Gfx.round(g, x + 7.0F, y + 7.0F, art, art, 7.0F, this.tone(ThemeRenderer.getSurfaceAltBg()));
         Icons.draw(g, "music", x + 7.0F + art / 2.0F, y + 7.0F + art / 2.0F, art * 0.5F, this.muted());
      }

      String title = track == null ? Ui.tr("nebula.hero.nothing_title") : track.title;
      String sub = !NativeMusicHub.lastFailure().isEmpty() ? NativeMusicHub.lastFailure()
         : media.isBuffering() ? "Memuat audio..." : track == null ? "Pilih lagu untuk mulai" : track.artist;
      this.label(g, title, true, x + art + 12.0F, y + 15.0F, 7.4F, infoW - art - 8.0F, this.text());
      this.label(g, sub, false, x + art + 12.0F, y + 29.0F, 6.0F, infoW - art - 8.0F, this.muted());
      this.hit(x, y, infoW, DOCK, () -> {
         if (this.tab != LYRICS) {
            this.open(LYRICS);
         }
      });

      float volW = w >= 400.0F ? 78.0F : 20.0F;
      float left = x + infoW + 8.0F;
      float right = x + w - volW - 8.0F;
      float mid = (left + right) / 2.0F;
      float cy = y + 18.0F;
      float gap = Math.min(27.0F, (right - left) / 5.0F);
      this.shuffleButton(g, mid - gap * 2.0F, cy, player);
      this.iconButton(g, "prev", mid - gap, cy, 9.0F, false, media::previous);
      float r = 12.0F * (1.0F - this.playPop * 0.18F) * (this.over(mid - 12.0F, cy - 12.0F, 24.0F, 24.0F) ? 1.08F : 1.0F);
      if (media.isPlaying() && !Gfx.isUltraPerf()) {
         float beat = (float)(Anim.seconds() % 1.4 / 1.4);
         Gfx.roundOutline(g, mid - r - beat * 5.0F, cy - r - beat * 5.0F, (r + beat * 5.0F) * 2.0F, (r + beat * 5.0F) * 2.0F,
            r + beat * 5.0F, 0.8F, Col.alpha(ThemeRenderer.getAccent(), this.alpha * (1.0F - beat) * 0.7F));
      }

      Gfx.circle(g, mid, cy, r, this.accent());
      Icons.draw(g, media.isPlaying() ? "pause" : "play", mid + (media.isPlaying() ? 0.0F : 1.0F), cy, r, this.tone(0xFFFFFFFF));
      this.hit(mid - 12.0F, cy - 12.0F, 24.0F, 24.0F, () -> {
         this.playPop = 1.0F;
         UiSounds.play(UiSounds.CLICK, 1.0F);
         media.playPause();
      });
      this.iconButton(g, "next", mid + gap, cy, 9.0F, false, media::next);
      int repeat = media.repeat();
      this.iconButton(g, repeat == 1 ? "repeat_one" : "repeat", mid + gap * 2.0F, cy, 8.0F, repeat != 0, media::cycleRepeat);

      long length = track == null ? 0L : track.durationMs;
      long position = Math.max(0L, media.positionRaw());
      float frac = length > 0L ? Math.max(0.0F, Math.min(1.0F, position / (float)length)) : 0.0F;
      boolean seeking = this.seekDrag;
      if (seeking || this.seekFrac >= 0.0F && System.currentTimeMillis() - this.seekSentAt < 900L) {
         frac = this.seekFrac;
      }

      float barX = left + 26.0F;
      float barW = Math.max(20.0F, right - left - 52.0F);
      float barY = y + DOCK - 9.0F;
      this.bar(g, barX, barY, barW, frac, this.over(barX, barY - 6.0F, barW, 12.0F) || seeking);
      String now = Gfx.formatTime((long)(frac * length));
      Gfx.text(g, now, Ui.F, barX - Gfx.textWidth(now, Ui.F, 5.6F) - 5.0F, barY - 3.0F, 5.6F, this.muted());
      Gfx.text(g, length > 0L ? Gfx.formatTime(length) : "--:--", Ui.F, barX + barW + 5.0F, barY - 3.0F, 5.6F, this.muted());
      if (length > 0L) {
         this.slider(barX - 3.0F, barY - 7.0F, barW + 6.0F, 14.0F,
            (px, py) -> {
               this.seekDrag = true;
               this.seekFrac = (float)Math.max(0.0, Math.min(1.0, (px - barX) / barW));
            });
      }

      float volume = AppVolume.get();
      float vx = x + w - volW;
      this.iconButton(g, volume == 0.0F || AppVolume.muted() ? "mute" : "volume", vx + 6.0F, y + DOCK / 2.0F, 8.0F, false, AppVolume::toggleMute);
      if (volW > 40.0F && volume >= 0.0F) {
         float sx = vx + 19.0F;
         float sw = volW - 28.0F;
         this.bar(g, sx, y + DOCK / 2.0F, sw, volume, this.over(sx, y + DOCK / 2.0F - 7.0F, sw, 14.0F));
         this.slider(sx - 3.0F, y + DOCK / 2.0F - 8.0F, sw + 6.0F, 16.0F,
            (px, py) -> AppVolume.set((float)Math.max(0.0, Math.min(1.0, (px - sx) / sw))));
      }
   }

   /** Ikon acak digambar sendiri karena tidak ada teksturnya. */
   private void shuffleButton(class_332 g, float cx, float cy, NativeAudioPlayer player) {
      if (this.over(cx - 8.0F, cy - 8.0F, 16.0F, 16.0F)) {
         Gfx.circle(g, cx, cy, 8.0F, this.tone(ThemeRenderer.getSurfaceHoverBg()));
      }

      int color = player.shuffle() ? this.accent() : this.text();
      for (int side = -1; side <= 1; side += 2) {
         Gfx.line(g, cx - 5.0F, cy + side * 3.0F, cx - 2.5F, cy + side * 3.0F, 1.1F, color);
         Gfx.line(g, cx - 2.5F, cy + side * 3.0F, cx + 2.0F, cy - side * 3.0F, 1.1F, color);
         Gfx.line(g, cx + 2.0F, cy - side * 3.0F, cx + 5.0F, cy - side * 3.0F, 1.1F, color);
         Gfx.line(g, cx + 5.0F, cy - side * 3.0F, cx + 3.0F, cy - side * 3.0F - 2.0F, 1.1F, color);
         Gfx.line(g, cx + 5.0F, cy - side * 3.0F, cx + 3.0F, cy - side * 3.0F + 2.0F, 1.1F, color);
      }

      this.hit(cx - 8.0F, cy - 8.0F, 16.0F, 16.0F, () -> {
         UiSounds.play(UiSounds.CLICK, 1.15F);
         player.toggleShuffle();
      });
   }

   private void bar(class_332 g, float x, float y, float w, float frac, boolean hot) {
      float h = hot ? 4.0F : 2.8F;
      Gfx.round(g, x, y - h / 2.0F, w, h, h / 2.0F, this.tone(ThemeRenderer.getTrackBg()));
      if (frac > 0.0F) {
         Gfx.round(g, x, y - h / 2.0F, Math.max(h, w * frac), h, h / 2.0F, this.accent());
      }

      Gfx.circle(g, x + w * frac, y, hot ? 4.2F : 2.8F, this.tone(0xFFFFFFFF));
   }

   // ------------------------------------------------------------------ input

   public boolean method_25402(class_11909 click, boolean doubled) {
      double x = click.comp_4798();
      double y = click.comp_4799();
      this.typingSearch = false;
      this.typingName = false;
      this.pressed = null;
      this.dragging = null;
      this.moved = false;
      this.pressX = x;
      this.pressY = y;
      this.pressScroll = this.tab == LYRICS ? this.lyricScroll : x < this.sideRight && this.tab == LIBRARY ? this.sideScroll : this.scroll;
      for (int i = this.hits.size() - 1; i >= 0; i--) {
         Hit hit = this.hits.get(i);
         if (hit.has(x, y)) {
            if (hit.drag) {
               this.dragging = hit;
               hit.press.at(x, y);
            } else {
               this.pressed = hit;
            }

            break;
         }
      }

      return true;
   }

   public boolean method_25403(class_11909 click, double dx, double dy) {
      double x = click.comp_4798();
      double y = click.comp_4799();
      if (this.dragging != null) {
         this.dragging.press.at(x, y);
         return true;
      }

      if (Math.hypot(x - this.pressX, y - this.pressY) > 5.0) {
         this.moved = true;
      }

      if (this.moved) {
         float next = this.pressScroll - (float)(y - this.pressY);
         if (this.tab == LYRICS) {
            this.lyricManual = next;
            this.lyricTouched = Anim.seconds();
         } else if (this.tab == LIBRARY && this.pressX < this.sideRight) {
            this.sideScroll = Math.max(0.0F, Math.min(this.sideMax, next));
         } else {
            this.scroll = Math.max(0.0F, Math.min(this.scrollMax, next));
         }
      }

      return true;
   }

   public boolean method_25406(class_11909 click) {
      if (this.dragging != null) {
         // Seek baru dikirim saat jari dilepas.
         Track track = MediaManager.get().track();
         if (this.seekDrag && this.seekFrac >= 0.0F && track != null && track.durationMs > 0L) {
            MediaManager.get().seek((long)(this.seekFrac * track.durationMs));
            this.seekSentAt = System.currentTimeMillis();
         }

         this.dragging = null;
         this.seekDrag = false;
         return true;
      }

      Hit hit = this.pressed;
      this.pressed = null;
      if (hit != null && !this.moved && hit.has(click.comp_4798(), click.comp_4799())) {
         hit.press.at(click.comp_4798(), click.comp_4799());
      }

      return true;
   }

   public boolean method_25401(double x, double y, double horizontal, double vertical) {
      if (this.tab == LYRICS) {
         this.lyricManual = this.lyricScroll - (float)vertical * 30.0F;
         this.lyricTouched = Anim.seconds();
      } else if (this.tab == LIBRARY && x < this.sideRight) {
         this.sideScroll = Math.max(0.0F, Math.min(this.sideMax, this.sideScroll - (float)vertical * 24.0F));
      } else {
         this.scroll = Math.max(0.0F, Math.min(this.scrollMax, this.scroll - (float)vertical * 30.0F));
      }

      return true;
   }

   public boolean method_25400(class_11905 input) {
      if (!this.typingSearch && !this.typingName) {
         return super.method_25400(input);
      }

      String s = input.method_74226();
      if (!s.isEmpty() && !Character.isISOControl(s.charAt(0))) {
         if (this.typingSearch && this.query.length() < 200) {
            this.query += s;
         } else if (this.typingName && this.newName.length() < 40) {
            this.newName += s;
         }
      }

      return true;
   }

   public boolean method_25404(class_11908 input) {
      int key = input.comp_4795();
      if (this.typingSearch || this.typingName) {
         boolean ctrl = (input.comp_4797() & 10) != 0;
         String value = this.typingSearch ? this.query : this.newName;
         if (key == 257 || key == 335) {
            if (this.typingSearch) {
               this.search();
            } else {
               this.createPlaylist();
            }

            return true;
         }

         if (key == 256) {
            this.typingSearch = false;
            this.typingName = false;
            return true;
         }

         if (key == 259) {
            value = ctrl || value.isEmpty() ? "" : value.substring(0, value.length() - 1);
         } else if (ctrl && key == 86) {
            String clip = class_310.method_1551().field_1774.method_1460();
            if (clip != null) {
               value = value + clip.replaceAll("[\\r\\n]", "").trim();
            }
         }

         if (this.typingSearch) {
            this.query = value;
         } else {
            this.newName = value;
         }

         return true;
      }

      if (key == 256 && this.picking != null) {
         this.picking = null;
         return true;
      }

      if (key == 256 || Keys.openPlayer != null && Keys.openPlayer.method_1417(input)) {
         this.method_25419();
      } else if (key == 32) {
         MediaManager.get().playPause();
      } else if (key == 262) {
         MediaManager.get().next();
      } else if (key == 263) {
         MediaManager.get().previous();
      } else if (key == 264 || key == 265) {
         float volume = AppVolume.get();
         if (volume >= 0.0F) {
            AppVolume.set(volume + (key == 265 ? 0.05F : -0.05F));
         }
      } else {
         return super.method_25404(input);
      }

      return true;
   }

   public void method_25419() {
      if (!this.closing) {
         this.closing = true;
         UiSounds.play(UiSounds.CLOSE, 0.95F);
      }
   }

   public void method_25432() {
      HubThumbCache.clear();
      super.method_25432();
   }
}
