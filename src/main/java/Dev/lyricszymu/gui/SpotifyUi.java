package Dev.lyricszymu.gui;

import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.NativeAudioPlayer;
import Dev.lyricszymu.media.NativeMusicHub;
import Dev.lyricszymu.media.SpotifyWeb;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.render.Themes;
import Dev.lyricszymu.util.Col;
import java.util.List;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class SpotifyUi {
   private static int page = 0;
   private static final int PAGE_SIZE = 6;

   private SpotifyUi() {
   }

   public static void addLoginHelpers(Ui.Card var0, Runnable var1) {
      var0.add(
         new Ui.Button(
            "lyricszymu.opt.spotify_paste_id", "lyricszymu.opt.spotify_paste_id.desc", () -> Ui.tr("lyricszymu.button.paste"), "paste", false, () -> {
               String var1x = class_310.method_1551().field_1774.method_1460();
               if (var1x != null && !var1x.trim().isEmpty()) {
                  SpotifyWeb.setClientId(var1x.trim());
                  SpotifyWeb.setUiMessage("Client ID ditempel. Tekan Connect untuk login.");
               } else {
                  SpotifyWeb.setUiMessage("Clipboard kosong. Salin Client ID dari dashboard Spotify dulu.");
               }

               if (var1 != null) {
                  var1.run();
               }
            }
         )
      );
      var0.add(
         new Ui.Button(
            "lyricszymu.opt.spotify_copy_auth", "lyricszymu.opt.spotify_copy_auth.desc", () -> Ui.tr("lyricszymu.button.copy"), "copy", false, () -> {
               String var1x = SpotifyWeb.lastAuthUrl();
               if (var1x != null && !var1x.isEmpty()) {
                  class_310.method_1551().field_1774.method_1455(var1x);
                  SpotifyWeb.setUiMessage("URL Login disalin! Buka di Chrome, login, lalu salin URL redirect 127.0.0.1.");
               } else {
                  SpotifyWeb.login();
                  SpotifyWeb.setUiMessage("Membuka browser login... jika terblokir, tekan Copy lagi setelah 1 detik.");
               }

               if (var1 != null) {
                  var1.run();
               }
            }
         )
      );
      var0.add(
         new Ui.Button(
            "lyricszymu.opt.spotify_paste_cb", "lyricszymu.opt.spotify_paste_cb.desc", () -> Ui.tr("lyricszymu.button.paste"), "check", false, () -> {
               String var1x = class_310.method_1551().field_1774.method_1460();
               SpotifyWeb.completeFromCallbackUrl(var1x, var1);
            }
         )
      );
   }

   public static void addDirectSpotifySection(List<Ui.Widget> var0, class_437 var1, Runnable var2) {
      var0.add(new Ui.Section("lyricszymu.section.native_player"));
      Ui.Card var3 = new Ui.Card();
      var3.add(
         new Ui.Button(
            "lyricszymu.opt.open_native_spotify",
            "lyricszymu.opt.open_native_spotify.desc",
            () -> Ui.tr("lyricszymu.button.open_player"),
            "music",
            true,
            () -> PlayerScreen.openTab(var1, 1)
         )
      );
      var3.add(
         new Ui.Button(
            "lyricszymu.opt.open_native_ytm",
            "lyricszymu.opt.open_native_ytm.desc",
            () -> Ui.tr("lyricszymu.button.open_player"),
            "play",
            true,
            () -> PlayerScreen.openTab(var1, 2)
         )
      );
      var3.add(
         new Ui.Button(
            "lyricszymu.opt.open_native_local",
            "lyricszymu.opt.open_native_local.desc",
            () -> Ui.tr("lyricszymu.button.open_player"),
            "saved",
            false,
            () -> PlayerScreen.openTab(var1, 3)
         )
      );
      if (NativeAudioPlayer.get().isActive()) {
         var3.add(new Ui.Button("lyricszymu.opt.stop_native", "lyricszymu.opt.stop_native.desc", () -> "Stop", "close", false, () -> {
            NativeAudioPlayer.get().stop();
            if (var2 != null) {
               var2.run();
            }
         }));
      }

      var0.add(var3);
      var0.add(
         new Ui.Info(
            () -> {
               NativeAudioPlayer.NativeTrack var0x = NativeAudioPlayer.get().activeTrack();
               return NativeAudioPlayer.get().isActive() && var0x != null
                  ? "Sedang memutar native di Minecraft [" + var0x.platform + "]: " + var0x.title + " - " + var0x.artist
                  : Ui.tr("lyricszymu.info.native_player");
            }
         )
      );
      var0.add(new Ui.Section("lyricszymu.section.spotify_direct"));
      Ui.Card var4 = new Ui.Card();
      var4.add(
         new Ui.Custom(
            var0x -> 34.0F,
            (var0x, var1x, var2x, var3x, var4x, var5, var7, var9) -> renderControlStrip(var0x, var1x, var2x, var3x, var4x, var5, var7, var9),
            (var1x, var3x, var5, var6, var7, var8) -> clickControlStrip(var1x, var3x, var5, var6, var7, var8, var2)
         )
      );
      var4.add(
         new Ui.TextField(
            "lyricszymu.opt.spotify_search",
            "lyricszymu.opt.spotify_search.desc",
            "lyricszymu.opt.spotify_search.hint",
            SpotifyWeb::lastQuery,
            SpotifyWeb::setLastQuery
         )
      );
      var4.add(new Ui.Button("lyricszymu.opt.spotify_search_go", null, () -> Ui.tr("lyricszymu.button.search"), "music", true, () -> {
         page = 0;
         if (SpotifyWeb.connected()) {
            SpotifyWeb.search(SpotifyWeb.lastQuery(), var2);
         } else {
            NativeMusicHub.search(NativeMusicHub.Channel.SPOTIFY, SpotifyWeb.lastQuery(), var2);
            PlayerScreen.openTab(var1, 1);
         }
      }));
      var4.add(
         new Ui.Button(
            "lyricszymu.opt.spotify_paste_search", "lyricszymu.opt.spotify_paste_search.desc", () -> Ui.tr("lyricszymu.button.paste"), "paste", false, () -> {
               String var2x = class_310.method_1551().field_1774.method_1460();
               String var3x = var2x == null ? "" : var2x.trim();
               if (!var3x.isEmpty()) {
                  page = 0;
                  SpotifyWeb.setLastQuery(var3x);
                  if (SpotifyWeb.connected()) {
                     SpotifyWeb.search(var3x, var2);
                  } else {
                     NativeMusicHub.search(NativeMusicHub.Channel.SPOTIFY, var3x, var2);
                     PlayerScreen.openTab(var1, 1);
                  }
               } else {
                  SpotifyWeb.setUiMessage("Clipboard kosong. Ketik judul lagu di kotak cari di atas.");
               }

               if (var2 != null) {
                  var2.run();
               }
            }
         )
      );
      if (SpotifyWeb.connected()) {
         var4.add(
            new Ui.Custom(
               var0x -> 28.0F,
               (var0x, var1x, var2x, var3x, var4x, var5, var7, var9) -> renderFilterTabs(var0x, var1x, var2x, var3x, var4x, var5, var7, var9),
               (var1x, var3x, var5, var6, var7, var8) -> clickFilterTabs(var1x, var3x, var5, var6, var7, var8, var2)
            )
         );
         var4.add(
            new Ui.Custom(
               var0x -> 176.0F,
               (var0x, var1x, var2x, var3x, var4x, var5, var7, var9) -> renderList(var0x, var1x, var2x, var3x, var4x, var5, var7, var9),
               (var1x, var3x, var5, var6, var7, var8) -> clickList(var1x, var3x, var5, var6, var7, var8, var2)
            )
         );
      }

      var0.add(var4);
      var0.add(
         new Ui.Info(
            () -> {
               String var0x = SpotifyWeb.uiMessage();
               if (var0x != null && !var0x.isEmpty()) {
                  return var0x;
               }

               if (!SpotifyWeb.connected()) {
                  return Ui.tr("lyricszymu.info.spotify_direct_need_login");
               }

               String var1x = SpotifyWeb.activeDeviceName();
               return var1x != null && !var1x.isEmpty()
                  ? "Spotify terhubung (" + var1x + "). Ketuk lagu/playlist untuk memutar."
                  : Ui.tr("lyricszymu.info.spotify_direct_ready");
            }
         )
      );
   }

   private static void renderControlStrip(class_332 var0, float var1, float var2, float var3, float var4, double var5, double var7, float var9) {
      int var10 = Themes.accent();
      float var11 = 24.0F;
      float var12 = var2 + (var4 - var11) / 2.0F;
      String[] var13 = new String[]{"Prev", MediaManager.get().isPlaying() ? "Pause" : "Play", "Next", "Shuf", "Player"};
      String[] var14 = new String[]{"prev", MediaManager.get().isPlaying() ? "pause" : "play", "next", "repeat", "music"};
      int var15 = var13.length;
      float var16 = 5.0F;
      float var17 = (var3 - var16 * (var15 - 1)) / var15;

      for (int var18 = 0; var18 < var15; var18++) {
         float var19 = var1 + var18 * (var17 + var16);
         boolean var20 = Ui.inside(var5, var7, var19, var12, var17, var11);
         boolean var21 = var18 == 3 && (NativeAudioPlayer.get().isActive() ? NativeAudioPlayer.get().shuffle() : SpotifyWeb.shuffle());
         int var22 = var21
            ? Col.lerp(ThemeRenderer.getSurfaceBg(), var10, 0.35F)
            : (var18 == 1 ? var10 : (var20 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg()));
         float var23 = ThemeRenderer.radius(7.0F, 2.5F);
         Gfx.round(var0, var19, var12, var17, var11, var23, Col.alpha(var22, var9));
         Gfx.roundOutline(
            var0,
            var19,
            var12,
            var17,
            var11,
            var23,
            0.55F,
            Col.alpha(var21 ? var10 : (ThemeRenderer.isTerminal() ? ThemeRenderer.getBorder() : 419430399), var9)
         );
         float var24 = Gfx.textWidth(var13[var18], Ui.FB, 6.8F);
         float var25 = var19 + (var17 - (var24 + 11.0F)) / 2.0F + 4.0F;
         int var26 = var18 == 1 && ThemeRenderer.isTerminal()
            ? ThemeRenderer.getOnAccentText()
            : (var18 != 1 && !var21 ? ThemeRenderer.getTextMuted() : ThemeRenderer.getTextPrimary());
         Icons.draw(var0, var14[var18], var25, var12 + var11 / 2.0F, 7.5F, Col.alpha(var26, var9));
         Gfx.text(var0, var13[var18], Ui.FB, var25 + 7.5F, var12 + (var11 - 6.8F) / 2.0F, 6.8F, Col.alpha(var26, var9));
      }
   }

   private static boolean clickControlStrip(double var0, double var2, float var4, float var5, float var6, float var7, Runnable var8) {
      float var9 = 24.0F;
      float var10 = var5 + (var7 - var9) / 2.0F;
      byte var11 = 5;
      float var12 = 5.0F;
      float var13 = (var6 - var12 * (var11 - 1)) / var11;

      for (int var14 = 0; var14 < var11; var14++) {
         float var15 = var4 + var14 * (var13 + var12);
         if (Ui.inside(var0, var2, var15, var10, var13, var9)) {
            UiSounds.play(UiSounds.CLICK, var14 == 1 ? 1.0F : 1.1F);
            switch (var14) {
               case 0:
                  MediaManager.get().previous();
                  break;
               case 1:
                  MediaManager.get().playPause();
                  break;
               case 2:
                  MediaManager.get().next();
                  break;
               case 3:
                  if (NativeAudioPlayer.get().isActive()) {
                     NativeAudioPlayer.get().toggleShuffle();
                  } else {
                     SpotifyWeb.toggleShuffle(var8);
                  }
                  break;
               case 4:
                  PlayerScreen.openTab(null, 1);
            }

            if (var8 != null) {
               var8.run();
            }

            return true;
         }
      }

      return false;
   }

   private static void renderFilterTabs(class_332 var0, float var1, float var2, float var3, float var4, double var5, double var7, float var9) {
      int var10 = Themes.accent();
      String[] var11 = new String[]{"liked", "playlists", "recent", "devices"};
      String[] var12 = new String[]{"Liked", "Playlist", "Recent", "Devices"};
      String var13 = SpotifyWeb.activeView();
      float var14 = 4.0F;
      float var15 = (var3 - var14 * 3.0F) / 4.0F;
      float var16 = 20.0F;
      float var17 = var2 + (var4 - var16) / 2.0F;

      for (int var18 = 0; var18 < 4; var18++) {
         float var19 = var1 + var18 * (var15 + var14);
         boolean var20 = var11[var18].equals(var13);
         boolean var21 = Ui.inside(var5, var7, var19, var17, var15, var16);
         int var22 = var20 ? var10 : (var21 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg());
         float var23 = ThemeRenderer.radius(6.0F, 2.5F);
         Gfx.round(var0, var19, var17, var15, var16, var23, Col.alpha(var22, var9));
         if (ThemeRenderer.isTerminal()) {
            Gfx.roundOutline(var0, var19, var17, var15, var16, var23, 0.55F, Col.alpha(var20 ? var10 : ThemeRenderer.getBorder(), var9));
         }

         Gfx.textCentered(
            var0,
            var12[var18],
            Ui.FB,
            var19 + var15 / 2.0F,
            var17 + (var16 - 6.8F) / 2.0F,
            6.8F,
            Col.alpha(var20 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextMuted(), var9)
         );
      }
   }

   private static boolean clickFilterTabs(double var0, double var2, float var4, float var5, float var6, float var7, Runnable var8) {
      float var9 = 4.0F;
      float var10 = (var6 - var9 * 3.0F) / 4.0F;
      float var11 = 20.0F;
      float var12 = var5 + (var7 - var11) / 2.0F;

      for (int var13 = 0; var13 < 4; var13++) {
         float var14 = var4 + var13 * (var10 + var9);
         if (Ui.inside(var0, var2, var14, var12, var10, var11)) {
            UiSounds.play(UiSounds.TAB, 1.08F);
            page = 0;
            switch (var13) {
               case 0:
                  SpotifyWeb.loadLiked(var8);
                  break;
               case 1:
                  SpotifyWeb.loadPlaylists(var8);
                  break;
               case 2:
                  SpotifyWeb.loadRecent(var8);
                  break;
               case 3:
                  SpotifyWeb.refreshDevices(var8);
            }

            return true;
         }
      }

      return false;
   }

   private static void renderList(class_332 var0, float var1, float var2, float var3, float var4, double var5, double var7, float var9) {
      int var10 = Themes.accent();
      String var11 = SpotifyWeb.activeView();
      if (SpotifyWeb.busy()) {
         Gfx.textCentered(var0, "Memuat dari Spotify...", Ui.FB, var1 + var3 / 2.0F, var2 + var4 / 2.0F - 4.0F, 8.2F, Col.alpha(-6515020, var9));
      } else if ("devices".equals(var11)) {
         List var26 = SpotifyWeb.devices();
         if (var26.isEmpty()) {
            Gfx.textCentered(var0, "Belum ada perangkat aktif.", Ui.FB, var1 + var3 / 2.0F, var2 + var4 / 2.0F - 10.0F, 8.0F, Col.alpha(-6515020, var9));
         } else {
            float var27 = 25.0F;
            int var28 = Math.min(6, var26.size());

            for (int var29 = 0; var29 < var28; var29++) {
               SpotifyWeb.Device var30 = (SpotifyWeb.Device)var26.get(var29);
               float var32 = var2 + var29 * (var27 + 3.0F);
               boolean var34 = Ui.inside(var5, var7, var1, var32, var3, var27);
               int var35 = var30.active
                  ? Col.lerp(ThemeRenderer.getSurfaceAltBg(), var10, 0.28F)
                  : (var34 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg());
               float var36 = ThemeRenderer.radius(6.0F, 2.5F);
               Gfx.round(var0, var1, var32, var3, var27, var36, Col.alpha(var35, var9));
               if (ThemeRenderer.isTerminal()) {
                  Gfx.roundOutline(var0, var1, var32, var3, var27, var36, 0.55F, Col.alpha(var30.active ? var10 : ThemeRenderer.getBorder(), var9));
               }

               Gfx.text(var0, Gfx.ellipsize(var30.name, Ui.FB, 7.6F, var3 - 70.0F), Ui.FB, var1 + 8.0F, var32 + 4.5F, 7.6F, Col.alpha(-1, var9));
               Gfx.text(var0, var30.type, Ui.F, var1 + 8.0F, var32 + 14.5F, 6.0F, Col.alpha(-6515020, var9));
            }
         }
      } else {
         List var12 = SpotifyWeb.items();
         if (!var12.isEmpty()) {
            int var13 = Math.max(1, (var12.size() + 6 - 1) / 6);
            if (page >= var13) {
               page = var13 - 1;
            }

            if (page < 0) {
               page = 0;
            }

            int var14 = page * 6;
            int var15 = Math.min(var12.size(), var14 + 6);
            float var16 = 24.0F;

            for (int var17 = var14; var17 < var15; var17++) {
               SpotifyWeb.Item var18 = (SpotifyWeb.Item)var12.get(var17);
               int var19 = var17 - var14;
               float var20 = var2 + var19 * (var16 + 3.0F);
               float var21 = var18.isContext() ? 0.0F : 24.0F;
               boolean var22 = Ui.inside(var5, var7, var1, var20, var3 - var21 - 4.0F, var16);
               boolean var23 = var21 > 0.0F && Ui.inside(var5, var7, var1 + var3 - var21, var20, var21, var16);
               float var24 = ThemeRenderer.radius(6.0F, 2.5F);
               Gfx.round(
                  var0,
                  var1,
                  var20,
                  var3 - (var21 > 0.0F ? var21 + 3.0F : 0.0F),
                  var16,
                  var24,
                  Col.alpha(var22 ? ThemeRenderer.getSurfaceHoverBg() : ThemeRenderer.getSurfaceBg(), var9)
               );
               if (ThemeRenderer.isTerminal()) {
                  Gfx.roundOutline(
                     var0,
                     var1,
                     var20,
                     var3 - (var21 > 0.0F ? var21 + 3.0F : 0.0F),
                     var16,
                     var24,
                     0.5F,
                     Col.alpha(var22 ? ThemeRenderer.getBorderHover() : ThemeRenderer.getBorder(), var9)
                  );
               }

               Icons.draw(var0, var18.isContext() ? "lyrics" : "play", var1 + 11.0F, var20 + var16 / 2.0F, 8.0F, Col.alpha(var22 ? var10 : -6515020, var9));
               float var25 = var3 - var21 - 48.0F;
               Gfx.text(var0, Gfx.ellipsize(var18.title, Ui.FB, 7.6F, var25), Ui.FB, var1 + 21.0F, var20 + 4.0F, 7.6F, Col.alpha(-856070, var9));
               Gfx.text(var0, Gfx.ellipsize(var18.subtitle, Ui.F, 6.0F, var25), Ui.F, var1 + 21.0F, var20 + 13.8F, 6.0F, Col.alpha(-6515020, var9));
               if (var21 > 0.0F) {
                  Gfx.round(
                     var0,
                     var1 + var3 - var21,
                     var20,
                     var21,
                     var16,
                     ThemeRenderer.radius(6.0F, 2.5F),
                     Col.alpha(var23 ? var10 : ThemeRenderer.getSurfaceAltBg(), var9)
                  );
                  Gfx.textCentered(var0, "+Q", Ui.FB, var1 + var3 - var21 / 2.0F, var20 + (var16 - 6.8F) / 2.0F, 6.8F, Col.alpha(-1, var9));
               }
            }

            if (var13 > 1) {
               float var31 = var2 + var4 - 14.0F;
               float var33 = 46.0F;
               Gfx.round(var0, var1, var31, var33, 14.0F, ThemeRenderer.radius(5.0F, 2.0F), Col.alpha(ThemeRenderer.getSurfaceBg(), var9));
               Gfx.textCentered(var0, "< Prev", Ui.FB, var1 + var33 / 2.0F, var31 + 3.6F, 6.4F, Col.alpha(page > 0 ? -1 : -9541498, var9));
               Gfx.textCentered(
                  var0,
                  "Hal " + (page + 1) + "/" + var13 + " (" + var12.size() + " lagu)",
                  Ui.F,
                  var1 + var3 / 2.0F,
                  var31 + 3.6F,
                  6.4F,
                  Col.alpha(-6515020, var9)
               );
               Gfx.round(var0, var1 + var3 - var33, var31, var33, 14.0F, ThemeRenderer.radius(5.0F, 2.0F), Col.alpha(ThemeRenderer.getSurfaceBg(), var9));
               Gfx.textCentered(var0, "Next >", Ui.FB, var1 + var3 - var33 / 2.0F, var31 + 3.6F, 6.4F, Col.alpha(page < var13 - 1 ? -1 : -9541498, var9));
            }
         }
      }
   }

   private static boolean clickList(double var0, double var2, float var4, float var5, float var6, float var7, Runnable var8) {
      if (SpotifyWeb.busy()) {
         return false;
      }

      String var9 = SpotifyWeb.activeView();
      if ("devices".equals(var9)) {
         List var21 = SpotifyWeb.devices();
         float var22 = 25.0F;
         int var24 = Math.min(6, var21.size());

         for (int var26 = 0; var26 < var24; var26++) {
            float var27 = var5 + var26 * (var22 + 3.0F);
            if (Ui.inside(var0, var2, var4, var27, var6, var22)) {
               UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
               SpotifyWeb.transferDevice((SpotifyWeb.Device)var21.get(var26), var8);
               return true;
            }
         }

         return false;
      } else {
         List var10 = SpotifyWeb.items();
         if (var10.isEmpty()) {
            return false;
         }

         int var11 = Math.max(1, (var10.size() + 6 - 1) / 6);
         if (var11 > 1) {
            float var12 = var5 + var7 - 14.0F;
            float var13 = 46.0F;
            if (page > 0 && Ui.inside(var0, var2, var4, var12, var13, 14.0F)) {
               page--;
               UiSounds.play(UiSounds.CLICK, 1.05F);
               return true;
            }

            if (page < var11 - 1 && Ui.inside(var0, var2, var4 + var6 - var13, var12, var13, 14.0F)) {
               page++;
               UiSounds.play(UiSounds.CLICK, 1.05F);
               return true;
            }
         }

         int var23 = page * 6;
         int var25 = Math.min(var10.size(), var23 + 6);
         float var14 = 24.0F;

         for (int var15 = var23; var15 < var25; var15++) {
            SpotifyWeb.Item var16 = (SpotifyWeb.Item)var10.get(var15);
            int var17 = var15 - var23;
            float var18 = var5 + var17 * (var14 + 3.0F);
            float var19 = var16.isContext() ? 0.0F : 24.0F;
            if (var19 > 0.0F && Ui.inside(var0, var2, var4 + var6 - var19, var18, var19, var14)) {
               UiSounds.play(UiSounds.CLICK, 1.15F);
               SpotifyWeb.queueItem(var16, var8);
               return true;
            }

            if (Ui.inside(var0, var2, var4, var18, var6 - (var19 > 0.0F ? var19 + 3.0F : 0.0F), var14)) {
               UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
               SpotifyWeb.playItem(var16, var8);
               return true;
            }
         }

         return false;
      }
   }
}
