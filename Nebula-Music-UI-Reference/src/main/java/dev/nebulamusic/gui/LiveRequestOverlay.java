package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.render.ZymuImageTextureCache;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import dev.nebulamusicmusic.streambridge.request.QueuedSongRequest;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_332;

public final class LiveRequestOverlay {
   public static final long PHASE1_EXPAND_MS = 350L;
   public static final long PHASE2_SHOWCASE_END_MS = 3500L;
   public static final long TOTAL_DURATION_MS = 4000L;
   public static final float HERO_HEIGHT = 74.0F;
   public static final float HERO_GAP = 6.0F;
   private static volatile LiveRequestOverlay.MorphState activeMorph = null;

   private LiveRequestOverlay() {
   }

   public static void onRequestEnqueued(QueuedSongRequest var0) {
      if (var0 != null) {
         String var1 = var0.track != null && var0.track.title != null && !var0.track.title.isBlank()
            ? var0.track.title.trim()
            : (var0.query != null && !var0.query.isBlank() ? var0.query.trim() : "Live Request");
         String var2 = var0.track != null && var0.track.artist != null && !var0.track.artist.isBlank()
            ? var0.track.artist.trim()
            : (var0.isYtBridgeSource() ? "YouTube Music" : "Live Stream Request");
         String var3 = var0.sourceBadge();
         if (var3 == null || var3.isBlank()) {
            var3 = var0.isYtBridgeSource() ? "[YT Bridge]" : "[REQUEST]";
         }

         String var4 = var0.requesterDisplayName != null && !var0.requesterDisplayName.isBlank()
            ? var0.requesterDisplayName.trim()
            : (!var0.requesterUsername.isBlank() ? var0.requesterUsername.trim() : "Viewer");
         String var5 = var0.requesterHandle();
         String var6 = var0.coverUrl();
         String var7 = var0.requesterAvatarUrl != null ? var0.requesterAvatarUrl.trim() : "";
         int var8 = var0.isYtBridgeSource() ? -50340 : (var0.platform != null ? var0.platform.accentColor : -13058568);
         StreamPlatform var9 = var0.platform != null ? var0.platform : StreamPlatform.YOUTUBE;
         activeMorph = new LiveRequestOverlay.MorphState(
            var0.requestId, var1, var2, var3, var0.isYtBridgeSource(), var4, var5, var7, var6, var9.shortTag, var8, System.currentTimeMillis()
         );
      }
   }

   public static void clear() {
      activeMorph = null;
   }

   public static boolean hasActiveMorph() {
      LiveRequestOverlay.MorphState var0 = activeMorph;
      if (var0 == null) {
         return false;
      } else {
         long var1 = System.currentTimeMillis() - var0.startMs;
         if (var1 >= 4000L) {
            activeMorph = null;
            return false;
         } else {
            return true;
         }
      }
   }

   public static String activeMorphRequestId() {
      LiveRequestOverlay.MorphState var0 = activeMorph;
      if (var0 == null) {
         return "";
      } else {
         long var1 = System.currentTimeMillis() - var0.startMs;
         if (var1 >= 4000L) {
            activeMorph = null;
            return "";
         } else {
            return var0.requestId;
         }
      }
   }

   public static String activeMorphCoverUrl() {
      LiveRequestOverlay.MorphState var0 = activeMorph;
      if (var0 == null) {
         return "";
      } else {
         long var1 = System.currentTimeMillis() - var0.startMs;
         if (var1 >= 4000L) {
            activeMorph = null;
            return "";
         } else {
            return var0.coverUrl == null ? "" : var0.coverUrl;
         }
      }
   }

   public static float heroReservedHeight() {
      LiveRequestOverlay.MorphState var0 = activeMorph;
      if (var0 == null) {
         return 0.0F;
      } else {
         long var1 = System.currentTimeMillis();
         long var3 = var1 - var0.startMs;
         if (var3 >= 4000L) {
            activeMorph = null;
            return 0.0F;
         } else {
            float var5 = 80.0F;
            if (var3 < 350L) {
               float var7 = Anim.easeOutCubic((float)var3 / 350.0F);
               return var5 * var7;
            } else if (var3 >= 3500L) {
               float var6 = Anim.easeInOut((float)(var3 - 3500L) / 500.0F);
               return var5 * (1.0F - var6);
            } else {
               return var5;
            }
         }
      }
   }

