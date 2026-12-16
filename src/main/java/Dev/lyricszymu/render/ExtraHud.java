package Dev.lyricszymu.render;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.CoverArt;
import Dev.lyricszymu.gui.HudEditorScreen;
import Dev.lyricszymu.gui.Icons;
import Dev.lyricszymu.gui.UiSounds;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.media.AppVolume;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.media.Track;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import java.util.ArrayDeque;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseClick;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseDrag;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseRelease;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseScroll;
import net.minecraft.class_1074;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3675;
import net.minecraft.class_408;
import net.minecraft.class_9779;
import org.lwjgl.glfw.GLFW;

public final class ExtraHud {
   public static final int KEYS = 0;
   public static final int CPS = 1;
   public static final int PLAYER = 2;
   static final float[][] BOX = new float[3][4];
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
   private static final float[] KEY_ANIM = new float[64];
   private static float mouseL;
   private static float mouseR;
   private static float barAnim;
   private static final float[] EQ = new float[3];
   private static final float[] SEEK = new float[4];
   private static final float[] VOL = new float[4];
   private static final float[][] BTN = new float[4][4];
   static int dragging = -1;
   private static double grabX;
   private static double grabY;
   private static boolean volDrag;
   private static final int LG_GLASS_TOP = 1477651271;
   private static final int LG_GLASS_BOT = 1174868256;
   private static final int LG_GLASS_FLAT = 1644961334;
   private static final int LG_RIM_TL = 2063597567;
   private static final int LG_RIM_TR = 1488643837;
   private static final int LG_RIM_BL = 779998204;
   private static final int LG_RIM_BR = 385875967;
   private static final int LG_KEY_ACTIVE = -1006467897;
   private static final int LG_SUB_TEXT = -589107462;
   private static final int LG_MUTED_TEXT = -994384131;
   private static final int LG_TRACK_BG = 1018881789;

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
      LZConfig var0 = ConfigManager.get();
      if (var0.hudColorMode == 1) {
         int var1 = CoverArt.vivid();
         if (var1 != 0) {
            return var1 | 0xFF000000;
         }
      }

