package Dev.lyricszymu.render;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.CoverArt;
import Dev.lyricszymu.gui.DynamicNotchStreamScreen;
import Dev.lyricszymu.gui.HudEditorScreen;
import Dev.lyricszymu.gui.Icons;
import Dev.lyricszymu.gui.Ui;
import Dev.lyricszymu.gui.UiSounds;
import Dev.lyricszymu.gui.theme.DimensionUiFrames;
import Dev.lyricszymu.gui.theme.FoxCollabArt;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.media.AppVolume;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.Track;
import Dev.lyricszymu.streambridge.StreamBridgeManager;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayDeque;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterRender;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseClick;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseDrag;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseRelease;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseScroll;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.resources.language.I18n;
import org.lwjgl.glfw.GLFW;

public final class ExtraHud {
   public static final int KEYS = 0;
   public static final int CPS = 1;
   public static final int PLAYER = 2;
   public static final int STREAM_CHAT = 3;
   public static final int STREAM_ALERT = 4;
   public static final int STREAM_REQUESTER = 5;
   public static final int EXTRA_HUD = 6;
   public static final int EXTRA_PLAYER_STATUS = 7;
   public static final int EXTRA_ARMOR = 8;
   public static final int LZ_BADGE = 9;
   static final float[][] BOX = new float[6][4];
   private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
   private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
   private static boolean wasL;
   private static boolean wasR;
   private static final ExtraHud.Key[][] ROWS = new ExtraHud.Key[][]{
      {
            new ExtraHud.Key("Esc", 256, 1.0F),
            new ExtraHud.Key("1", 49, 1.0F),
            new ExtraHud.Key("2", 50, 1.0F),
            new ExtraHud.Key("3", 51, 1.0F),
            new ExtraHud.Key("4", 52, 1.0F),
            new ExtraHud.Key("5", 53, 1.0F)
      },
      {
            new ExtraHud.Key("Tab", 258, 1.45F),
            new ExtraHud.Key("Q", 81, 1.0F),
            new ExtraHud.Key("W", 87, 1.0F),
            new ExtraHud.Key("E", 69, 1.0F),
            new ExtraHud.Key("R", 82, 1.0F),
            new ExtraHud.Key("T", 84, 1.0F)
      },
      {
            new ExtraHud.Key("Caps", 280, 1.7F),
            new ExtraHud.Key("A", 65, 1.0F),
            new ExtraHud.Key("S", 83, 1.0F),
            new ExtraHud.Key("D", 68, 1.0F),
            new ExtraHud.Key("F", 70, 1.0F),
            new ExtraHud.Key("G", 71, 1.0F)
      },
      {
            new ExtraHud.Key("Shift", 340, 2.2F),
            new ExtraHud.Key("Z", 90, 1.0F),
            new ExtraHud.Key("X", 88, 1.0F),
            new ExtraHud.Key("C", 67, 1.0F),
            new ExtraHud.Key("V", 86, 1.0F)
      },
      {new ExtraHud.Key("Ctrl", 341, 1.45F), new ExtraHud.Key("Alt", 342, 1.45F), new ExtraHud.Key("", 32, 3.85F)}
   };
   private static final float[] KEY_ANIM;
   private static float mouseL;
   private static float mouseR;
   private static float barAnim;
   private static final float[] EQ;
   private static final float[] SEEK;
   private static final float[] VOL;
   private static final float[][] BTN;
   private static final float[] BOX_STREAM_TOGGLE = new float[4];
   private static final float[] BOX_STREAM_GEAR = new float[4];
   private static final Object[] NO_ARGS = new Object[0];
   private static final float KEYS_UNIT_W;
   private static int cachedCpsL = -1;
   private static int cachedCpsR = -1;
   private static String cachedCpsLStr = "0";
   private static String cachedCpsRStr = "0";
   private static String cachedCpsFont = "";
   private static float cachedCpsSize = -1.0F;
   private static float cachedCpsTextW;
   private static long cachedPlayerCurSec = -1L;
   private static long cachedPlayerDurSec = -1L;
   private static String cachedPlayerTimeStr = "0:00 / --:--";
   private static String cachedPlayerTimeFont = "";
   private static float cachedPlayerTimeSize = -1.0F;
   private static float cachedPlayerTimeW;
   static int dragging;
   private static double grabX;
   private static double grabY;
   private static boolean volDrag;
   private static long lastExtraHudFrame = -1L;

   private ExtraHud() {
   }

   static boolean round() {
      return ConfigManager.get().hudRound;
   }

   static String font() {
      LZConfig var0 = ConfigManager.get();
      if (!var0.hudRound) {
         return "minecraft";
      } else {
         return var0.font != null && !var0.font.isEmpty() ? var0.font : "righteous";
      }
   }

   static int color() {
      LZConfig var1 = ConfigManager.get();
      int var0;
      return var1.hudColorMode == 1 && (var0 = CoverArt.vivid()) != 0 ? var0 | 0xFF000000 : ThemeRenderer.getAccent() | 0xFF000000;
   }

   static int bg() {
      if (!round()) {
         return -1879048192;
      } else {
         UiTheme var0 = ThemeRenderer.getTheme();
         if (var0 == UiTheme.RE_GLASS || var0 == UiTheme.FOX_GLASS) {
            return ThemeRenderer.getPanelBg();
         } else {
            return var0 == UiTheme.MINIMALIST_LITE ? Col.alpha(var0.panelBg, 0.92F) : Col.alpha(var0.panelBg, 0.94F);
         }
      }
   }

   static float rad(float var0) {
      return round() ? var0 : 0.0F;
   }

   static int onColor(int var0) {
      float var1 = (0.299F * (var0 >> 16 & 0xFF) + 0.587F * (var0 >> 8 & 0xFF) + 0.114F * (var0 & 0xFF)) / 255.0F;
      return var1 > 0.6F ? -15593448 : -1;
   }