   public static void renderHud(
      class_332 var0, NebulaConfig var1, int var2, int var3, float var4, boolean var5, float var6, float var7, float var8, float var9, float var10
   ) {
      if (var0 != null && !(var4 <= 0.02F) && var2 > 40 && var3 > 40) {
         LiveRequestOverlay.MorphState var11 = activeMorph;
         if (var11 != null) {
            long var12 = System.currentTimeMillis();
            long var14 = Math.max(0L, var12 - var11.startMs);
            if (var14 >= 4000L) {
               activeMorph = null;
            } else {
               float var16 = var1 != null ? var1.streamQueueScale : 1.0F;
               float var17 = Math.max(0.65F, Math.min(1.35F, var16 <= 0.0F ? 1.0F : var16));
               float var18 = Math.min(var2 * 0.44F, 184.0F * var17);
               float var19 = Math.min(var3 * 0.34F, 74.0F * var17);
               float var20 = Math.max(8.0F, var3 * 0.48F - var19);
               float var25 = Math.min(86.0F * var17, var18);
               float var30 = 1.0F;
               float var21;
               float var22;
               float var23;
               float var24;
               float var26;
               float var27;
               float var28;
               float var29;
               if (var5 && var8 > 24.0F) {
                  var21 = Math.max(6.0F, Math.min(var2 - var18 - 6.0F, var6 + var8 - var18));
                  var22 = Math.max(6.0F, Math.min(var20, var7));
                  var23 = Math.max(6.0F, Math.min(var2 - var25 - 6.0F, var6 + var8 - var25));
                  var24 = var22;
                  var26 = var6;
                  var27 = Math.max(6.0F, Math.min(var3 * 0.56F, var7 + var9 + 0.5F * var17));
                  var28 = var8;
                  var29 = Math.max(14.0F * var17, var10);
               } else {
                  float var31 = var2 - var18 - 8.0F;
                  float var32 = var1 != null && var1.streamQueueX >= 0.0F ? var1.streamQueueX * var2 : var31;
                  var21 = Math.max(6.0F, Math.min(var2 - var18 - 6.0F, var32));
                  float var33 = Math.min(var20, 28.0F);
                  float var34 = var1 != null && var1.streamQueueY >= 0.0F ? var1.streamQueueY * var3 : var33;
                  var22 = Math.max(6.0F, Math.min(var20, var34));
                  var23 = var21 + var18 - var25;
                  var24 = var22;
                  var26 = var21 + var18 * 0.1F;
                  var27 = var22 + 2.0F;
                  var28 = var18 * 0.9F;
                  var29 = Math.max(18.0F, 20.0F * var17);
                  if (var14 >= 3500L) {
                     float var35 = Anim.easeInOut((float)(var14 - 3500L) / 500.0F);
                     var30 = Math.max(0.0F, 1.0F - var35);
                  }
               }

               renderMorphInternal(
                  var0, var23, var24, var25, var21, var22, var18, var19, var26, var27, var28, var29, Math.max(0.0F, Math.min(1.0F, var4 * var30))
               );
            }
         }
      }
   }

   public static void renderMorph(
      class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
   ) {
      renderMorphInternal(var0, var1, var2, var3, var4, var5, var6, 74.0F, var7, var8, var9, var10, var11);
   }

