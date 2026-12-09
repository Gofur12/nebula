package Dev.lyricszymu.render;

import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.Ui;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class MobileExtraHud {
   public static final int COLOR_DURABILITY_GREEN = -13315175;
   public static final int COLOR_DURABILITY_YELLOW = -278748;
   public static final int COLOR_DURABILITY_RED = -1096636;
   private static final int COLOR_DIM_OVERWORLD = -13058568;
   private static final int COLOR_DIM_NETHER = -298619;
   private static final int COLOR_DIM_END = -4160260;
   private static int cachedPosX = Integer.MIN_VALUE;
   private static int cachedPosY = Integer.MIN_VALUE;
   private static int cachedPosZ = Integer.MIN_VALUE;
   private static String cachedCoordText = "XYZ: 0, 0, 0";
   private static Object cachedDimKeyObj = null;
   private static String cachedDimKeyStr = "";
   private static String cachedDimLabel = "Overworld";
   private static int cachedDimAccent = -13058568;
   private static ItemStack cachedStackRef = null;
   private static boolean cachedItemEmpty = true;
   private static boolean cachedDamageable = false;
   private static int cachedDamage = -1;
   private static int cachedMaxDamage = -1;
   private static int cachedCount = -1;
   private static long lastNamePollMs = 0L;
   private static String cachedRawItemName = "";
   private static String cachedStatusText = "";
   private static float cachedDurabilityRatio = -1.0F;
   private static int cachedDurabilityColor = -13315175;
   private static float durabilityAnim = 1.0F;
   private static String cachedEllipSource = "";
   private static String cachedEllipFont = "";
   private static int cachedEllipKeyW = -1;
   private static String cachedEllipTitle = "";
   private static String cachedDimMeasureStr = "";
   private static float cachedDimMeasureFs = -1.0F;
   private static float cachedDimMeasureW;
   private static String cachedCoordMeasureStr = "";
   private static float cachedCoordMeasureFs = -1.0F;
   private static float cachedCoordMeasureW;
   private static String cachedStatMeasureStr = "";
   private static float cachedStatMeasureFs = -1.0F;
   private static float cachedStatMeasureW;
   private static String cachedNameMeasureStr = "";
   private static String cachedNameMeasureFont = "";
   private static float cachedNameMeasureFs = -1.0F;
   private static float cachedNameMeasureW;

   private MobileExtraHud() {
   }

   public static void render(GuiGraphics var0, LZConfig var1, boolean var2, float[] var3) {
      if (var0 != null && var1 != null && var1.extraHudEnabled && (var1.extraHudCoordsEnabled || var1.extraHudHeldItemEnabled)) {
         Minecraft var4 = Minecraft.getInstance();
         LocalPlayer var5 = var4 != null ? var4.player : null;
         ClientLevel var6 = var4 != null ? var4.level : null;
         if ((var5 == null || var6 == null) && !var2) {
            clearBox(var3);
         } else {
            boolean var7 = var1.extraHudCoordsEnabled;
            boolean var8 = var1.extraHudHeldItemEnabled;
            float var9 = Math.max(0.5F, Math.min(2.0F, var1.extraHudScale <= 0.0F ? 1.0F : var1.extraHudScale));
            int var10 = var0.guiWidth();
            int var11 = var0.guiHeight();
            String var12 = ExtraHud.font();
            boolean var13 = "minecraft".equals(var12);
            UiTheme var14 = ThemeRenderer.getTheme();
            String var15;
            String var16;
            int var17;
            if (var5 != null && var6 != null) {
               BlockPos var18 = var5.blockPosition();
               int var19 = var18 != null ? var18.getX() : 0;
               int var20 = var18 != null ? var18.getY() : 0;
               int var21 = var18 != null ? var18.getZ() : 0;
               updatePositionTextCache(var19, var20, var21);
               updateWorldDimensionCache(var6, ThemeRenderer.getAccent());
               var15 = cachedCoordText;
               var16 = cachedDimLabel;
               var17 = cachedDimAccent;
            } else {
               var15 = "XYZ: 1100, 84, -1199";
               var16 = "Overworld";
               var17 = -13058568;
            }

            ItemStack var68 = null;
            boolean var22;
            float var23;
            int var24;
            boolean var69;
            String var70;
            String var71;
            if (var5 != null) {
               var68 = resolveHeldStack(var5);
               updateHeldItemCache(var68, System.currentTimeMillis());
               var69 = cachedItemEmpty;
               var70 = cachedRawItemName;
               var71 = cachedStatusText;
               var23 = cachedDurabilityRatio;
               var24 = cachedDurabilityColor;
               var22 = !var69 && cachedDamageable && cachedMaxDamage > 0;
            } else {
               var69 = false;
               var70 = "Diamond Pickaxe";
               var71 = "1420 / 1561";
               var23 = 0.9096733F;
               var24 = resolveDurabilityColor(var23);
               var22 = true;
            }

            if (var22) {
               durabilityAnim = Anim.approach(durabilityAnim, var23, 18.0F);
            }

            float var25 = (var13 ? 6.8F : 7.0F) * var9;
            float var26 = 5.4F * var9;
            float var27 = (var13 ? 6.6F : 6.9F) * var9;
            float var28 = (var13 ? 6.2F : 6.4F) * var9;
            float var29 = 132.0F * var9;
            float var30 = Math.min(var10 * 0.46F, 188.0F * var9);
            float var31 = var29;
            float var32 = 0.0F;
            float var33 = 0.0F;
            if (var7) {
               if (!var16.equals(cachedDimMeasureStr) || Math.abs(var26 - cachedDimMeasureFs) > 1.0E-4F) {
                  cachedDimMeasureStr = var16;
                  cachedDimMeasureFs = var26;
                  cachedDimMeasureW = Gfx.textWidth(var16, Ui.FB, var26);
               }

               if (!var15.equals(cachedCoordMeasureStr) || Math.abs(var25 - cachedCoordMeasureFs) > 1.0E-4F) {
                  cachedCoordMeasureStr = var15;
                  cachedCoordMeasureFs = var25;
                  cachedCoordMeasureW = Gfx.textWidth(var15, Ui.FB, var25);
               }

               var32 = cachedDimMeasureW;
               var33 = cachedCoordMeasureW;
               float var34 = var32 + 10.0F * var9;
               float var35 = var33 + var34 + 24.0F * var9;
               var31 = Math.max(var29, var35);
            }

            float var72 = 0.0F;
            if (var8) {
               if (!var71.isEmpty()) {
                  if (!var71.equals(cachedStatMeasureStr) || Math.abs(var28 - cachedStatMeasureFs) > 1.0E-4F) {
                     cachedStatMeasureStr = var71;
                     cachedStatMeasureFs = var28;
                     cachedStatMeasureW = Gfx.textWidth(var71, Ui.FB, var28);
                  }

                  var72 = cachedStatMeasureW;
               }

               if (!var70.equals(cachedNameMeasureStr) || !var12.equals(cachedNameMeasureFont) || Math.abs(var27 - cachedNameMeasureFs) > 1.0E-4F) {
                  cachedNameMeasureStr = var70;
                  cachedNameMeasureFont = var12;
                  cachedNameMeasureFs = var27;
                  cachedNameMeasureW = Gfx.textWidth(var70, var12, var27);
               }

               float var73 = var71.isEmpty() ? 0.0F : var72 + 8.0F * var9;
               float var36 = 28.0F * var9 + cachedNameMeasureW + var73 + 14.0F * var9;
               var31 = Math.max(var31, var36);
            }

            float var74 = Math.max(Math.min(var29, var30), Math.min(var30, var31));
            float var75 = var7 ? 18.5F * var9 : 0.0F;
            float var37 = var7 && var8 ? 3.5F * var9 : 0.0F;
            float var38 = var8 ? (var22 ? 25.5F : 21.5F) * var9 : 0.0F;
            float var39 = var75 + var37 + var38;
            float var40 = 8.0F;
            float var41 = 26.0F;
            if (var1.hudKeys && ExtraHud.BOX[0][3] > 1.0F && var40 < ExtraHud.BOX[0][0] + ExtraHud.BOX[0][2] + 6.0F) {
               var41 = Math.max(var41, ExtraHud.BOX[0][1] + ExtraHud.BOX[0][3] + 5.0F);
            }

            float var42 = place(var1.extraHudX, var40, var74, var10);
            float var43 = place(var1.extraHudY, var41, var39, var11);
            if (var3 != null && var3.length >= 4) {
               var3[0] = var42;
               var3[1] = var43;
               var3[2] = var74;
               var3[3] = var39;
            }

            boolean var44 = ExtraHud.round();
            float var45 = ExtraHud.rad((var14 != UiTheme.RE_GLASS && var14 != UiTheme.FOX_GLASS ? (var14.isFlat ? 3.5F : 5.5F) : 6.5F) * var9);
            float var46 = var43;
            if (var7) {
               ExtraHud.drawSurface(var0, var42, var43, var74, var75, var45, var9);
               float var47 = var44 ? Math.min(var45 * 0.65F, 4.0F * var9) : 0.0F;
               Gfx.round(var0, var42 + 1.2F * var9, var43 + var47, 1.8F * var9, Math.max(4.0F * var9, var75 - var47 * 2.0F), ExtraHud.rad(0.9F * var9), var17);
               float var48 = 4.5F * var9;
               float var49 = var32 + var48 * 2.0F;
               float var50 = 10.5F * var9;
               float var51 = var42 + var74 - var49 - 5.0F * var9;
               float var52 = var43 + (var75 - var50) * 0.5F;
               float var53 = ExtraHud.rad(ThemeRenderer.radius(var50 * 0.5F, 2.0F));
               Gfx.round(var0, var51, var52, var49, var50, var53, Col.alpha(var17, 0.18F));
               Gfx.roundOutline(var0, var51, var52, var49, var50, var53, 0.55F, Col.alpha(var17, 0.72F));
               Gfx.textCentered(var0, var16, Ui.FB, var51 + var49 * 0.5F, var52 + (var50 - var26) * 0.5F - 0.1F * var9, var26, var17);
               float var54 = Math.max(24.0F, var51 - (var42 + 7.5F * var9) - 4.0F * var9);
               String var55 = var33 <= var54 ? var15 : Gfx.ellipsize(var15, Ui.FB, var25, var54);
               float var56 = var43 + (var75 - var25) * 0.5F - (var13 ? 0.0F : 0.25F * var9);
               Gfx.text(var0, var55, Ui.FB, var42 + 7.5F * var9, var56, var25, ThemeRenderer.getTextPrimary());
               var46 = var43 + (var75 + var37);
            }

            if (var8) {
               ExtraHud.drawSurface(var0, var42, var46, var74, var38, var45, var9);
               int var76 = var22 ? var24 : ExtraHud.color();
               float var77 = var44 ? Math.min(var45 * 0.65F, 4.0F * var9) : 0.0F;
               Gfx.round(var0, var42 + 1.2F * var9, var46 + var77, 1.8F * var9, Math.max(4.0F * var9, var38 - var77 * 2.0F), ExtraHud.rad(0.9F * var9), var76);
               float var78 = 15.5F * var9;
               float var79 = var42 + 6.0F * var9;
               float var80 = var46 + (var38 - var78) * 0.5F;
               float var81 = ExtraHud.rad(3.5F * var9);
               int var82 = var14 != UiTheme.RE_GLASS && var14 != UiTheme.FOX_GLASS ? Col.alpha(ThemeRenderer.getCardBg(), 0.92F) : ThemeRenderer.getSurfaceBg();
               Gfx.round(var0, var79, var80, var78, var78, var81, var82);
               Gfx.roundOutline(var0, var79, var80, var78, var78, var81, 0.55F, Col.alpha(ThemeRenderer.getBorder(), 0.65F));
               if (!var69 && var68 != null) {
                  float var83 = 0.78F * var9;
                  float var85 = 16.0F * var83;
                  float var87 = var79 + (var78 - var85) * 0.5F;
                  float var57 = var80 + (var78 - var85) * 0.5F;
                  var0.pose().pushMatrix();
                  var0.pose().translate(var87, var57);
                  var0.pose().scale(var83, var83);
                  var0.renderItem(var68, 0, 0);
                  var0.pose().popMatrix();
               } else if (!var69) {
                  Gfx.round(
                     var0,
                     var79 + 4.0F * var9,
                     var80 + 4.0F * var9,
                     var78 - 8.0F * var9,
                     var78 - 8.0F * var9,
                     ExtraHud.rad(2.0F * var9),
                     Col.alpha(var76, 0.75F)
                  );
               } else {
                  Gfx.circle(var0, var79 + var78 * 0.5F, var80 + var78 * 0.5F, 1.8F * var9, Col.alpha(ThemeRenderer.getTextMuted(), 0.45F));
               }

               float var84 = var79 + var78 + 5.5F * var9;
               float var86 = var42 + var74 - 6.0F * var9;
               if (var69) {
                  float var88 = var46 + (var38 - var27) * 0.5F - (var13 ? 0.0F : 0.2F * var9);
                  Gfx.text(var0, "Tangan Kosong", var12, var84, var88, var27, ThemeRenderer.getTextMuted());
               } else if (var22) {
                  float var90 = var46 + 4.5F * var9;
                  Gfx.text(var0, var71, Ui.FB, var86 - var72, var90 + (var27 - var28) * 0.5F, var28, var24);
                  float var58 = Math.max(22.0F, var86 - var72 - var84 - 5.0F * var9);
                  String var59 = ellipsizeCached(var70, var12, var27, var58);
                  Gfx.text(var0, var59, var12, var84, var90 - (var13 ? 0.0F : 0.2F * var9), var27, ThemeRenderer.getTextPrimary());
                  float var61 = var46 + var38 - 6.2F * var9;
                  float var62 = Math.max(16.0F, var86 - var84);
                  float var63 = 2.4F * var9;
                  float var64 = ExtraHud.rad(var63 * 0.5F);
                  int var65 = var14 != UiTheme.RE_GLASS && var14 != UiTheme.FOX_GLASS
                     ? Col.alpha(ThemeRenderer.getBorder(), 0.55F)
                     : ThemeRenderer.getTrackBg();
                  Gfx.round(var0, var84, var61, var62, var63, var64, var65);
                  float var66 = Math.max(0.0F, Math.min(1.0F, durabilityAnim));
                  float var67 = var66 > 0.0F ? Math.max(var63, var62 * var66) : 0.0F;
                  if (var67 > 0.0F) {
                     Gfx.round(var0, var84, var61, var67, var63, var64, var24);
                  }
               } else {
                  float var89 = 4.0F * var9;
                  float var91 = var72 + var89 * 2.0F;
                  float var92 = 10.5F * var9;
                  float var93 = var86 - var91;
                  float var60 = var46 + (var38 - var92) * 0.5F;
                  float var94 = ExtraHud.rad(ThemeRenderer.radius(var92 * 0.5F, 2.0F));
                  int var95 = ThemeRenderer.getAccentSecondary();
                  Gfx.round(var0, var93, var60, var91, var92, var94, Col.alpha(var95, 0.18F));
                  Gfx.roundOutline(var0, var93, var60, var91, var92, var94, 0.5F, Col.alpha(var95, 0.55F));
                  Gfx.textCentered(
                     var0, var71, Ui.FB, var93 + var91 * 0.5F, var60 + (var92 - var28) * 0.5F - 0.1F * var9, var28, ThemeRenderer.getTextPrimary()
                  );
                  float var96 = Math.max(22.0F, var93 - var84 - 5.0F * var9);
                  String var97 = ellipsizeCached(var70, var12, var27, var96);
                  float var98 = var46 + (var38 - var27) * 0.5F - (var13 ? 0.0F : 0.2F * var9);
                  Gfx.text(var0, var97, var12, var84, var98, var27, ThemeRenderer.getTextPrimary());
               }
            }
         }
      } else {
         clearBox(var3);
      }
   }

   public static ItemStack resolveHeldStack(LocalPlayer var0) {
      if (var0 == null) {
         return null;
      } else {
         ItemStack var1 = var0.getMainHandItem();
         if (var1 != null && !var1.isEmpty()) {
            return var1;
         } else {
            ItemStack var2 = var0.getOffhandItem();
            return var2 != null && !var2.isEmpty() ? var2 : null;
         }
      }
   }

   static String updatePositionTextCache(int var0, int var1, int var2) {
      if (var0 != cachedPosX || var1 != cachedPosY || var2 != cachedPosZ) {
         cachedPosX = var0;
         cachedPosY = var1;
         cachedPosZ = var2;
         cachedCoordText = "XYZ: " + var0 + ", " + var1 + ", " + var2;
      }

      return cachedCoordText;
   }

   private static void updateWorldDimensionCache(ClientLevel var0, int var1) {
      ResourceKey var2 = var0.dimension();
      if (var2 != cachedDimKeyObj || var2 == null) {
         cachedDimKeyObj = var2;
         if (var2 == Level.OVERWORLD) {
            cachedDimKeyStr = "minecraft:overworld";
            cachedDimLabel = "Overworld";
            cachedDimAccent = -13058568;
         } else if (var2 == Level.NETHER) {
            cachedDimKeyStr = "minecraft:the_nether";
            cachedDimLabel = "Nether";
            cachedDimAccent = -298619;
         } else if (var2 == Level.END) {
            cachedDimKeyStr = "minecraft:the_end";
            cachedDimLabel = "End";
            cachedDimAccent = -4160260;
         } else {
            Identifier var3 = var2 != null ? var2.identifier() : null;
            String var4 = var3 != null ? var3.getPath() : "world";
            String var5 = var3 != null ? var3.getNamespace() : "minecraft";
            cachedDimKeyStr = var5 + ":" + var4;
            cachedDimLabel = formatDimensionFromKey(cachedDimKeyStr);
            cachedDimAccent = var1;
         }
      }
   }

   public static String updatePositionCache(int var0, int var1, int var2, String var3) {
      updatePositionTextCache(var0, var1, var2);
      String var4 = var3 == null ? "" : var3;
      if (!var4.equals(cachedDimKeyStr)) {
         cachedDimKeyStr = var4;
         cachedDimLabel = formatDimensionFromKey(var4);
      }

      return cachedCoordText;
   }

   public static String getCachedDimensionLabel() {
      return cachedDimLabel;
   }

   public static String formatDimensionFromKey(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String var1 = var0.trim().toLowerCase();
         if (var1.equals("minecraft:overworld") || var1.equals("overworld")) {
            return "Overworld";
         } else if (!var1.equals("minecraft:the_nether") && !var1.equals("the_nether") && !var1.equals("nether")) {
            if (!var1.equals("minecraft:the_end") && !var1.equals("the_end") && !var1.equals("end")) {
               int var2 = var1.indexOf(58);
               String var3 = var2 >= 0 ? var1.substring(var2 + 1) : var1;
               if (var3.isEmpty()) {
                  return "World";
               } else {
                  StringBuilder var4 = new StringBuilder(var3.length());
                  boolean var5 = true;

                  for (int var6 = 0; var6 < var3.length(); var6++) {
                     char var7 = var3.charAt(var6);
                     if (var7 == '_' || var7 == '-' || var7 == '/') {
                        var4.append(' ');
                        var5 = true;
                     } else if (var5) {
                        var4.append(Character.toUpperCase(var7));
                        var5 = false;
                     } else {
                        var4.append(var7);
                     }
                  }

                  String var8 = var4.toString().trim();
                  return var8.isEmpty() ? "World" : var8;
               }
            } else {
               return "End";
            }
         } else {
            return "Nether";
         }
      } else {
         return "World";
      }
   }

   private static void updateHeldItemCache(ItemStack var0, long var1) {
      if (var0 != null && !var0.isEmpty()) {
         boolean var3 = var0.isDamageableItem();
         int var4 = var3 ? Math.max(0, var0.getMaxDamage()) : 0;
         int var5 = var3 ? Math.max(0, var0.getDamageValue()) : 0;
         int var6 = Math.max(1, var0.getCount());
         boolean var7 = cachedItemEmpty
            || var0 != cachedStackRef
            || var3 != cachedDamageable
            || var5 != cachedDamage
            || var4 != cachedMaxDamage
            || var6 != cachedCount;
         if (var7 || var1 - lastNamePollMs >= 250L) {
            lastNamePollMs = var1;
            Component var8 = var0.getHoverName();
            String var9 = var8 != null ? var8.getString() : "";
            if (var9 == null || var9.isEmpty()) {
               var9 = "Item";
            }

            if (var7 || !var9.equals(cachedRawItemName)) {
               cachedItemEmpty = false;
               cachedStackRef = var0;
               cachedDamageable = var3;
               cachedDamage = var5;
               cachedMaxDamage = var4;
               cachedCount = var6;
               cachedRawItemName = var9;
               cachedStatusText = formatItemStatus(var3, var5, var4, var6);
               if (var3 && var4 > 0) {
                  int var10 = computeRemainingDurability(var5, var4);
                  cachedDurabilityRatio = computeDurabilityRatio(var10, var4);
                  cachedDurabilityColor = resolveDurabilityColor(cachedDurabilityRatio);
               } else {
                  cachedDurabilityRatio = -1.0F;
                  cachedDurabilityColor = -13315175;
               }
            }
         }
      } else {
         if (!cachedItemEmpty) {
            cachedItemEmpty = true;
            cachedStackRef = null;
            cachedDamageable = false;
            cachedDamage = -1;
            cachedMaxDamage = -1;
            cachedCount = -1;
            cachedRawItemName = "Tangan Kosong";
            cachedStatusText = "";
            cachedDurabilityRatio = -1.0F;
         }
      }
   }

   public static int computeRemainingDurability(int var0, int var1) {
      return var1 <= 0 ? 0 : Math.max(0, var1 - Math.max(0, var0));
   }

   public static float computeDurabilityRatio(int var0, int var1) {
      return var1 <= 0 ? 0.0F : Math.max(0.0F, Math.min(1.0F, (float)var0 / var1));
   }

   public static int resolveDurabilityColor(float var0) {
      if (var0 < 0.2F) {
         return -1096636;
      } else {
         return var0 < 0.5F ? -278748 : -13315175;
      }
   }

   public static String formatItemStatus(boolean var0, int var1, int var2, int var3) {
      if (var0 && var2 > 0) {
         int var4 = computeRemainingDurability(var1, var2);
         return var4 + " / " + var2;
      } else {
         return "x" + Math.max(1, var3);
      }
   }

   private static String ellipsizeCached(String var0, String var1, float var2, float var3) {
      int var4 = Math.round(var3 * 4.0F) ^ Math.round(var2 * 10.0F) << 16;
      if (var0.equals(cachedEllipSource) && var1.equals(cachedEllipFont) && var4 == cachedEllipKeyW) {
         return cachedEllipTitle;
      } else {
         cachedEllipSource = var0;
         cachedEllipFont = var1;
         cachedEllipKeyW = var4;
         cachedEllipTitle = Gfx.ellipsize(var0, var1, var2, var3);
         return cachedEllipTitle;
      }
   }

   private static float place(float var0, float var1, float var2, int var3) {
      float var4 = var0 < 0.0F ? var1 : var0 * var3;
      return Math.max(1.0F, Math.min(var3 - var2 - 1.0F, var4));
   }

   private static void clearBox(float[] var0) {
      if (var0 != null && var0.length >= 4) {
         var0[0] = 0.0F;
         var0[1] = 0.0F;
         var0[2] = 0.0F;
         var0[3] = 0.0F;
      }
   }

   static void resetCacheForTest() {
      cachedPosX = Integer.MIN_VALUE;
      cachedPosY = Integer.MIN_VALUE;
      cachedPosZ = Integer.MIN_VALUE;
      cachedCoordText = "XYZ: 0, 0, 0";
      cachedDimKeyObj = null;
      cachedDimKeyStr = "";
      cachedDimLabel = "Overworld";
      cachedStackRef = null;
      cachedItemEmpty = true;
      cachedDamageable = false;
      cachedDamage = -1;
      cachedMaxDamage = -1;
      cachedCount = -1;
      cachedRawItemName = "";
      cachedStatusText = "";
      cachedDurabilityRatio = -1.0F;
      cachedDimMeasureStr = "";
      cachedDimMeasureFs = -1.0F;
      cachedCoordMeasureStr = "";
      cachedCoordMeasureFs = -1.0F;
      cachedStatMeasureStr = "";
      cachedStatMeasureFs = -1.0F;
      cachedNameMeasureStr = "";
      cachedNameMeasureFont = "";
      cachedNameMeasureFs = -1.0F;
   }
}