      return ThemeRenderer.getAccent() | 0xFF000000;
   }

   static int bg() {
      if (!round()) {
         return -1879048192;
      } else {
         UiTheme var0 = ThemeRenderer.getTheme();
         if (var0 == UiTheme.LIQUID_GLASS) {
            return 1644961334;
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

   private static void drawSurface(class_332 var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      UiTheme var7 = ThemeRenderer.getTheme();
      boolean var8 = round();
      boolean var9 = Gfx.isUltraPerf();
      if (!var8) {
         int var12 = var7 == UiTheme.LIQUID_GLASS ? 1644961334 : (var7 == UiTheme.MINIMALIST_LITE ? Col.alpha(var7.panelBg, 0.92F) : -1879048192);
         Gfx.rect(var0, var1, var2, var3, var4, var12);
         if (var7 == UiTheme.LIQUID_GLASS || var7 == UiTheme.MINIMALIST_LITE) {
            Gfx.roundOutline(var0, var1, var2, var3, var4, 0.0F, 0.7F, var7 == UiTheme.LIQUID_GLASS ? 1488643837 : var7.borderNormal);
         }
      } else if (var7 == UiTheme.LIQUID_GLASS) {
         if (var9) {
            Gfx.round(var0, var1, var2, var3, var4, var5, 1644961334);
            Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.8F, 1488643837);
         } else {
            Gfx.roundGradient(var0, var1, var2, var3, var4, var5, 1477651271, 1174868256);
            float var11 = Math.min(var4 * 0.42F, 14.0F * Math.max(0.6F, var6));
            if (var3 > 12.0F && var11 > 3.0F) {
               Gfx.roundGradient(var0, var1 + 0.9F, var2 + 0.7F, var3 - 1.8F, var11, Math.max(2.0F, var5 - 1.0F), 654311423, 16777215);
            }

            Gfx.roundOutlineSpecular(var0, var1, var2, var3, var4, var5, 0.95F, 2063597567, 1488643837, 779998204, 385875967);
         }
      } else if (var7 == UiTheme.MINIMALIST_LITE) {
         float var10 = Math.min(var5, 4.0F * var6);
         Gfx.round(var0, var1, var2, var3, var4, var10, Col.alpha(var7.panelBg, 0.92F));
         Gfx.roundOutline(var0, var1, var2, var3, var4, var10, 0.65F, var7.borderNormal);
      } else {
         if (var9) {
            Gfx.round(var0, var1, var2, var3, var4, var5, Col.alpha(var7.panelBg, 0.94F));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.7F, Col.alpha(var7.borderNormal, 0.85F));
         } else {
            Gfx.roundGradient(var0, var1, var2, var3, var4, var5, Col.alpha(var7.panelBg, 0.94F), Col.alpha(var7.panelBgBottom, 0.96F));
            Gfx.roundOutline(var0, var1, var2, var3, var4, var5, 0.75F, Col.alpha(var7.borderNormal, 0.85F));
         }
      }
   }

   static boolean chatOpen() {
      return class_310.method_1551().field_1755 instanceof class_408;
   }

   static void countClicks() {
      class_310 var0 = class_310.method_1551();
      long var1 = var0.method_22683().method_4490();
      boolean var3 = var0.field_1755 == null && GLFW.glfwGetMouseButton(var1, 0) == 1;
      boolean var4 = var0.field_1755 == null && GLFW.glfwGetMouseButton(var1, 1) == 1;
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

   public static void render(class_332 var0, class_9779 var1) {
      class_310 var2 = class_310.method_1551();
      LZConfig var3 = ConfigManager.get();
      if (var3.enabled && var2.field_1687 != null && var2.field_1724 != null && !var2.field_1690.field_1842 && !Hud.hideForScreenshot) {
         if (var3.hudKeys || var3.hudCps || var3.hudPlayer) {
            Anim.frame();
            countClicks();
            double var4 = var2.field_1729.method_68879(var2.method_22683());
            double var6 = var2.field_1729.method_68883(var2.method_22683());
            boolean var8 = chatOpen();
            if (var3.hudKeys) {
               keys(var0, var3, var8);
            }

            if (var3.hudCps) {
               cps(var0, var3);
            }

            if (var3.hudPlayer) {
               player(var0, var3, var8, var4, var6);
            }

            if (var8) {
               boolean var9 = ThemeRenderer.isLiquidGlass();

               for (int var10 = 0; var10 < 3; var10++) {
                  if (on(var3, var10)) {
                     float[] var11 = BOX[var10];
                     boolean var12 = Gfx_inside(var4, var6, var11);
                     int var13 = var9 ? 2008737533 : 1442840575;
                     Gfx.roundOutline(
                        var0,
                        var11[0] - 2.0F,
                        var11[1] - 2.0F,
                        var11[2] + 4.0F,
                        var11[3] + 4.0F,
                        rad(6.0F),
                        0.8F,
                        Col.alpha(!var12 && dragging != var10 ? var13 : color(), 1.0F)
                     );
                  }
               }
            }
         }
      }
   }

   public static void renderPreview(class_332 var0, double var1, double var3) {
      LZConfig var5 = ConfigManager.get();
      countClicks();
      keys(var0, var5, true);
      cps(var0, var5);
      player(var0, var5, true, var1, var3);
   }

   static boolean on(LZConfig var0, int var1) {
      return var1 == 0 ? var0.hudKeys : (var1 == 1 ? var0.hudCps : var0.hudPlayer);
   }

   static boolean Gfx_inside(double var0, double var2, float[] var4) {
      return var0 >= var4[0] && var0 < var4[0] + var4[2] && var2 >= var4[1] && var2 < var4[1] + var4[3];
   }

   private static float place(float var0, float var1, float var2, float var3) {
      float var4 = var0 < 0.0F ? var1 : var0 * var3;
      return Math.max(1.0F, Math.min(var3 - var2 - 1.0F, var4));
   }

   static void keys(class_332 var0, LZConfig var1, boolean var2) {
      class_310 var3 = class_310.method_1551();
      float var4 = var1.keysScale;
      float var5 = 13.0F * var4;
      float var6 = 2.0F * var4;
      float var7 = 0.0F;

      for (ExtraHud.Key[] var11 : ROWS) {
         float var12 = 0.0F;

         for (ExtraHud.Key var16 : var11) {
            var12 += var16.w * var5 + var6;
         }

         var7 = Math.max(var7, var12 - var6);
      }

      float var48 = ROWS.length * (var5 + var6) - var6;
      float var49 = 19.0F * var4;
      float var50 = 3.0F * (var5 + var6);
      float var51 = var7 + 6.0F * var4 + var49;
      float var52 = place(var1.keysX, 4.0F, var51, var0.method_51421());
      float var53 = place(var1.keysY, 16.0F, var48, var0.method_51443());
      BOX[0] = new float[]{var52, var53, var51, var48};
      long var54 = var3.method_22683().method_4490();
      boolean var55 = var3.field_1755 == null || var2;
      int var17 = color();
      String var18 = font();
      UiTheme var19 = ThemeRenderer.getTheme();
      boolean var20 = var19 == UiTheme.LIQUID_GLASS;
      boolean var21 = var19.isFlat;
      boolean var22 = round();
      boolean var23 = var1.hudColorMode == 0 || CoverArt.vivid() == 0;
      int var24 = !var22
         ? (var20 ? 1644961334 : -1879048192)
         : (var20 ? 1410344256 : (var21 ? Col.alpha(var19.cardBg, 0.92F) : Col.alpha(var19.cardBg, 0.94F)));
      int var25 = var20 && var23 ? -1006467897 : var17;
      int var26 = var20 ? 1622861565 : (var21 ? var19.borderNormal : Col.alpha(var19.borderNormal, 0.7F));
      int var27 = var20 ? -385875969 : Col.alpha(var17, 0.92F);
      int var28 = var20 ? -1 : var19.textPrimary;
      int var29 = var20 && var23 ? -1 : onColor(var25);
      float var30 = rad((var20 ? 3.5F : (var21 ? 2.0F : 3.0F)) * var4);
      int var31 = 0;
      float var32 = var53;

      for (ExtraHud.Key[] var36 : ROWS) {
         float var37 = var52;

         for (ExtraHud.Key var41 : var36) {
            float var42 = var41.w * var5;
            boolean var43 = var55 && class_3675.method_15987(var3.method_22683(), var41.code);
            KEY_ANIM[var31] = Anim.approach(KEY_ANIM[var31], var43 ? 1.0F : 0.0F, var43 ? 30.0F : 10.0F);
            float var44 = KEY_ANIM[var31];
            int var45 = Col.lerp(var24, var25, var44);
            Gfx.round(var0, var37, var32, var42, var5, var30, var45);
            if (var22) {
               int var46 = var44 > 0.02F ? Col.lerp(var26, var27, var44) : var26;
               Gfx.roundOutline(var0, var37, var32, var42, var5, var30, var20 ? 0.65F : 0.55F, var46);
            }

            if (!var41.label.isEmpty()) {
               float var67 = (var41.label.length() > 1 ? 5.4F : 7.0F) * var4;
               int var47 = Col.lerp(var28, var29, var44);
               Gfx.textCentered(
                  var0,
                  var41.label,
                  var18,
                  var37 + var42 / 2.0F,
                  var32 + (var5 - var67) / 2.0F + (var18.equals("minecraft") ? 0.6F * var4 : 0.0F),
                  var67,
                  var47
               );
            }

            var37 += var42 + var6;
            var31++;
         }

         var32 += var5 + var6;
      }

      float var56 = var52 + var7 + 6.0F * var4;
      float var57 = var53 + (var48 - var50) / 2.0F;
      boolean var58 = var55 && GLFW.glfwGetMouseButton(var54, 0) == 1;
      boolean var59 = var55 && GLFW.glfwGetMouseButton(var54, 1) == 1;
      mouseL = Anim.approach(mouseL, var58 ? 1.0F : 0.0F, var58 ? 30.0F : 10.0F);
      mouseR = Anim.approach(mouseR, var59 ? 1.0F : 0.0F, var59 ? 30.0F : 10.0F);
      float var60 = rad(var21 ? Math.min(4.0F * var4, var49 / 2.0F) : var49 / 2.0F);
      drawSurface(var0, var56, var57, var49, var50, var60, var4);
      float var61 = var50 * 0.42F;
      int var62 = (int)Math.floor(var56);
      int var63 = (int)Math.floor(var57);
      if (mouseL > 0.01F) {
         var0.method_44379(var62, var63, (int)Math.ceil(var56 + var49 / 2.0F - 0.6F * var4), (int)Math.ceil(var57 + var61));
         Gfx.round(var0, var56, var57, var49, var50, var60, Col.alpha(var25, mouseL * 0.85F));
         var0.method_44380();
      }

      if (mouseR > 0.01F) {
         var0.method_44379((int)Math.floor(var56 + var49 / 2.0F + 0.6F * var4), var63, (int)Math.ceil(var56 + var49), (int)Math.ceil(var57 + var61));
         Gfx.round(var0, var56, var57, var49, var50, var60, Col.alpha(var25, mouseR * 0.85F));
         var0.method_44380();
      }

      int var64 = var20 ? 1488643837 : (var21 ? var19.borderNormal : 1174405119);
      Gfx.rect(var0, var56 + var49 / 2.0F - 0.5F * var4, var57 + 2.0F * var4, 1.0F * var4, var61 - 2.0F * var4, var64);
      Gfx.rect(var0, var56 + 3.0F * var4, var57 + var61, var49 - 6.0F * var4, 0.8F * var4, var64);
      int var65 = var20 ? -2146021789 : Col.alpha(var19.cardBgHover, 0.95F);
      float var66 = rad(1.8F * var4);
      Gfx.round(var0, var56 + var49 / 2.0F - 1.8F * var4, var57 + var61 * 0.3F, 3.6F * var4, var61 * 0.4F, var66, var65);
      if (var22) {
         Gfx.roundOutline(
            var0,
            var56 + var49 / 2.0F - 1.8F * var4,
            var57 + var61 * 0.3F,
            3.6F * var4,
            var61 * 0.4F,
            var66,
            0.5F,
            var20 ? -2001017091 : Col.alpha(var17, 0.65F)
         );
      }
   }

   static void cps(class_332 var0, LZConfig var1) {
      float var2 = var1.cpsScale;
      String var3 = font();
      float var4 = 8.0F * var2;
      String var5 = Integer.toString(LEFT.size());
      String var6 = Integer.toString(RIGHT.size());
      String var7 = "  |  ";
      String var8 = "  CPS";
      float var9 = Gfx.textWidth(var5 + var7 + var6 + var8, var3, var4) + 14.0F * var2;
      float var10 = 15.0F * var2;
      float var11 = place(var1.cpsX, (var0.method_51421() - var9) / 2.0F, var9, var0.method_51421());
      float var12 = place(var1.cpsY, var0.method_51443() - 74.0F, var10, var0.method_51443());
      BOX[1] = new float[]{var11, var12, var9, var10};
      UiTheme var13 = ThemeRenderer.getTheme();
      boolean var14 = var13 == UiTheme.LIQUID_GLASS;
      float var15 = rad(var13 == UiTheme.MINIMALIST_LITE ? 4.0F * var2 : var10 / 2.0F);
      drawSurface(var0, var11, var12, var9, var10, var15, var2);
      int var16 = color();
      float var17 = var11 + 7.0F * var2;
      float var18 = var12 + (var10 - var4) / 2.0F + (var3.equals("minecraft") ? 0.8F * var2 : 0.0F);
      var17 += Gfx.text(var0, var5, var3, var17, var18, var4, var13.textPrimary);
      var17 += Gfx.text(var0, var7, var3, var17, var18, var4, var14 ? -994384131 : var13.textMuted);
      var17 += Gfx.text(var0, var6, var3, var17, var18, var4, var13.textPrimary);
      Gfx.text(var0, var8, var3, var17, var18, var4, var16);
   }

   static void player(class_332 var0, LZConfig var1, boolean var2, double var3, double var5) {
      MediaManager var7 = MediaManager.get();
      Track var8 = var7.track();
      float var9 = var1.playerScale;
      String var10 = font();
      boolean var11 = var10.equals("minecraft");
      float var12 = 190.0F * var9;
      float var13 = 56.0F * var9;
      Lyrics var14 = var7.lyrics();
      long var15 = var7.position();
      boolean var17 = var1.hudPlayerLyrics && var14 != null && var1.lyricsOn;
      float var18 = 11.0F * var9;
      float var19 = var17 ? var18 * 3.0F + 10.0F * var9 : 0.0F;
      float var20 = var2 ? 20.0F * var9 : 0.0F;
      float var21 = var13 + (var17 ? 4.0F * var9 + var19 : 0.0F) + (var2 ? 4.0F * var9 + var20 : 0.0F);
      float var22 = place(var1.playerX, var0.method_51421() - var12 - 4.0F, var12, var0.method_51421());
      float var23 = place(var1.playerY, 4.0F, var21, var0.method_51443());
      BOX[2] = new float[]{var22, var23, var12, var21};
      UiTheme var24 = ThemeRenderer.getTheme();
      boolean var25 = var24 == UiTheme.LIQUID_GLASS;
      boolean var26 = var24.isFlat;
      boolean var27 = round();
      int var28 = color();
      int var29 = var24.accentSecondary;
      float var30 = rad((var25 ? 8.0F : (var26 ? 4.0F : 6.0F)) * var9);
      drawSurface(var0, var22, var23, var12, var13, var30, var9);
      float var31 = var27 ? var30 * 0.6F : 0.0F;
      Gfx.round(var0, var22, var23 + var31, 2.0F * var9, var13 - var31 * 2.0F, rad(1.0F * var9), var28);
      float var32 = 42.0F * var9;
      float var33 = var22 + 8.0F * var9;
      float var34 = var23 + (var13 - var32) / 2.0F;
      if (var8 != null && CoverArt.ready()) {
         CoverArt.draw(var0, var33, var34, var32, 1.0F);
      } else {
         float var35 = rad((var25 ? 5.0F : 4.0F) * var9);
         Gfx.round(var0, var33, var34, var32, var32, var35, var25 ? 1310077522 : Col.alpha(var24.cardBgHover, 0.95F));
         if (var27) {
            Gfx.roundOutline(var0, var33, var34, var32, var32, var35, 0.6F, var25 ? 1438312189 : Col.alpha(var24.borderNormal, 0.7F));
         }

         Icons.draw(var0, "music", var33 + var32 / 2.0F, var34 + var32 / 2.0F, var32 * 0.4F, var25 ? var29 : var24.textMuted);
      }

      float var66 = var33 + var32 + 8.0F * var9;
      float var36 = var22 + var12 - 8.0F * var9 - var66;
      String var37 = var8 != null ? var8.title : Ui_tr("lyricszymu.hud.nothing");
      String var38 = var8 != null ? var8.artist : "Lyrics Zymu";
      float var39 = var11 ? 0.6F * var9 : 0.0F;
      Gfx.text(var0, Gfx.ellipsize(var37, var10, 8.4F * var9, var36 - 16.0F * var9), var10, var66, var34 + 1.0F * var9 + var39, 8.4F * var9, var24.textPrimary);
      Gfx.text(
         var0,
         Gfx.ellipsize(var38, var10, 7.0F * var9, var36 * 0.6F),
         var10,
         var66,
         var34 + 14.0F * var9 + var39,
         7.0F * var9,
         var25 ? -589107462 : var24.textMuted
      );
      long var40 = var8 != null ? var8.durationMs : 0L;
      long var42 = Math.max(0L, Math.min(var40, var15));
      String var44 = fmt(var42) + " / " + (var40 > 0L ? fmt(var40) : "--:--");
      float var45 = Gfx.textWidth(var44, var10, 6.6F * var9);
      Gfx.text(var0, var44, var10, var22 + var12 - 8.0F * var9 - var45, var34 + 14.4F * var9 + var39, 6.6F * var9, var25 ? -994384131 : var24.textMuted);
      boolean var46 = var8 != null && var8.playing;
      double var47 = Anim.seconds();

      for (int var49 = 0; var49 < 3; var49++) {
         float var50 = var46 ? 0.3F + 0.7F * (float)Math.abs(Math.sin(var47 * (3.3 + var49 * 1.9) + var49)) : 0.2F;
         EQ[var49] = Anim.approach(EQ[var49], var50, 12.0F);
         float var51 = Math.max(1.5F * var9, EQ[var49] * 7.0F * var9);
         int var52 = var25 ? Col.lerp(var28, var29, var49 / 2.0F) : var28;
         Gfx.round(var0, var22 + var12 - 15.0F * var9 + var49 * 3.0F * var9, var34 + 8.0F * var9 - var51, 2.0F * var9, var51, rad(1.0F * var9), var52);
      }

      float var67 = var66;
      float var68 = var22 + var12 - 8.0F * var9 - var66;
      float var69 = var34 + var32 - 5.0F * var9;
      float var70 = var40 > 0L ? (float)var42 / (float)var40 : 0.0F;
      barAnim = Anim.approach(barAnim, var70, 10.0F);
      int var53 = var25 ? 1018881789 : 1090519039;
      Gfx.round(var0, var67, var69, var68, 2.4F * var9, rad(1.2F * var9), var53);
      Gfx.round(var0, var67, var69, var68 * barAnim, 2.4F * var9, rad(1.2F * var9), var28);
      Gfx.round(var0, var67 + var68 * barAnim - 2.0F * var9, var69 - 0.8F * var9, 4.0F * var9, 4.0F * var9, rad(2.0F * var9), var25 ? var29 : var28);
      SEEK[0] = var67;
      SEEK[1] = var69 - 4.0F * var9;
      SEEK[2] = var68;
      SEEK[3] = 10.0F * var9;
      float var54 = var23 + var13 + 4.0F * var9;
      if (var17) {
         drawSurface(var0, var22, var54, var12, var19, var30, var9);
         Gfx.round(var0, var22, var54 + var31, 2.0F * var9, var19 - var31 * 2.0F, rad(1.0F * var9), var28);
         Lyrics.Line var55 = var14.lineAt(var15);
         if (var55 == null) {
            var55 = var14.lastStartedBefore(var15);
         }

         int var56 = var55 != null ? var55.index : -1;
         int var57 = var25 && var1.hudColorMode == 0 ? var29 : var28;
         int var58 = var25 ? -589107462 : var24.textMuted;

         for (int var59 = 0; var59 < 3; var59++) {
            Lyrics.Line var60 = lineAt(var14, var56 + var59);
            if (var60 != null) {
               String var61 = Lyrics.show(var60.text);
               float var62 = 7.2F * var9;
               Gfx.text(
                  var0,
                  Gfx.ellipsize(var61, var10, var62, var12 - 16.0F * var9),
                  var10,
                  var22 + 8.0F * var9,
                  var54 + 5.0F * var9 + var59 * var18 + var39,
                  var62,
                  var59 == 0 ? var57 : var58
               );
            }
         }

         var54 += var19 + 4.0F * var9;
      }

      if (var2) {
         drawSurface(var0, var22, var54, var12, var20, var30, var9);
         String[] var71 = new String[]{"prev", var46 ? "pause" : "play", "next", var7.repeat() == 1 ? "repeat_one" : "repeat"};
         boolean var72 = var1.hudColorMode == 0 || CoverArt.vivid() == 0;
         int var73 = var25 && var72 ? -1006467897 : var28;
         int var74 = var25 && var72 ? -1 : onColor(var73);

         for (int var75 = 0; var75 < 4; var75++) {
            float var78 = var22 + 8.0F * var9 + var75 * 18.0F * var9;
            float var81 = var54 + 2.0F * var9;
            float var83 = 16.0F * var9;
            boolean var63 = var3 >= var78 && var3 < var78 + var83 && var5 >= var81 && var5 < var81 + var83;
            boolean var64 = var75 == 3 && var7.repeat() != 0;
            if (var63 || var75 == 1 || var64) {
               int var65 = var75 == 1 ? var73 : (var64 ? Col.alpha(var28, 0.28F) : (var25 ? 951772925 : 822083583));
               Gfx.round(var0, var78, var81, var83, var83, rad(8.0F * var9), var65);
               if (var25 && var27 && var75 == 1) {
                  Gfx.roundOutline(var0, var78, var81, var83, var83, rad(8.0F * var9), 0.6F, -1711276033);
               }
            }

            int var85 = var75 == 1 ? var74 : (var64 ? var28 : var24.textPrimary);
            Icons.draw(var0, var71[var75], var78 + var83 / 2.0F, var81 + var83 / 2.0F, 7.0F * var9, var85);
            BTN[var75][0] = var78;
            BTN[var75][1] = var81;
            BTN[var75][2] = var83;
            BTN[var75][3] = var83;
         }

         float var76 = var22 + 8.0F * var9 + 72.0F * var9 + 6.0F * var9;
         float var79 = var22 + var12 - 10.0F * var9 - var76;
         float var82 = var54 + var20 / 2.0F - 1.2F * var9;
         Icons.draw(var0, "volume", var76 + 4.0F * var9, var82 + 1.2F * var9, 6.0F * var9, var25 ? -994384131 : var24.textMuted);
         float var84 = AppVolume.get();
         var76 += 11.0F * var9;
         var79 -= 11.0F * var9;
         Gfx.round(var0, var76, var82, var79, 2.4F * var9, rad(1.2F * var9), var53);
         if (var84 >= 0.0F) {
            Gfx.round(var0, var76, var82, var79 * var84, 2.4F * var9, rad(1.2F * var9), var28);
         }

         VOL[0] = var76;
         VOL[1] = var82 - 5.0F * var9;
         VOL[2] = var79;
         VOL[3] = 12.0F * var9;
      }
   }

   private static Lyrics.Line lineAt(Lyrics var0, int var1) {
      return var1 >= 0 && var0.lines != null && var1 < var0.lines.size() ? var0.lines.get(var1) : null;
   }

   private static String fmt(long var0) {
      long var2 = Math.max(0L, var0 / 1000L);
      return var2 / 60L + ":" + String.format("%02d", var2 % 60L);
   }

   private static String Ui_tr(String var0) {
      return class_1074.method_4662(var0, new Object[0]);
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

            Track var8 = var6.track();
            if (var8 != null && var8.durationMs > 0L && Gfx_inside(var0, var2, SEEK)) {
               var6.seek((long)(Math.max(0.0, Math.min(1.0, (var0 - SEEK[0]) / SEEK[2])) * var8.durationMs));
               return true;
            }

            if (Gfx_inside(var0, var2, VOL)) {
               volDrag = true;
               AppVolume.set((float)Math.max(0.0, Math.min(1.0, (var0 - VOL[0]) / VOL[2])));
               return true;
            }
         }

         for (int var9 = 2; var9 >= 0; var9--) {
            if ((on(var5, var9) || class_310.method_1551().field_1755 instanceof HudEditorScreen) && Gfx_inside(var0, var2, BOX[var9])) {
               dragging = var9;
               grabX = var0 - BOX[var9][0];
               grabY = var2 - BOX[var9][1];
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean drag(double var0, double var2) {
      if (volDrag) {
         AppVolume.set((float)Math.max(0.0, Math.min(1.0, (var0 - VOL[0]) / VOL[2])));
         return true;
      }

      if (dragging < 0) {
         return false;
      }

      class_310 var4 = class_310.method_1551();
      float var5 = var4.method_22683().method_4486();
      float var6 = var4.method_22683().method_4502();
      float[] var7 = BOX[dragging];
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
         default:
            var14.playerX = var12;
            var14.playerY = var13;
      }

      return true;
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

      for (int var7 = 2; var7 >= 0; var7--) {
         if ((on(var6, var7) || class_310.method_1551().field_1755 instanceof HudEditorScreen) && Gfx_inside(var0, var2, BOX[var7])) {
            float var8 = (float)var4 * 0.05F;
            switch (var7) {
               case 0:
                  var6.keysScale = Math.max(0.5F, Math.min(2.5F, var6.keysScale + var8));
                  break;
               case 1:
                  var6.cpsScale = Math.max(0.5F, Math.min(2.5F, var6.cpsScale + var8));
                  break;
               default:
                  var6.playerScale = Math.max(0.5F, Math.min(2.0F, var6.playerScale + var8));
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
   }

   public static void init() {
      ScreenEvents.AFTER_INIT
         .register(
            (AfterInit)(var0, var1, var2, var3) -> {
               if (var1 instanceof class_408) {
                  ScreenMouseEvents.allowMouseClick(var1)
                     .register((AllowMouseClick)(var0x, var1x) -> !press(var1x.comp_4798(), var1x.comp_4799(), var1x.method_74245()));
                  ScreenMouseEvents.allowMouseDrag(var1).register((AllowMouseDrag)(var0x, var1x, var2x, var4) -> !drag(var1x.comp_4798(), var1x.comp_4799()));
                  ScreenMouseEvents.allowMouseRelease(var1).register((AllowMouseRelease)(var0x, var1x) -> !release());
                  ScreenMouseEvents.allowMouseScroll(var1).register((AllowMouseScroll)(var0x, var1x, var3x, var5, var7) -> !scroll(var1x, var3x, var7));
               }
            }
         );
   }

   private record Key(String label, int code, float w) {
   }
}