   private static void renderMorphInternal(
      class_332 var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12
   ) {
      float var13 = Math.max(0.0F, Math.min(1.0F, var12));
      if (var0 != null && !(var13 <= 0.02F)) {
         LiveRequestOverlay.MorphState var14 = activeMorph;
         if (var14 != null) {
            long var15 = System.currentTimeMillis();
            long var17 = var15 - var14.startMs;
            if (var17 < 0L) {
               var17 = 0L;
            }

            if (var17 >= 4000L) {
               activeMorph = null;
            } else {
               float var19 = Math.max(40.0F, Math.min(var3, var6));
               float var20 = 22.0F;
               float var21 = Math.max(42.0F, var7);
               float var22 = Math.max(60.0F, var10 > 1.0F ? var10 : var6);
               float var23 = Math.max(16.0F, var11 > 1.0F ? var11 : 26.0F);
               float var24 = var10 > 1.0F ? var8 : var4;
               float var25 = var10 > 1.0F ? var9 : var5 + var21 + 6.0F;
               boolean var32 = false;
               float var26;
               float var27;
               float var28;
               float var29;
               float var30;
               float var31;
               if (var17 < 350L) {
                  float var33 = Anim.easeOutCubic((float)var17 / 350.0F);
                  var26 = Anim.lerp(var1, var4, var33);
                  var27 = Anim.lerp(var2, var5, var33);
                  var28 = Anim.lerp(var19, var6, var33);
                  var29 = Anim.lerp(var20, var21, var33);
                  var30 = Math.max(0.0F, Math.min(1.0F, (var33 - 0.15F) / 0.85F));
                  var31 = 0.0F;
               } else if (var17 < 3500L) {
                  var26 = var4;
                  var27 = var5;
                  var28 = var6;
                  var29 = var21;
                  var30 = 1.0F;
                  var31 = 0.0F;
               } else {
                  var32 = true;
                  float var65 = Anim.easeInOut((float)(var17 - 3500L) / 500.0F);
                  var26 = Anim.lerp(var4, var24, var65);
                  var27 = Anim.lerp(var5, var25, var65);
                  var28 = Anim.lerp(var6, var22, var65);
                  var29 = Anim.lerp(var21, var23, var65);
                  var30 = Math.max(0.0F, 1.0F - Math.min(1.0F, var65 * 1.15F));
                  var31 = var65;
               }

               if (!(var28 < 12.0F) && !(var29 < 10.0F)) {
                  float var66 = Anim.lerp(ThemeRenderer.radius(9.5F, 3.0F), ThemeRenderer.radius(5.5F, 2.0F), var31);
                  int var34 = ThemeRenderer.isGlassTheme()
                     ? Col.lerp(ThemeRenderer.getReGlassPanelTop(), var14.accentColor, 0.18F)
                     : Col.lerp(ThemeRenderer.getSurfaceAltBg(), var14.accentColor, 0.22F);
                  int var35 = ThemeRenderer.isGlassTheme() ? ThemeRenderer.getReGlassPanelBot() : ThemeRenderer.getPanelBgBottom();
                  if (!Gfx.isUltraPerf()) {
                     float var36 = var13 * (1.0F - var31 * 0.65F) * 0.3F;
                     Gfx.shadow(var0, var26, var27, var28, var29, var66, 5.0F, Col.alpha(-16777216, var13 * 0.34F));
                     Gfx.glow(var0, var26, var27, var28, var29, var66, 5.0F, Col.alpha(var14.accentColor, var36));
                  }

                  Gfx.roundGradient(var0, var26, var27, var28, var29, var66, Col.alpha(var34, var13 * 0.96F), Col.alpha(var35, var13 * 0.97F));
                  if (!Gfx.isUltraPerf() && !ThemeRenderer.isTerminal() && var28 > 18.0F && var29 > 12.0F) {
                     Gfx.roundGradient(
                        var0,
                        var26 + 0.9F,
                        var27 + 0.7F,
                        var28 - 1.8F,
                        Math.min(var29 * 0.38F, 14.0F),
                        Math.max(2.0F, var66 - 1.0F),
                        Col.alpha(ThemeRenderer.isReGlassLight() ? 989855743 : 654311423, var13),
                        16777215
                     );
                  }

                  int var67 = Col.lerp(ThemeRenderer.getBorder(), var14.accentColor, 0.62F);
                  if (Gfx.isUltraPerf()) {
                     Gfx.roundOutline(var0, var26, var27, var28, var29, var66, 0.9F, Col.alpha(var67, var13 * 0.92F));
                  } else {
                     Gfx.roundOutlineSpecular(
                        var0,
                        var26,
                        var27,
                        var28,
                        var29,
                        var66,
                        0.95F,
                        Col.alpha(Col.lerp(var67, -1, 0.25F), var13 * 0.96F),
                        Col.alpha(var67, var13 * 0.88F),
                        Col.alpha(var67, var13 * 0.7F),
                        Col.alpha(Col.lerp(var67, -16777216, 0.25F), var13 * 0.62F)
                     );
                  }

                  Gfx.round(var0, var26 + 2.0F, var27 + 4.0F, 2.0F, Math.max(4.0F, var29 - 8.0F), 1.0F, Col.alpha(var14.accentColor, var13));
                  float var37 = Anim.lerp(9.0F, 5.0F, var31);
                  float var38 = Math.min(var29 - var37 * 1.5F, Anim.lerp(48.0F, 20.0F, var31));
                  float var39 = var26 + var37;
                  float var40 = var27 + (var29 - var38) * 0.5F - (var32 ? 0.0F : 2.0F);
                  if (var38 >= 10.0F) {
                     ZymuImageTextureCache.drawCover2D(var0, var14.coverUrl, var14.title, var14.accentColor, var39, var40, var38, var13);
                     Gfx.roundOutline(var0, var39, var40, var38, var38, Anim.lerp(7.0F, 3.2F, var31), 0.7F, Col.alpha(1442840575, var13 * 0.85F));
                  }

                  float var41 = var39 + var38 + Anim.lerp(8.5F, 6.0F, var31);
                  float var42 = Math.max(16.0F, var26 + var28 - var37 - var41);
                  if (var32) {
                     float var68 = Math.max(0.0F, var13 * Math.max(0.0F, 1.0F - var31 * 0.45F));
                     String var69 = Gfx.ellipsize(var14.title, Ui.FB, 6.2F, var42);
                     Gfx.text(var0, var69, Ui.FB, var41, var27 + Math.min(4.5F, var29 * 0.16F), 6.2F, Col.alpha(ThemeRenderer.getTextPrimary(), var68));
                     float var70 = Math.max(0.0F, var13 * Math.max(0.0F, 1.0F - var31 * 0.35F));
                     float var71 = Math.min(var29 - 4.0F, Anim.lerp(13.0F, 9.0F, var31));
                     float var72 = Math.max(var27 + 2.0F, Math.min(var27 + var29 - var71 - 2.0F, var27 + 13.5F));
                     if (var71 >= 6.0F && var29 >= 20.0F) {
                        ZymuImageTextureCache.drawAvatar2D(var0, var14.requesterAvatarUrl, var14.requesterName, var14.accentColor, var41, var72, var71, var70);
                        String var73 = Gfx.ellipsize(var14.requesterHandle + " · " + var14.sourceBadge, Ui.F, 5.4F, Math.max(10.0F, var42 - var71 - 4.0F));
                        Gfx.text(var0, var73, Ui.F, var41 + var71 + 4.0F, var72 + 1.5F, 5.4F, Col.alpha(ThemeRenderer.getAccentSecondary(), var70));
                     }
                  } else {
                     float var43 = Math.max(0.0F, Math.min(1.0F, var13 * var30));
                     if (!(var43 <= 0.03F)) {
                        float var44 = var27 + 7.5F;
                        float var45 = 5.2F;
                        float var46 = Math.min(var42 * 0.58F, Gfx.textWidth(var14.sourceBadge, Ui.FB, var45) + 9.0F);
                        float var47 = 10.5F;
                        if (Gfx.isUltraPerf()) {
                           Gfx.round(var0, var41, var44, var46, var47, 5.0F, Col.alpha(var14.accentColor, var43 * 0.25F));
                           Gfx.roundOutline(var0, var41, var44, var46, var47, 5.0F, 0.55F, Col.alpha(var14.accentColor, var43 * 0.85F));
                        } else {
                           Gfx.roundGradient(
                              var0,
                              var41,
                              var44,
                              var46,
                              var47,
                              5.0F,
                              Col.alpha(Col.lerp(var14.accentColor, -1, 0.22F), var43 * 0.34F),
                              Col.alpha(var14.accentColor, var43 * 0.16F)
                           );
                           Gfx.roundOutlineSpecular(
                              var0,
                              var41,
                              var44,
                              var46,
                              var47,
                              5.0F,
                              0.6F,
                              Col.alpha(Col.lerp(var14.accentColor, -1, 0.3F), var43 * 0.9F),
                              Col.alpha(var14.accentColor, var43 * 0.82F),
                              Col.alpha(var14.accentColor, var43 * 0.65F),
                              Col.alpha(var14.accentColor, var43 * 0.55F)
                           );
                        }

                        Gfx.textCentered(
                           var0,
                           Gfx.ellipsize(var14.sourceBadge, Ui.FB, var45, var46 - 4.0F),
                           Ui.FB,
                           var41 + var46 * 0.5F,
                           var44 + 2.3F,
                           var45,
                           Col.alpha(var14.accentColor, var43)
                        );
                        String var48 = var14.platformShortTag;
                        float var49 = var41 + var46 + 5.0F;
                        if (var49 + 24.0F < var26 + var28 - var37) {
                           String var50 = var48 + " · LIVE REQ";
                           Gfx.text(
                              var0,
                              Gfx.ellipsize(var50, Ui.FB, 5.1F, var26 + var28 - var37 - var49),
                              Ui.FB,
                              var49,
                              var44 + 2.3F,
                              5.1F,
                              Col.alpha(ThemeRenderer.getTextMuted(), var43 * 0.9F)
                           );
                        }

                        float var74 = var44 + 13.5F;
                        float var51 = 8.0F;
                        float var52 = Gfx.textWidth(var14.title, Ui.FB, var51);
                        if (var52 <= var42) {
                           Gfx.text(var0, var14.title, Ui.FB, var41, var74, var51, Col.alpha(ThemeRenderer.getTextPrimary(), var43));
                        } else {
                           int var53 = (int)Math.floor(var41);
                           int var54 = (int)Math.floor(var74 - 1.0F);
                           int var55 = (int)Math.ceil(var41 + var42);
                           int var56 = (int)Math.ceil(var74 + var51 + 3.0F);
                           if (var55 > var53 && var56 > var54) {
                              float var57 = 28.0F;
                              float var58 = var52 + var57;
                              long var59 = Math.max(0L, var17 - 350L);
                              float var61 = (float)var59 / 1000.0F * 26.0F % var58;
                              var0.method_44379(var53, var54, var55, var56);

                              try {
                                 Gfx.text(var0, var14.title, Ui.FB, var41 - var61, var74, var51, Col.alpha(ThemeRenderer.getTextPrimary(), var43));
                                 Gfx.text(var0, var14.title, Ui.FB, var41 - var61 + var58, var74, var51, Col.alpha(ThemeRenderer.getTextPrimary(), var43));
                              } finally {
                                 var0.method_44380();
                              }
                           } else {
                              Gfx.text(
                                 var0,
                                 Gfx.ellipsize(var14.title, Ui.FB, var51, var42),
                                 Ui.FB,
                                 var41,
                                 var74,
                                 var51,
                                 Col.alpha(ThemeRenderer.getTextPrimary(), var43)
                              );
                           }
                        }

                        float var75 = var74 + 10.5F;
                        Gfx.text(
                           var0,
                           Gfx.ellipsize(var14.artist, Ui.F, 6.0F, var42),
                           Ui.F,
                           var41,
                           var75,
                           6.0F,
                           Col.alpha(ThemeRenderer.getTextMuted(), var43 * 0.95F)
                        );
                        float var76 = var75 + 10.5F;
                        float var77 = 13.5F;
                        ZymuImageTextureCache.drawAvatar2D(var0, var14.requesterAvatarUrl, var14.requesterName, var14.accentColor, var41, var76, var77, var43);
                        Gfx.roundOutline(var0, var41, var76, var77, var77, var77 * 0.5F, 0.55F, Col.alpha(var14.accentColor, var43 * 0.72F));
                        String var78 = "Direquest oleh " + var14.requesterHandle;
                        Gfx.text(
                           var0,
                           Gfx.ellipsize(var78, Ui.FB, 5.7F, Math.max(12.0F, var42 - var77 - 4.5F)),
                           Ui.FB,
                           var41 + var77 + 4.5F,
                           var76 + 3.2F,
                           5.7F,
                           Col.alpha(ThemeRenderer.getAccentSecondary(), var43)
                        );
                        float var79 = var26 + var37;
                        float var80 = Math.max(12.0F, var28 - var37 * 2.0F);
                        float var81 = 2.6F;
                        float var60 = var27 + var29 - 5.2F;
                        float var82 = 1.0F;
                        if (var17 >= 350L) {
                           var82 = Math.max(0.0F, 1.0F - (float)(var17 - 350L) / 3150.0F);
                        }

                        Gfx.round(var0, var79, var60, var80, var81, 1.3F, Col.alpha(ThemeRenderer.getTrackBg(), var43 * 0.85F));
                        if (!Gfx.isUltraPerf()) {
                           Gfx.roundOutline(var0, var79, var60, var80, var81, 1.3F, 0.45F, Col.alpha(ThemeRenderer.getBorder(), var43 * 0.4F));
                        }

                        if (var82 > 0.0F) {
                           Gfx.roundGradient(
                              var0,
                              var79,
                              var60,
                              Math.max(var81, var80 * var82),
                              var81,
                              1.3F,
                              Col.alpha(var14.accentColor, var43),
                              Col.alpha(ThemeRenderer.getAccentSecondary(), var43)
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static final class MorphState {
      final String requestId;
      final String title;
      final String artist;
      final String sourceBadge;
      final boolean ytBridge;
      final String requesterName;
      final String requesterHandle;
      final String requesterAvatarUrl;
      final String coverUrl;
      final String platformShortTag;
      final int accentColor;
      final long startMs;

      MorphState(
         String var1,
         String var2,
         String var3,
         String var4,
         boolean var5,
         String var6,
         String var7,
         String var8,
         String var9,
         String var10,
         int var11,
         long var12
      ) {
         this.requestId = var1 == null ? "" : var1;
         this.title = var2;
         this.artist = var3;
         this.sourceBadge = var4;
         this.ytBridge = var5;
         this.requesterName = var6;
         this.requesterHandle = var7;
         this.requesterAvatarUrl = var8;
         this.coverUrl = var9;
         this.platformShortTag = var10;
         this.accentColor = var11;
         this.startMs = var12;
      }
   }
}