   static void drawSurface(GuiGraphics var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      LZConfig var7 = ConfigManager.get();
      if (var7 != null && DimensionUiFrames.isThemed(var7.extraHubFrame())) {
         DimensionUiFrames.drawFramedBox(var0, var7.extraHubFrame(), var1, var2, var3, var4, var5, var6, 1.0F, 0, round(), false);
      } else {
         UiTheme var8 = ThemeRenderer.getTheme();
         boolean var9 = round();
         boolean var10 = Gfx.isUltraPerf();
         boolean var11 = var8 == UiTheme.RE_GLASS || var8 == UiTheme.FOX_GLASS;
         if (!var9) {
            int var14 = var11 ? ThemeRenderer.getPanelBg() : (var8 == UiTheme.MINIMALIST_LITE ? Col.alpha(var8.panelBg, 0.92F) : -1879048192);
            Gfx.rect(var0, var1, var2, var3, var4, var14);
            if (var11 || var8 == UiTheme.MINIMALIST_LITE) {
               Gfx.roundOutline(var0, var1, var2, var3, var4, 0.0F, 0.7F, var11 ? ThemeRenderer.getBorder() : var8.borderNormal);
            }
         } else if (var11) {
            if (var10) {
               Gfx.round(var0, var1, var2, var3, var4, var5, ThemeRenderer.getPanelBg());
               Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.8F, ThemeRenderer.getBorder());
            } else {
               Gfx.roundGradient(var0, var1, var2, var3, var4, var5, ThemeRenderer.getReGlassPanelTop(), ThemeRenderer.getReGlassPanelBot());
               float var13 = Math.min(var4 * 0.42F, 14.0F * Math.max(0.6F, var6));
               if (var3 > 12.0F && var13 > 3.0F) {
                  Gfx.roundGradient(
                     var0,
                     var1 + 0.9F,
                     var2 + 0.7F,
                     var3 - 1.8F,
                     var13,
                     Math.max(2.0F, var5 - 1.0F),
                     ThemeRenderer.isReGlassLight() ? 956301311 : 654311423,
                     16777215
                  );
               }

               Gfx.roundOutlineSpecular(
                  var0,
                  var1,
                  var2,
                  var3,
                  var4,
                  var5,
                  0.95F,
                  ThemeRenderer.getReGlassRimTL(),
                  ThemeRenderer.getReGlassRimTR(),
                  ThemeRenderer.getReGlassRimBL(),
                  ThemeRenderer.getReGlassRimBR()
               );
            }
         } else if (var8 == UiTheme.MINIMALIST_LITE) {
            float var12 = Math.min(var5, 4.0F * var6);
            Gfx.round(var0, var1, var2, var3, var4, var12, Col.alpha(var8.panelBg, 0.92F));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var12, 0.65F, var8.borderNormal);
         } else {
            if (var10) {
               Gfx.round(var0, var1, var2, var3, var4, var5, Col.alpha(var8.panelBg, 0.94F));
               Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.7F, Col.alpha(var8.borderNormal, 0.85F));
            } else {
               Gfx.roundGradient(var0, var1, var2, var3, var4, var5, Col.alpha(var8.panelBg, 0.94F), Col.alpha(var8.panelBgBottom, 0.96F));
               Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.75F, Col.alpha(var8.borderNormal, 0.85F));
            }
         }
      }
   }

   static boolean chatOpen() {
      return Minecraft.getInstance().screen instanceof ChatScreen;
   }

   static void countClicks() {
      Minecraft var0 = Minecraft.getInstance();
      long var1 = var0.getWindow().handle();
      boolean var3 = var0.screen == null && GLFW.glfwGetMouseButton(var1, 0) == 1;
      boolean var4 = var0.screen == null && GLFW.glfwGetMouseButton(var1, 1) == 1;
      long var5 = System.currentTimeMillis();
      if (var3 && !wasL) {
         LEFT.addLast(var5);
      }

      if (var4 && !wasR) {
         RIGHT.addLast(var5);
      }

      wasL = var3;
      wasR = var4;

      while (!LEFT.isEmpty() && var5 - LEFT.peekFirst() > 1000L) {
         LEFT.pollFirst();
      }

      while (!RIGHT.isEmpty() && var5 - RIGHT.peekFirst() > 1000L) {
         RIGHT.pollFirst();
      }
   }

   public static void render(GuiGraphics var0, DeltaTracker var1) {
      Minecraft var2 = Minecraft.getInstance();
      LZConfig var3 = ConfigManager.get();
      if (var3.enabled && var2.level != null && var2.player != null && !var2.options.hideGui && !Hud.hideForScreenshot) {
         boolean var4 = chatOpen();
         boolean var5 = var4 && var3.streamQuickToggleButton && StreamBridgeManager.get().isActivated();
         boolean var6 = var2.screen instanceof DynamicNotchStreamScreen var7 && var7.isChatStyleTabActive();
         boolean var21 = var6
            || StreamBridgeManager.get().isActivated()
               && var3.streamBridgeEnabled
               && (var3.streamChatHud || var3.streamAlertBanner || var3.streamRequesterBadge);
         boolean var22 = var3.extraHudEnabled && (var3.extraHudCoordsEnabled || var3.extraHudHeldItemEnabled);
         boolean var9 = var3.extraHudEnabled && var3.extraHudPlayerStatusEnabled;
         boolean var10 = var3.extraHudEnabled && var3.extraHudArmorEnabled;
         boolean var11 = var3.lzCornerBadge;
         if (!var3.hudKeys && !var3.hudCps && !var3.hudPlayer && !var22 && !var9 && !var10 && !var21 && !var5 && !var11) {
            BOX_STREAM_TOGGLE[2] = 0.0F;
            BOX_STREAM_TOGGLE[3] = 0.0F;
            BOX_STREAM_GEAR[2] = 0.0F;
            BOX_STREAM_GEAR[3] = 0.0F;
            BOX[3][2] = 0.0F;
            BOX[3][3] = 0.0F;
            BOX[4][2] = 0.0F;
            BOX[4][3] = 0.0F;
            BOX[5][2] = 0.0F;
            BOX[5][3] = 0.0F;
            CornerLzBadge.BOX[2] = 0.0F;
            CornerLzBadge.BOX[3] = 0.0F;
         } else {
            Anim.frame();
            if (Anim.frameId() != lastExtraHudFrame) {
               lastExtraHudFrame = Anim.frameId();
               if (var3.hudKeys || var3.hudCps) {
                  countClicks();
               }

               double var12 = var2.mouseHandler.getScaledXPos(var2.getWindow());
               double var14 = var2.mouseHandler.getScaledYPos(var2.getWindow());
               if (var3.hudKeys) {
                  keys(var0, var3, var4);
               }

               if (var3.hudCps) {
                  cps(var0, var3);
               }

               if (var3.hudPlayer) {
                  player(var0, var3, var4, var12, var14);
               }

               if (var22) {
                  MobileExtraHud.render(var0, var3, false, BOX[3]);
               } else {
                  BOX[3][2] = 0.0F;
                  BOX[3][3] = 0.0F;
               }

               if (var9) {
                  PlayerStatusArmorHud.renderPlayerStatus(var0, var3, false, BOX[4]);
               } else {
                  BOX[4][2] = 0.0F;
                  BOX[4][3] = 0.0F;
               }

               if (var10) {
                  PlayerStatusArmorHud.renderArmorDurability(var0, var3, false, BOX[5]);
               } else {
                  BOX[5][2] = 0.0F;
                  BOX[5][3] = 0.0F;
               }

               if (var11) {
                  CornerLzBadge.render(var0, var3, false, var12, var14);
               } else {
                  CornerLzBadge.BOX[2] = 0.0F;
                  CornerLzBadge.BOX[3] = 0.0F;
               }

               if (var21) {
                  StreamHudRenderer.render2D(var0, var3, false, var4);
               }

               if (var5) {
                  renderStreamQuickToggle(var0, var3, var12, var14);
               } else {
                  BOX_STREAM_TOGGLE[2] = 0.0F;
                  BOX_STREAM_TOGGLE[3] = 0.0F;
                  BOX_STREAM_GEAR[2] = 0.0F;
                  BOX_STREAM_GEAR[3] = 0.0F;
               }

               if (var4) {
                  boolean var16 = ThemeRenderer.isGlassTheme();

                  for (int var17 = 0; var17 < 10; var17++) {
                     if ((var17 < 3 || var17 > 5 || var3.streamBridgeEnabled) && var17 != 9 && on(var3, var17)) {
                        float[] var18 = boxAt(var17);
                        if (!(var18[2] <= 1.0F) && !(var18[3] <= 1.0F)) {
                           boolean var19 = Gfx_inside(var12, var14, var18);
                           int var20 = var16 ? Col.alpha(ThemeRenderer.getBorderHover(), 0.78F) : 1442840575;
                           Gfx.roundOutline(
                              var0,
                              var18[0] - 2.0F,
                              var18[1] - 2.0F,
                              var18[2] + 4.0F,
                              var18[3] + 4.0F,
                              rad(6.0F),
                              0.8F,
                              Col.alpha(!var19 && dragging != var17 ? var20 : color(), 1.0F)
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void renderStreamQuickToggle(GuiGraphics var0, LZConfig var1, double var2, double var4) {
      UiTheme var6 = ThemeRenderer.getTheme();
      boolean var7 = var1.streamBridgeEnabled;
      String var8 = var7 ? "STREAM ON" : "STREAM OFF";
      String var9 = font();
      float var10 = 6.6F;
      float var11 = 18.0F;
      float var12 = 18.0F;
      float var13 = 4.0F;
      float var14 = Gfx.textWidth(var8, Ui.FB, var10) + 24.0F;
      float var15 = var0.guiWidth();
      float var16 = var0.guiHeight();
      float var17 = var15 - var14 - var13 - var12 - 8.0F;
      float var18 = var16 - var11 - 22.0F;
      float var19 = rad(ThemeRenderer.radius(var11 * 0.5F, 3.0F));
      BOX_STREAM_TOGGLE[0] = var17;
      BOX_STREAM_TOGGLE[1] = var18;
      BOX_STREAM_TOGGLE[2] = var14;
      BOX_STREAM_TOGGLE[3] = var11;
      boolean var20 = Gfx_inside(var2, var4, BOX_STREAM_TOGGLE);
      if (!Gfx.isUltraPerf() && var7) {
         Gfx.glow(var0, var17, var18, var14, var11, var19, 3.5F, Col.alpha(ThemeRenderer.getAccent(), 0.24F));
      }

      ThemeRenderer.drawPill(var0, var17, var18, var14, var11, var19, var7, var20, 0.96F);
      int var21 = var7 ? -13315175 : -7035976;
      Gfx.circle(var0, var17 + 8.5F, var18 + var11 * 0.5F, 2.3F, var21);
      int var22 = var7 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextPrimary();
      Gfx.text(var0, var8, Ui.FB, var17 + 14.0F, var18 + (var11 - var10) * 0.5F - 0.2F, var10, var22);
      float var23 = var17 + var14 + var13;
      BOX_STREAM_GEAR[0] = var23;
      BOX_STREAM_GEAR[1] = var18;
      BOX_STREAM_GEAR[2] = var12;
      BOX_STREAM_GEAR[3] = var11;
      boolean var24 = Gfx_inside(var2, var4, BOX_STREAM_GEAR);
      ThemeRenderer.drawPill(var0, var23, var18, var12, var11, var19, false, var24, 0.96F);
      Icons.draw(var0, "stream", var23 + var12 * 0.5F, var18 + var11 * 0.5F, 10.0F, var24 ? ThemeRenderer.getAccent() : ThemeRenderer.getTextPrimary());
   }

   public static void renderPreview(GuiGraphics var0, double var1, double var3) {
      LZConfig var5 = ConfigManager.get();
      countClicks();
      keys(var0, var5, true);
      cps(var0, var5);
      player(var0, var5, true, var1, var3);
      MobileExtraHud.render(var0, var5, true, BOX[3]);
      PlayerStatusArmorHud.renderPlayerStatus(var0, var5, true, BOX[4]);
      PlayerStatusArmorHud.renderArmorDurability(var0, var5, true, BOX[5]);
      CornerLzBadge.render(var0, var5, true, var1, var3);
      StreamHudRenderer.render2D(var0, var5, true, true);

      for (int var6 = 6; var6 <= 9; var6++) {
         if (on(var5, var6)) {
            float[] var7 = boxAt(var6);
            if (!(var7[2] <= 1.0F) && !(var7[3] <= 1.0F)) {
               boolean var8 = Gfx_inside(var1, var3, var7) || dragging == var6;
               if (var8) {
                  Gfx.roundOutline(var0, var7[0] - 2.0F, var7[1] - 2.0F, var7[2] + 4.0F, var7[3] + 4.0F, rad(6.0F), 0.9F, color());
               }
            }
         }
      }
   }

   static boolean on(LZConfig var0, int var1) {
      return switch (var1) {
         case 0 -> var0.hudKeys;
         case 1 -> var0.hudCps;
         case 2 -> var0.hudPlayer;
         case 3 -> var0.streamChatHud;
         case 4 -> var0.streamAlertBanner;
         case 5 -> var0.streamRequesterBadge;
         case 6 -> var0.extraHudEnabled && (var0.extraHudCoordsEnabled || var0.extraHudHeldItemEnabled);
         case 7 -> var0.extraHudEnabled && var0.extraHudPlayerStatusEnabled;
         case 8 -> var0.extraHudEnabled && var0.extraHudArmorEnabled;
         case 9 -> var0.lzCornerBadge;
         default -> false;
      };
   }

   private static float[] boxAt(int var0) {
      if (var0 == 6) {
         return BOX[3];
      } else if (var0 == 7) {
         return BOX[4];
      } else if (var0 == 8) {
         return BOX[5];
      } else if (var0 == 9) {
         return CornerLzBadge.BOX;
      } else {
         return var0 < 3 ? BOX[var0] : StreamHudRenderer.BOX[var0 - 3];
      }
   }

   static boolean Gfx_inside(double var0, double var2, float[] var4) {
      return var0 >= var4[0] && var0 < var4[0] + var4[2] && var2 >= var4[1] && var2 < var4[1] + var4[3];
   }

   private static float place(float var0, float var1, float var2, float var3) {
      float var4 = var0 < 0.0F ? var1 : var0 * var3;
      return Math.max(1.0F, Math.min(var3 - var2 - 1.0F, var4));
   }

   static void keys(GuiGraphics var0, LZConfig var1, boolean var2) {
      Minecraft var8 = Minecraft.getInstance();
      float var9 = var1.keysScale;
      float var10 = 13.0F * var9;
      float var11 = 2.0F * var9;
      float var12 = KEYS_UNIT_W * var9;
      float var13 = ROWS.length * (var10 + var11) - var11;
      float var14 = 19.0F * var9;
      float var15 = 3.0F * (var10 + var11);
      float var16 = var12 + 6.0F * var9 + var14;
      float var7 = place(var1.keysX, 4.0F, var16, var0.guiWidth());
      float var17 = place(var1.keysY, 16.0F, var13, var0.guiHeight());
      BOX[0][0] = var7;
      BOX[0][1] = var17;
      BOX[0][2] = var16;
      BOX[0][3] = var13;
      long var18 = var8.getWindow().handle();
      boolean var20 = var8.screen == null || var2;
      int var21 = color();
      String var22 = font();
      boolean var23 = var22.equals("minecraft");
      UiTheme var24 = ThemeRenderer.getTheme();
      boolean var25 = var24 == UiTheme.RE_GLASS || var24 == UiTheme.FOX_GLASS;
      boolean var26 = var24.isFlat;
      boolean var27 = round();
      boolean var6 = var1.hudColorMode == 0 || CoverArt.vivid() == 0;
      int var29 = !var27
         ? (var25 ? ThemeRenderer.getCardBg() : -1879048192)
         : (var25 ? ThemeRenderer.getCardBg() : (var26 ? Col.alpha(var24.cardBg, 0.92F) : Col.alpha(var24.cardBg, 0.94F)));
      int var5 = var21;
      int var31 = var25 ? ThemeRenderer.getReGlassCardRimTL(false) : (var26 ? var24.borderNormal : Col.alpha(var24.borderNormal, 0.7F));
      int var32 = var25 ? Col.alpha(ThemeRenderer.getBorderHover(), 0.92F) : Col.alpha(var21, 0.92F);
      int var33 = ThemeRenderer.getTextPrimary();
      int var4 = var25 && var6 ? ThemeRenderer.getOnAccentText() : onColor(var21);
      float var35 = rad((var25 ? 3.5F : (var26 ? 2.0F : 3.0F)) * var9);
      int var36 = 0;
      float var37 = var17;

      for (ExtraHud.Key[] var41 : ROWS) {
         float var3 = var7;

         for (ExtraHud.Key var45 : var41) {
            float var46 = var45.w * var10;
            boolean var47 = var20 && InputConstants.isKeyDown(var8.getWindow(), var45.code);
            KEY_ANIM[var36] = Anim.approach(KEY_ANIM[var36], var47 ? 1.0F : 0.0F, var47 ? 30.0F : 10.0F);
            float var48 = KEY_ANIM[var36];
            int var49 = var48 <= 0.001F ? var29 : (var48 >= 0.999F ? var5 : Col.lerp(var29, var5, var48));
            Gfx.round(var0, var3, var37, var46, var10, var35, var49);
            if (var27) {
               int var50 = var48 > 0.02F ? (var48 >= 0.999F ? var32 : Col.lerp(var31, var32, var48)) : var31;
               Gfx.roundOutline(var0, var3, var37, var46, var10, var35, var25 ? 0.65F : 0.55F, var50);
            }

            if (!var45.label.isEmpty()) {
               float var63 = (var45.label.length() > 1 ? 5.4F : 7.0F) * var9;
               int var51 = var48 <= 0.001F ? var33 : (var48 >= 0.999F ? var4 : Col.lerp(var33, var4, var48));
               Gfx.textCentered(var0, var45.label, var22, var3 + var46 / 2.0F, var37 + (var10 - var63) / 2.0F + (var23 ? 0.6F * var9 : 0.0F), var63, var51);
            }

            var3 += var46 + var11;
            var36++;
         }

         var37 += var10 + var11;
      }

      float var53 = var7 + var12 + 6.0F * var9;
      float var54 = var17 + (var13 - var15) / 2.0F;
      boolean var55 = var20 && GLFW.glfwGetMouseButton(var18, 0) == 1;
      boolean var56 = var20 && GLFW.glfwGetMouseButton(var18, 1) == 1;
      mouseL = Anim.approach(mouseL, var55 ? 1.0F : 0.0F, var55 ? 30.0F : 10.0F);
      mouseR = Anim.approach(mouseR, var56 ? 1.0F : 0.0F, var56 ? 30.0F : 10.0F);
      float var52 = rad(var26 ? Math.min(4.0F * var9, var14 / 2.0F) : var14 / 2.0F);
      drawSurface(var0, var53, var54, var14, var15, var52, var9);
      float var57 = var15 * 0.42F;
      int var58 = (int)Math.floor(var53);
      int var59 = (int)Math.floor(var54);
      if (mouseL > 0.01F) {
         var0.enableScissor(var58, var59, (int)Math.ceil(var53 + var14 / 2.0F - 0.6F * var9), (int)Math.ceil(var54 + var57));
         Gfx.round(var0, var53, var54, var14, var15, var52, Col.alpha(var5, mouseL * 0.85F));
         var0.disableScissor();
      }

      if (mouseR > 0.01F) {
         var0.enableScissor((int)Math.floor(var53 + var14 / 2.0F + 0.6F * var9), var59, (int)Math.ceil(var53 + var14), (int)Math.ceil(var54 + var57));
         Gfx.round(var0, var53, var54, var14, var15, var52, Col.alpha(var5, mouseR * 0.85F));
         var0.disableScissor();
      }

      int var60 = var25 ? ThemeRenderer.getReGlassRimTR() : (var26 ? var24.borderNormal : 1174405119);
      Gfx.rect(var0, var53 + var14 / 2.0F - 0.5F * var9, var54 + 2.0F * var9, 1.0F * var9, var57 - 2.0F * var9, var60);
      Gfx.rect(var0, var53 + 3.0F * var9, var54 + var57, var14 - 6.0F * var9, 0.8F * var9, var60);
      int var61 = var25 ? ThemeRenderer.getSurfaceHoverBg() : Col.alpha(var24.cardBgHover, 0.95F);
      float var62 = rad(1.8F * var9);
      Gfx.round(var0, var53 + var14 / 2.0F - 1.8F * var9, var54 + var57 * 0.3F, 3.6F * var9, var57 * 0.4F, var62, var61);
      if (var27) {
         Gfx.roundOutline(
            var0,
            var53 + var14 / 2.0F - 1.8F * var9,
            var54 + var57 * 0.3F,
            3.6F * var9,
            var57 * 0.4F,
            var62,
            0.5F,
            var25 ? ThemeRenderer.getReGlassCardRimTL(true) : Col.alpha(var21, 0.65F)
         );
      }
   }

   static void cps(GuiGraphics var0, LZConfig var1) {
      float var2 = var1.cpsScale;
      String var3 = font();
      float var4 = 8.0F * var2;
      int var5 = LEFT.size();
      int var6 = RIGHT.size();
      String var7 = "  |  ";
      String var8 = "  CPS";
      if (var5 != cachedCpsL || var6 != cachedCpsR || !var3.equals(cachedCpsFont) || Math.abs(var4 - cachedCpsSize) > 1.0E-4F) {
         if (var5 != cachedCpsL) {
            cachedCpsL = var5;
            cachedCpsLStr = Integer.toString(var5);
         }

         if (var6 != cachedCpsR) {
            cachedCpsR = var6;
            cachedCpsRStr = Integer.toString(var6);
         }

         cachedCpsFont = var3;
         cachedCpsSize = var4;
         cachedCpsTextW = Gfx.textWidth(cachedCpsLStr + var7 + cachedCpsRStr + var8, var3, var4);
      }

      String var9 = cachedCpsLStr;
      String var10 = cachedCpsRStr;
      float var11 = cachedCpsTextW + 14.0F * var2;
      float var12 = 15.0F * var2;
      float var13 = place(var1.cpsX, (var0.guiWidth() - var11) / 2.0F, var11, var0.guiWidth());
      float var14 = place(var1.cpsY, var0.guiHeight() - 74.0F, var12, var0.guiHeight());
      BOX[1][0] = var13;
      BOX[1][1] = var14;
      BOX[1][2] = var11;
      BOX[1][3] = var12;
      UiTheme var15 = ThemeRenderer.getTheme();
      float var16 = rad(var15 == UiTheme.MINIMALIST_LITE ? 4.0F * var2 : var12 / 2.0F);
      drawSurface(var0, var13, var14, var11, var12, var16, var2);
      int var17 = color();
      float var18 = var13 + 7.0F * var2;
      float var19 = var14 + (var12 - var4) / 2.0F + (var3.equals("minecraft") ? 0.8F * var2 : 0.0F);
      var18 += Gfx.text(var0, var9, var3, var18, var19, var4, ThemeRenderer.getTextPrimary());
      var18 += Gfx.text(var0, var7, var3, var18, var19, var4, ThemeRenderer.getTextMuted());
      var18 += Gfx.text(var0, var10, var3, var18, var19, var4, ThemeRenderer.getTextPrimary());
      Gfx.text(var0, var8, var3, var18, var19, var4, var17);
   }

   static void player(GuiGraphics var0, LZConfig var1, boolean var2, double var3, double var5) {
      MediaManager var15 = MediaManager.get();
      Track var16 = var15.track();
      float var17 = var1.playerScale;
      String var18 = font();
      boolean var19 = var18.equals("minecraft");
      float var20 = 190.0F * var17;
      float var21 = 56.0F * var17;
      Lyrics var22 = var15.lyrics();
      long var23 = var15.position();
      boolean var25 = var1.hudPlayerLyrics && var22 != null && var1.lyricsOn;
      float var26 = 11.0F * var17;
      float var27 = var25 ? var26 * 3.0F + 10.0F * var17 : 0.0F;
      float var28 = var2 ? 20.0F * var17 : 0.0F;
      float var29 = var21 + (var25 ? 4.0F * var17 + var27 : 0.0F) + (var2 ? 4.0F * var17 + var28 : 0.0F);
      float var30 = place(var1.playerX, var0.guiWidth() - var20 - 4.0F, var20, var0.guiWidth());
      float var31 = place(var1.playerY, 4.0F, var29, var0.guiHeight());
      BOX[2][0] = var30;
      BOX[2][1] = var31;
      BOX[2][2] = var20;
      BOX[2][3] = var29;
      UiTheme var32 = ThemeRenderer.getTheme();
      boolean var33 = var32 == UiTheme.RE_GLASS || var32 == UiTheme.FOX_GLASS;
      boolean var34 = var32.isFlat;
      boolean var35 = round();
      int var36 = color();
      int var37 = ThemeRenderer.getAccentSecondary();
      float var38 = rad((var33 ? 8.0F : (var34 ? 4.0F : 6.0F)) * var17);
      drawSurface(var0, var30, var31, var20, var21, var38, var17);
      float var39 = var35 ? var38 * 0.6F : 0.0F;
      Gfx.round(var0, var30, var31 + var39, 2.0F * var17, var21 - var39 * 2.0F, rad(1.0F * var17), var36);
      float var40 = 42.0F * var17;
      float var41 = var30 + 8.0F * var17;
      float var42 = var31 + (var21 - var40) / 2.0F;
      if (var16 != null && CoverArt.ready()) {
         CoverArt.draw(var0, var41, var42, var40, 1.0F);
      } else if (ThemeRenderer.isFoxGlass()) {
         float var14 = rad(5.0F * var17);
         FoxCollabArt.drawSleepingFoxCover(var0, var41, var42, var40, var14, 1.0F, var16 != null && var16.playing);
      } else {
         float var79 = rad((var33 ? 5.0F : 4.0F) * var17);
         Gfx.round(var0, var41, var42, var40, var40, var79, var33 ? ThemeRenderer.getSurfaceBg() : Col.alpha(var32.cardBgHover, 0.95F));
         if (var35) {
            Gfx.roundOutline(var0, var41, var42, var40, var40, var79, 0.6F, var33 ? ThemeRenderer.getBorder() : Col.alpha(var32.borderNormal, 0.7F));
         }

         Icons.draw(var0, "music", var41 + var40 / 2.0F, var42 + var40 / 2.0F, var40 * 0.4F, var33 ? var37 : ThemeRenderer.getTextMuted());
      }

      float var80 = var41 + var40 + 8.0F * var17;
      float var43 = var30 + var20 - 8.0F * var17 - var80;
      String var44 = var16 != null ? var16.title : Ui_tr("lyricszymu.hud.nothing");
      String var45 = var16 != null ? var16.artist : "Lyrics Zymu";
      float var46 = var19 ? 0.6F * var17 : 0.0F;
      Gfx.text(
         var0,
         Gfx.ellipsize(var44, var18, 8.4F * var17, var43 - 16.0F * var17),
         var18,
         var80,
         var42 + 1.0F * var17 + var46,
         8.4F * var17,
         ThemeRenderer.getTextPrimary()
      );
      Gfx.text(
         var0, Gfx.ellipsize(var45, var18, 7.0F * var17, var43 * 0.6F), var18, var80, var42 + 14.0F * var17 + var46, 7.0F * var17, ThemeRenderer.getTextMuted()
      );
      long var47 = var16 != null ? var16.durationMs : 0L;
      long var49 = Math.max(0L, Math.min(var47, var23));
      long var51 = Math.max(0L, var49 / 1000L);
      long var53 = var47 > 0L ? Math.max(0L, var47 / 1000L) : -1L;
      float var55 = 6.6F * var17;
      if (var51 != cachedPlayerCurSec || var53 != cachedPlayerDurSec || !var18.equals(cachedPlayerTimeFont) || Math.abs(var55 - cachedPlayerTimeSize) > 1.0E-4F
         )
       {
         if (var51 != cachedPlayerCurSec || var53 != cachedPlayerDurSec) {
            cachedPlayerCurSec = var51;
            cachedPlayerDurSec = var53;
            cachedPlayerTimeStr = fmtSec(var51) + " / " + (var53 >= 0L ? fmtSec(var53) : "--:--");
         }

         cachedPlayerTimeFont = var18;
         cachedPlayerTimeSize = var55;
         cachedPlayerTimeW = Gfx.textWidth(cachedPlayerTimeStr, var18, var55);
      }

      Gfx.text(
         var0, cachedPlayerTimeStr, var18, var30 + var20 - 8.0F * var17 - cachedPlayerTimeW, var42 + 14.4F * var17 + var46, var55, ThemeRenderer.getTextMuted()
      );
      boolean var56 = var16 != null && var16.playing;
      double var57 = Anim.seconds();

      for (int var59 = 0; var59 < 3; var59++) {
         float var13 = var56 ? 0.3F + 0.7F * (float)Math.abs(Math.sin(var57 * (3.3 + var59 * 1.9) + var59)) : 0.2F;
         EQ[var59] = Anim.approach(EQ[var59], var13, 12.0F);
         float var12 = Math.max(1.5F * var17, EQ[var59] * 7.0F * var17);
         int var60 = var33 ? Col.lerp(var36, var37, var59 / 2.0F) : var36;
         Gfx.round(var0, var30 + var20 - 15.0F * var17 + var59 * 3.0F * var17, var42 + 8.0F * var17 - var12, 2.0F * var17, var12, rad(1.0F * var17), var60);
      }

      float var78 = var30 + var20 - 8.0F * var17 - var80;
      float var77 = var42 + var40 - 5.0F * var17;
      float var81 = var47 > 0L ? (float)var49 / (float)var47 : 0.0F;
      barAnim = Anim.approach(barAnim, var81, 10.0F);
      int var61 = var33 ? ThemeRenderer.getTrackBg() : 1090519039;
      Gfx.round(var0, var80, var77, var78, 2.4F * var17, rad(1.2F * var17), var61);
      Gfx.round(var0, var80, var77, var78 * barAnim, 2.4F * var17, rad(1.2F * var17), var36);
      Gfx.round(var0, var80 + var78 * barAnim - 2.0F * var17, var77 - 0.8F * var17, 4.0F * var17, 4.0F * var17, rad(2.0F * var17), var33 ? var37 : var36);
      SEEK[0] = var80;
      SEEK[1] = var77 - 4.0F * var17;
      SEEK[2] = var78;
      SEEK[3] = 10.0F * var17;
      float var62 = var31 + var21 + 4.0F * var17;
      if (var25) {
         drawSurface(var0, var30, var62, var20, var27, var38, var17);
         Gfx.round(var0, var30, var62 + var39, 2.0F * var17, var27 - var39 * 2.0F, rad(1.0F * var17), var36);
         Lyrics.Line var63 = var22.lineAt(var23);
         if (var63 == null) {
            var63 = var22.lastStartedBefore(var23);
         }

         int var11 = var63 != null ? var63.index : -1;
         int var10 = var33 && var1.hudColorMode == 0 ? var37 : var36;
         int var9 = ThemeRenderer.getTextMuted();

         for (int var8 = 0; var8 < 3; var8++) {
            Lyrics.Line var64 = lineAt(var22, var11 + var8);
            if (var64 != null) {
               String var65 = Lyrics.show(var64.text);
               float var7 = 7.2F * var17;
               Gfx.text(
                  var0,
                  Gfx.ellipsize(var65, var18, var7, var20 - 16.0F * var17),
                  var18,
                  var30 + 8.0F * var17,
                  var62 + 5.0F * var17 + var8 * var26 + var46,
                  var7,
                  var8 == 0 ? var10 : var9
               );
            }
         }

         var62 += var27 + 4.0F * var17;
      }

      if (var2) {
         drawSurface(var0, var30, var62, var20, var28, var38, var17);
         boolean var76 = var1.hudColorMode == 0 || CoverArt.vivid() == 0;
         int var75 = var36;
         int var74 = var33 && var76 ? ThemeRenderer.getOnAccentText() : onColor(var36);
         int var82 = var15.repeat();

         for (int var73 = 0; var73 < 4; var73++) {
            float var66 = var30 + 8.0F * var17 + var73 * 18.0F * var17;
            float var67 = var62 + 2.0F * var17;
            float var71 = 16.0F * var17;
            boolean var68 = var3 >= var66 && var3 < var66 + var71 && var5 >= var67 && var5 < var67 + var71;
            boolean var87 = var73 == 3 && var82 != 0;
            if (var68 || var73 == 1 || var87) {
               int var83 = var73 == 1 ? var75 : (var87 ? Col.alpha(var36, 0.28F) : (var33 ? ThemeRenderer.getSurfaceHoverBg() : 822083583));
               Gfx.round(var0, var66, var67, var71, var71, rad(8.0F * var17), var83);
               if (var33 && var35 && var73 == 1) {
                  Gfx.roundOutline(var0, var66, var67, var71, var71, rad(8.0F * var17), 0.6F, ThemeRenderer.getReGlassCardRimTL(true));
               }
            }

            int var84 = var73 == 1 ? var74 : (var87 ? var36 : ThemeRenderer.getTextPrimary());
            String var70 = var73 == 0 ? "prev" : (var73 == 1 ? (var56 ? "pause" : "play") : (var73 == 2 ? "next" : (var82 == 1 ? "repeat_one" : "repeat")));
            Icons.draw(var0, var70, var66 + var71 / 2.0F, var67 + var71 / 2.0F, 7.0F * var17, var84);
            BTN[var73][0] = var66;
            BTN[var73][1] = var67;
            BTN[var73][2] = var71;
            BTN[var73][3] = var71;
         }

         float var85 = var30 + 8.0F * var17 + 72.0F * var17 + 6.0F * var17;
         float var88 = var30 + var20 - 10.0F * var17 - var85;
         float var90 = var62 + var28 / 2.0F - 1.2F * var17;
         Icons.draw(var0, "volume", var85 + 4.0F * var17, var90 + 1.2F * var17, 6.0F * var17, ThemeRenderer.getTextMuted());
         float var72 = AppVolume.get();
         float var86;
         float var89;
         Gfx.round(var0, var86 = var85 + 11.0F * var17, var90, var89 = var88 - 11.0F * var17, 2.4F * var17, rad(1.2F * var17), var61);
         if (var72 >= 0.0F) {
            Gfx.round(var0, var86, var90, var89 * var72, 2.4F * var17, rad(1.2F * var17), var36);
         }

         VOL[0] = var86;
         VOL[1] = var90 - 5.0F * var17;
         VOL[2] = var89;
         VOL[3] = 12.0F * var17;
      }
   }

   private static Lyrics.Line lineAt(Lyrics var0, int var1) {
      return var1 >= 0 && var0.lines != null && var1 < var0.lines.size() ? var0.lines.get(var1) : null;
   }

   private static String fmtSec(long var0) {
      long var2 = var0 % 60L;
      return var0 / 60L + (var2 < 10L ? ":0" : ":") + var2;
   }

   private static String Ui_tr(String var0) {
      return I18n.get(var0, NO_ARGS);
   }

   public static boolean press(double var0, double var2, int var4) {
      LZConfig var5 = ConfigManager.get();
      if (var5.enabled && var4 == 0) {
         MediaManager var6 = MediaManager.get();
         if (var5.hudPlayer) {
            for (int var7 = 0; var7 < 4; var7++) {
               if (Gfx_inside(var0, var2, BTN[var7])) {
                  switch (var7) {
                     case 0:
                        var6.previous();
                        break;
                     case 1:
                        var6.playPause();
                        break;
                     case 2:
                        var6.next();
                        break;
                     default:
                        var6.cycleRepeat();
                  }

                  UiSounds.play(UiSounds.CLICK, 1.0F);
                  return true;
               }
            }

            Track var10 = var6.track();
            if (var10 != null && var10.durationMs > 0L && Gfx_inside(var0, var2, SEEK)) {
               var6.seek((long)(Math.max(0.0, Math.min(1.0, (var0 - SEEK[0]) / SEEK[2])) * var10.durationMs));
               return true;
            }

            if (Gfx_inside(var0, var2, VOL)) {
               volDrag = true;
               AppVolume.set((float)Math.max(0.0, Math.min(1.0, (var0 - VOL[0]) / VOL[2])));
               return true;
            }
         }

         if (chatOpen() && var5.streamQuickToggleButton && StreamBridgeManager.get().isActivated()) {
            if (BOX_STREAM_TOGGLE[2] > 1.0F && Gfx_inside(var0, var2, BOX_STREAM_TOGGLE)) {
               var5.streamBridgeEnabled = !var5.streamBridgeEnabled;
               ConfigManager.save();
               if (!var5.streamBridgeEnabled) {
                  StreamHudRenderer.clearAll();
               }

               UiSounds.play(var5.streamBridgeEnabled ? UiSounds.TOGGLE_ON : UiSounds.TOGGLE_OFF, 1.0F);
               return true;
            }

            if (BOX_STREAM_GEAR[2] > 1.0F && Gfx_inside(var0, var2, BOX_STREAM_GEAR)) {
               Minecraft var12 = Minecraft.getInstance();
               var12.setScreen(new DynamicNotchStreamScreen());
               UiSounds.play(UiSounds.CLICK, 1.08F);
               return true;
            }
         }

         if (CornerLzBadge.handleClick(var0, var2, var4)) {
            return true;
         } else {
            boolean var11 = Minecraft.getInstance().screen instanceof HudEditorScreen;

            for (int var8 = 9; var8 >= 0; var8--) {
               if (var8 < 3 || var8 > 5 || var5.streamBridgeEnabled || var11) {
                  float[] var9 = boxAt(var8);
                  if (!(var9[2] <= 1.0F) && !(var9[3] <= 1.0F) && (on(var5, var8) || var11) && Gfx_inside(var0, var2, var9)) {
                     dragging = var8;
                     grabX = var0 - var9[0];
                     grabY = var2 - var9[1];
                     return true;
                  }
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean drag(double var0, double var2) {
      if (volDrag) {
         AppVolume.set((float)Math.max(0.0, Math.min(1.0, (var0 - VOL[0]) / VOL[2])));
         return true;
      } else if (dragging < 0) {
         return false;
      } else {
         Minecraft var4 = Minecraft.getInstance();
         float var5 = var4.getWindow().getGuiScaledWidth();
         float var6 = var4.getWindow().getGuiScaledHeight();
         float[] var7 = boxAt(dragging);
         double var8 = var0 - grabX;
         double var10 = var2 - grabY;
         if (Math.abs(var8 + var7[2] / 2.0F - var5 / 2.0F) < 5.0) {
            var8 = var5 / 2.0F - var7[2] / 2.0F;
         }

         float var12 = (float)Math.max(0.0, Math.min(1.0, var8 / var5));
         float var13 = (float)Math.max(0.0, Math.min(1.0, var10 / var6));
         LZConfig var14 = ConfigManager.get();
         switch (dragging) {
            case 0:
               var14.keysX = var12;
               var14.keysY = var13;
               break;
            case 1:
               var14.cpsX = var12;
               var14.cpsY = var13;
               break;
            case 2:
               var14.playerX = var12;
               var14.playerY = var13;
               break;
            case 3:
               var14.streamChatX = var12;
               var14.streamChatY = var13;
               break;
            case 4:
               var14.streamAlertX = var12;
               var14.streamAlertY = var13;
               break;
            case 5:
               var14.streamRequesterX = var12;
               var14.streamRequesterY = var13;
               break;
            case 6:
            default:
               var14.extraHudX = var12;
               var14.extraHudY = var13;
               break;
            case 7:
               var14.extraHudStatusX = var12;
               var14.extraHudStatusY = var13;
               break;
            case 8:
               var14.extraHudArmorX = var12;
               var14.extraHudArmorY = var13;
               break;
            case 9:
               var14.lzBadgeX = var12;
               var14.lzBadgeY = var13;
         }

         return true;
      }
   }

   public static boolean release() {
      boolean var0 = dragging >= 0 || volDrag;
      dragging = -1;
      volDrag = false;
      if (var0) {
         ConfigManager.save();
      }

      return var0;
   }

   public static boolean scroll(double var0, double var2, double var4) {
      LZConfig var6 = ConfigManager.get();
      boolean var7 = Minecraft.getInstance().screen instanceof HudEditorScreen;

      for (int var8 = 8; var8 >= 0; var8--) {
         float[] var9 = boxAt(var8);
         if (!(var9[2] <= 1.0F) && !(var9[3] <= 1.0F) && (on(var6, var8) || var7) && Gfx_inside(var0, var2, var9)) {
            float var10 = (float)var4 * 0.05F;
            switch (var8) {
               case 0:
                  var6.keysScale = Math.max(0.5F, Math.min(2.5F, var6.keysScale + var10));
                  break;
               case 1:
                  var6.cpsScale = Math.max(0.5F, Math.min(2.5F, var6.cpsScale + var10));
                  break;
               case 2:
                  var6.playerScale = Math.max(0.5F, Math.min(2.0F, var6.playerScale + var10));
                  break;
               case 3:
                  var6.streamChatScale = Math.max(0.5F, Math.min(2.0F, var6.streamChatScale + var10));
                  break;
               case 4:
                  var6.streamAlertScale = Math.max(0.5F, Math.min(2.0F, var6.streamAlertScale + var10));
                  break;
               case 5:
                  var6.streamRequesterScale = Math.max(0.5F, Math.min(2.0F, var6.streamRequesterScale + var10));
                  break;
               default:
                  var6.extraHudScale = Math.max(0.5F, Math.min(2.0F, var6.extraHudScale + var10));
            }

            ConfigManager.save();
            return true;
         }
      }

      return false;
   }

   public static void resetPositions() {
      LZConfig var0 = ConfigManager.get();
      LZConfig var1 = new LZConfig();
      var0.keysX = var1.keysX;
      var0.keysY = var1.keysY;
      var0.cpsX = var1.cpsX;
      var0.cpsY = var1.cpsY;
      var0.playerX = var1.playerX;
      var0.playerY = var1.playerY;
      var0.keysScale = var1.keysScale;
      var0.cpsScale = var1.cpsScale;
      var0.playerScale = var1.playerScale;
      var0.extraHudX = var1.extraHudX;
      var0.extraHudY = var1.extraHudY;
      var0.extraHudStatusX = var1.extraHudStatusX;
      var0.extraHudStatusY = var1.extraHudStatusY;
      var0.extraHudArmorX = var1.extraHudArmorX;
      var0.extraHudArmorY = var1.extraHudArmorY;
      var0.extraHudScale = var1.extraHudScale;
      var0.lzBadgeX = var1.lzBadgeX;
      var0.lzBadgeY = var1.lzBadgeY;
      var0.streamChatX = var1.streamChatX;
      var0.streamChatY = var1.streamChatY;
      var0.streamChatScale = var1.streamChatScale;
      var0.streamAlertX = var1.streamAlertX;
      var0.streamAlertY = var1.streamAlertY;
      var0.streamAlertScale = var1.streamAlertScale;
      var0.streamRequesterX = var1.streamRequesterX;
      var0.streamRequesterY = var1.streamRequesterY;
      var0.streamRequesterScale = var1.streamRequesterScale;
      var0.streamHudOpacity = var1.streamHudOpacity;
   }

   public static void init() {
      ScreenEvents.AFTER_INIT
         .register(
            (AfterInit)(var0, var1, var2, var3) -> {
               if (var1 instanceof PauseScreen) {
                  ScreenEvents.afterRender(var1)
                     .register((AfterRender)(var0x, var1x, var2x, var3x, var4) -> CornerLzBadge.renderPauseOverlay(var1x, var2x, var3x));
                  ScreenMouseEvents.allowMouseClick(var1)
                     .register((AllowMouseClick)(var0x, var1x) -> !CornerLzBadge.handleClick(var1x.x(), var1x.y(), var1x.button()));
               } else if (var1 instanceof ChatScreen) {
                  ScreenMouseEvents.allowMouseClick(var1).register((AllowMouseClick)(var0x, var1x) -> !press(var1x.x(), var1x.y(), var1x.button()));
                  ScreenMouseEvents.allowMouseDrag(var1).register((AllowMouseDrag)(var0x, var1x, var2x, var4) -> !drag(var1x.x(), var1x.y()));
                  ScreenMouseEvents.allowMouseRelease(var1).register((AllowMouseRelease)(var0x, var1x) -> !release());
                  ScreenMouseEvents.allowMouseScroll(var1).register((AllowMouseScroll)(var0x, var1x, var3x, var5, var7) -> !scroll(var1x, var3x, var7));
               }
            }
         );
   }

   static {
      float var0 = 0.0F;

      for (ExtraHud.Key[] var4 : ROWS) {
         float var5 = 0.0F;

         for (ExtraHud.Key var9 : var4) {
            var5 += var9.w * 13.0F + 2.0F;
         }

         var0 = Math.max(var0, var5 - 2.0F);
      }

      KEYS_UNIT_W = var0;
      KEY_ANIM = new float[64];
      EQ = new float[3];
      SEEK = new float[4];
      VOL = new float[4];
      BTN = new float[4][4];
      dragging = -1;
   }

   private record Key(String label, int code, float w) {
   }
}
