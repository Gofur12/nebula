package Dev.lyricszymu.render;

import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.gui.Ui;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.gui.theme.UiTheme;
import Dev.lyricszymu.util.Anim;
import Dev.lyricszymu.util.Col;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PlayerStatusArmorHud {
   public static final int COLOR_DURABILITY_GREEN = -13315175;
   public static final int COLOR_DURABILITY_YELLOW = -278748;
   public static final int COLOR_DURABILITY_RED = -1096636;
   private static final int COLOR_HEALTH_TOP = -770210;
   private static final int COLOR_HEALTH_BOT = -298619;
   private static final int COLOR_ABSORP_TOP = -680437;
   private static final int COLOR_ABSORP_BOT = -139193;
   private static final int COLOR_ARMOR_TOP = -8530948;
   private static final int COLOR_ARMOR_BOT = -1906448;
   private static final int COLOR_HUNGER_TOP = -1419252;
   private static final int COLOR_HUNGER_BOT = -278748;
   private static final int COLOR_XP_TOP = -15681151;
   private static final int COLOR_XP_BOT = -14494738;
   private static final int COLOR_ELYTRA_BADGE = -13058568;
   private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private static int lastHealthTenths = Integer.MIN_VALUE;
   private static int lastMaxHealthTenths = Integer.MIN_VALUE;
   private static int lastAbsorptionTenths = Integer.MIN_VALUE;
   private static int lastFoodValue = Integer.MIN_VALUE;
   private static int lastArmorValue = Integer.MIN_VALUE;
   private static int lastXpLevel = Integer.MIN_VALUE;
   private static String lastHealth = "20/20";
   private static String lastAbsorption = "";
   private static String lastFood = "20/20";
   private static String lastArmor = "0/20";
   private static String lastXpLevelStr = "Lv.0";
   private static float healthAnim = 1.0F;
   private static float armorAnim = 0.0F;
   private static float foodAnim = 1.0F;
   private static float xpAnim = 0.0F;
   private static final int[] lastSlotDamage = new int[]{-1, -1, -1, -1};
   private static final int[] lastSlotMaxDamage = new int[]{-1, -1, -1, -1};
   private static final boolean[] lastSlotElytra = new boolean[]{false, false, false, false};
   private static final String[] cachedSlotText = new String[]{"", "", "", ""};
   private static final float[] cachedSlotRatio = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
   private static final int[] cachedSlotColor = new int[]{-13315175, -13315175, -13315175, -13315175};
   private static final float[] slotAnim = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
   private static String cachedHpMeasureStr = "";
   private static String cachedArMeasureStr = "";
   private static String cachedFdMeasureStr = "";
   private static float cachedValMeasureFs = -1.0F;
   private static float cachedHpW;
   private static float cachedArW;
   private static float cachedFdW;
   private static float cachedMaxValW;
   private static String cachedXpMeasureStr = "";
   private static float cachedXpMeasureFs = -1.0F;
   private static float cachedXpW;
   private static float cachedBadgeMeasureFs = -1.0F;
   private static float cachedElyBadgeW;
   private static float cachedSlotMeasureFs = -1.0F;
   private static final String[] cachedSlotMeasureStr = new String[]{"", "", "", ""};
   private static final float[] cachedSlotMeasureW = new float[4];
   private static float cachedSampleFs = -1.0F;
   private static float cachedSampleDur0W;
   private static float cachedSampleDur1W;
   private static final ItemStack[] FRAME_STACKS = new ItemStack[4];
   private static final int[] FRAME_SLOT_INDICES = new int[4];

   private PlayerStatusArmorHud() {
   }

   public static void renderPlayerStatus(GuiGraphics var0, LZConfig var1, boolean var2, float[] var3) {
      if (var0 != null && var1 != null && var1.extraHudEnabled && var1.extraHudPlayerStatusEnabled) {
         Minecraft var4 = Minecraft.getInstance();
         LocalPlayer var5 = var4 != null ? var4.player : null;
         ClientLevel var6 = var4 != null ? var4.level : null;
         if ((var5 == null || var6 == null) && !var2) {
            clearBox(var3);
         } else {
            float var7 = clampScale(var1.extraHudScale);
            int var8 = var0.guiWidth();
            int var9 = var0.guiHeight();
            String var10 = ExtraHud.font();
            boolean var11 = "minecraft".equals(var10);
            UiTheme var12 = ThemeRenderer.getTheme();
            float var13;
            float var14;
            float var15;
            int var16;
            int var17;
            float var19;
            String var20;
            String var21;
            String var22;
            String var23;
            if (var5 != null) {
               var13 = Math.max(0.0F, var5.getHealth());
               var14 = Math.max(1.0F, var5.getMaxHealth());
               var15 = Math.max(0.0F, var5.getAbsorptionAmount());
               FoodData var24 = var5.getFoodData();
               var16 = var24 != null ? Math.max(0, Math.min(20, var24.getFoodLevel())) : 20;
               var17 = Math.max(0, Math.min(20, var5.getArmorValue()));
               int var18 = Math.max(0, var5.experienceLevel);
               var19 = Math.max(0.0F, Math.min(1.0F, var5.experienceProgress));
               updateStatusCache(var13, var14, var15, var16, var17);
               updateXpCache(var18);
               var20 = lastHealth;
               var21 = lastArmor;
               var22 = lastFood;
               var23 = lastXpLevelStr;
            } else {
               var13 = 20.0F;
               var14 = 20.0F;
               var15 = 4.0F;
               var16 = 20;
               var17 = 20;
               byte var85 = 22;
               var19 = 0.68F;
               var20 = "20+4";
               var21 = "20/20";
               var22 = "20/20";
               var23 = "Lv.22";
            }

            boolean var86 = var15 > 0.05F;
            float var25 = Math.max(0.0F, Math.min(1.0F, var13 / var14));
            float var26 = Math.max(0.0F, Math.min(1.0F, var17 / 20.0F));
            float var27 = Math.max(0.0F, Math.min(1.0F, var16 / 20.0F));
            healthAnim = Anim.approach(healthAnim, var25, 16.0F);
            armorAnim = Anim.approach(armorAnim, var26, 16.0F);
            foodAnim = Anim.approach(foodAnim, var27, 16.0F);
            xpAnim = Anim.approach(xpAnim, var19, 16.0F);
            boolean var28 = var1.extraHudPlayerAvatarEnabled;
            boolean var29 = var1.extraHudXpBarEnabled;
            float var30 = (var11 ? 5.9F : 6.1F) * var7;
            float var31 = (var11 ? 5.1F : 5.3F) * var7;
            if (!var20.equals(cachedHpMeasureStr)
               || !var21.equals(cachedArMeasureStr)
               || !var22.equals(cachedFdMeasureStr)
               || Math.abs(var30 - cachedValMeasureFs) > 1.0E-4F) {
               cachedHpMeasureStr = var20;
               cachedArMeasureStr = var21;
               cachedFdMeasureStr = var22;
               cachedValMeasureFs = var30;
               cachedHpW = Gfx.textWidth(var20, Ui.FB, var30);
               cachedArW = Gfx.textWidth(var21, Ui.FB, var30);
               cachedFdW = Gfx.textWidth(var22, Ui.FB, var30);
               cachedMaxValW = Math.max(cachedHpW, Math.max(cachedArW, cachedFdW));
            }

            if (var28 && (!var23.equals(cachedXpMeasureStr) || Math.abs(var31 - cachedXpMeasureFs) > 1.0E-4F)) {
               cachedXpMeasureStr = var23;
               cachedXpMeasureFs = var31;
               cachedXpW = Gfx.textWidth(var23, Ui.FB, var31);
            }

            float var32 = Math.max(cachedMaxValW, 20.0F * var7);
            float var33 = 5.5F * var7;
            float var34 = 4.5F * var7;
            float var35 = 28.0F * var7;
            float var36 = 2.5F * var7;
            float var37 = 8.8F * var7;
            float var38 = var28 ? Math.max(var35, cachedXpW + 6.5F * var7) : 0.0F;
            float var39 = var28 ? var35 + var36 + var37 : 0.0F;
            float var40 = var28 ? 6.0F * var7 : 0.0F;
            float var41 = 8.5F * var7;
            float var42 = 4.0F * var7;
            float var43 = 4.5F * var7;
            float var44 = 9.5F * var7;
            float var45 = 2.4F * var7;
            float var46 = 3.2F * var7;
            float var47 = 3.4F * var7;
            float var48 = var44 * 3.0F + var45 * 2.0F;
            float var49 = var29 ? var48 + var46 + var47 : var48;
            float var50 = 46.0F * var7;
            float var51 = var41 + var42 + var50 + var43 + var32;
            float var52 = (var28 ? 132.0F : 98.0F) * var7;
            float var53 = Math.min(var8 * 0.48F, (var28 ? 196.0F : 158.0F) * var7);
            float var54 = var33 * 2.0F + var38 + var40 + var51;
            float var55 = Math.max(Math.min(var52, var53), Math.min(var53, var54));
            float var56 = var34 * 2.0F + Math.max(var39, var49);
            float var57 = 8.0F;
            float var58 = 26.0F;
            if (ExtraHud.BOX[3][3] > 1.0F && ExtraHud.BOX[3][0] < 160.0F) {
               var58 = Math.max(var58, ExtraHud.BOX[3][1] + ExtraHud.BOX[3][3] + 4.0F);
            } else if (var1.hudKeys && ExtraHud.BOX[0][3] > 1.0F && ExtraHud.BOX[0][0] < 160.0F) {
               var58 = Math.max(var58, ExtraHud.BOX[0][1] + ExtraHud.BOX[0][3] + 4.0F);
            }

            float var59 = place(var1.extraHudStatusX, var57, var55, var8);
            float var60 = place(var1.extraHudStatusY, var58, var56, var9);
            writeBox(var3, var59, var60, var55, var56);
            boolean var61 = ExtraHud.round();
            boolean var62 = var12 == UiTheme.RE_GLASS || var12 == UiTheme.FOX_GLASS;
            float var63 = ExtraHud.rad((var62 ? 6.5F : (var12.isFlat ? 3.5F : 5.5F)) * var7);
            ExtraHud.drawSurface(var0, var59, var60, var55, var56, var63, var7);
            int var64 = var86 ? -139193 : ThemeRenderer.getAccent();
            int var65 = var62 ? ThemeRenderer.getTrackBg() : Col.alpha(ThemeRenderer.getBorder(), 0.55F);
            float var66 = var11 ? 0.0F : -0.2F * var7;
            float var67 = var59 + var33;
            if (var28) {
               float var68 = var59 + var33;
               float var69 = var60 + (var56 - var39) * 0.5F;
               float var70 = var68 + (var38 - var35) * 0.5F;
               float var72 = ExtraHud.rad(var12.isFlat ? 2.5F * var7 : 4.5F * var7);
               int var73 = var62 ? ThemeRenderer.getSurfaceBg() : Col.alpha(ThemeRenderer.getCardBg(), 0.94F);
               int var74 = var86 ? Col.alpha(-139193, 0.78F) : (var62 ? ThemeRenderer.getReGlassCardRimTL(false) : Col.alpha(ThemeRenderer.getBorder(), 0.75F));
               Gfx.round(var0, var70, var69, var35, var35, var72, var73);
               Gfx.roundOutline(var0, var70, var69, var35, var35, var72, 0.65F, var74);
               float var75 = 1.5F * var7;
               float var76 = var35 - var75 * 2.0F;
               drawPlayerFace(var0, var5, var70 + var75, var69 + var75, var76, var7, var64);
               float var77 = var69 + var35 + var36;
               float var78 = ExtraHud.rad(ThemeRenderer.radius(var37 * 0.5F, 2.0F * var7));
               int var79 = var62 ? Col.alpha(var64, ThemeRenderer.isReGlassLight() ? 0.22F : 0.26F) : Col.alpha(var64, 0.2F);
               int var80 = Col.alpha(var64, 0.78F);
               Gfx.round(var0, var68, var77, var38, var37, var78, var79);
               Gfx.roundOutline(var0, var68, var77, var38, var37, var78, 0.55F, var80);
               int var81 = ThemeRenderer.isGlassTheme() && ThemeRenderer.isReGlassLight()
                  ? ThemeRenderer.getTextPrimary()
                  : Col.lerp(ThemeRenderer.getTextPrimary(), var64, 0.55F);
               Gfx.textCentered(var0, var23, Ui.FB, var68 + var38 * 0.5F, var77 + (var37 - var31) * 0.5F + var66, var31, var81);
               var67 = var68 + var38 + var40;
            }

            float var87 = var59 + var55 - var33;
            float var88 = var67 + var41 + var42;
            float var89 = Math.max(18.0F * var7, var87 - var32 - var43 - var88);
            float var71 = 3.6F * var7;
            float var90 = ExtraHud.rad(var71 * 0.5F);
            float var91 = var60 + (var56 - var49) * 0.5F;
            int var92 = var86 ? -680437 : -770210;
            int var93 = var86 ? -139193 : -298619;
            int var94 = var86 ? -139193 : ThemeRenderer.getTextPrimary();
            drawHeartIcon(var0, var67 + var41 * 0.5F, var91 + var44 * 0.5F, 6.2F * var7, var93);
            drawStatusBarRow(var0, var30, var66, var20, cachedHpW, var91, var44, var88, var89, var71, var90, var87, healthAnim, var92, var93, var65, var94);
            float var95 = var91 + var44 + var45;
            drawShieldIcon(var0, var67 + var41 * 0.5F, var95 + var44 * 0.5F, 6.2F * var7, -8530948);
            drawStatusBarRow(
               var0,
               var30,
               var66,
               var21,
               cachedArW,
               var95,
               var44,
               var88,
               var89,
               var71,
               var90,
               var87,
               armorAnim,
               -8530948,
               -1906448,
               var65,
               ThemeRenderer.getTextPrimary()
            );
            float var96 = var95 + var44 + var45;
            drawHungerIcon(var0, var67 + var41 * 0.5F, var96 + var44 * 0.5F, 6.2F * var7, -278748);
            drawStatusBarRow(
               var0,
               var30,
               var66,
               var22,
               cachedFdW,
               var96,
               var44,
               var88,
               var89,
               var71,
               var90,
               var87,
               foodAnim,
               -1419252,
               -278748,
               var65,
               ThemeRenderer.getTextPrimary()
            );
            if (var29) {
               float var97 = var96 + var44 + var46;
               float var98 = Math.max(24.0F * var7, var87 - var67);
               float var82 = ExtraHud.rad(var47 * 0.5F);
               Gfx.round(var0, var67, var97, var98, var47, var82, var65);
               float var83 = Math.max(0.0F, Math.min(1.0F, xpAnim));
               float var84 = var83 > 0.005F ? Math.max(var47, var98 * var83) : 0.0F;
               if (var84 > 0.0F) {
                  if (!Gfx.isUltraPerf() && var61) {
                     Gfx.roundGradient(var0, var67, var97, var84, var47, var82, -14494738, -15681151);
                  } else {
                     Gfx.round(var0, var67, var97, var84, var47, var82, -15681151);
                  }
               }
            }
         }
      } else {
         clearBox(var3);
      }
   }

   private static void drawPlayerFace(GuiGraphics var0, LocalPlayer var1, float var2, float var3, float var4, float var5, int var6) {
      if (var1 instanceof ClientAvatarEntity) {
         LocalPlayer var7 = var1;

         try {
            PlayerSkin var8 = var7.getSkin();
            if (var8 != null) {
               byte var14 = 28;
               float var15 = var4 / var14;
               var0.pose().pushMatrix();
               var0.pose().translate(var2, var3);
               var0.pose().scale(var15, var15);
               PlayerFaceRenderer.draw(var0, var8, 0, 0, var14);
               var0.pose().popMatrix();
               return;
            }
         } catch (Throwable var11) {
         }
      }

      float var12 = ExtraHud.rad(2.5F * var5);
      Gfx.round(var0, var2, var3, var4, var4, var12, Col.alpha(var6, 0.25F));
      Gfx.round(var0, var2, var3, var4, var4 * 0.26F, var12, Col.alpha(var6, 0.65F));
      float var13 = var4 * 0.16F;
      float var9 = var4 * 0.14F;
      float var10 = var3 + var4 * 0.44F;
      Gfx.rect(var0, var2 + var4 * 0.22F, var10, var13, var9, ThemeRenderer.getTextPrimary());
      Gfx.rect(var0, var2 + var4 * 0.62F, var10, var13, var9, ThemeRenderer.getTextPrimary());
      Gfx.rect(var0, var2 + var4 * 0.34F, var3 + var4 * 0.7F, var4 * 0.32F, var4 * 0.11F, Col.alpha(ThemeRenderer.getTextPrimary(), 0.72F));
   }

   private static void drawStatusBarRow(
      GuiGraphics var0,
      float var1,
      float var2,
      String var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      int var13,
      int var14,
      int var15,
      int var16
   ) {
      float var17 = var5 + var6 * 0.5F;
      float var18 = var17 - var9 * 0.5F;
      Gfx.round(var0, var7, var18, var8, var9, var10, var15);
      float var19 = Math.max(0.0F, Math.min(1.0F, var12));
      float var20 = var19 > 0.005F ? Math.max(var9, var8 * var19) : 0.0F;
      if (var20 > 0.0F) {
         if (!Gfx.isUltraPerf() && ExtraHud.round()) {
            Gfx.roundGradient(var0, var7, var18, var20, var9, var10, var13, var14);
         } else {
            Gfx.round(var0, var7, var18, var20, var9, var10, var14);
         }
      }

      float var21 = var5 + (var6 - var1) * 0.5F + var2;
      Gfx.text(var0, var3, Ui.FB, var11 - var4, var21, var1, var16);
   }

   private static void drawHeartIcon(GuiGraphics var0, float var1, float var2, float var3, int var4) {
      float var5 = var3 * 0.26F;
      float var6 = var2 - var3 * 0.12F;
      Gfx.circle(var0, var1 - var5 * 0.85F, var6, var5, var4);
      Gfx.circle(var0, var1 + var5 * 0.85F, var6, var5, var4);
      Gfx.rect(var0, var1 - var5 * 1.45F, var6, var5 * 2.9F, var3 * 0.22F, var4);
      Gfx.rect(var0, var1 - var5 * 0.95F, var6 + var3 * 0.18F, var5 * 1.9F, var3 * 0.18F, var4);
      Gfx.rect(var0, var1 - var5 * 0.42F, var6 + var3 * 0.34F, var5 * 0.84F, var3 * 0.15F, var4);
   }

   private static void drawShieldIcon(GuiGraphics var0, float var1, float var2, float var3, int var4) {
      float var5 = var3 * 0.82F;
      float var6 = var1 - var5 * 0.5F;
      float var7 = var2 - var3 * 0.44F;
      Gfx.round(var0, var6, var7, var5, var3 * 0.46F, var3 * 0.12F, var4);
      Gfx.rect(var0, var6 + var5 * 0.12F, var7 + var3 * 0.4F, var5 * 0.76F, var3 * 0.22F, var4);
      Gfx.rect(var0, var6 + var5 * 0.28F, var7 + var3 * 0.6F, var5 * 0.44F, var3 * 0.16F, var4);
      Gfx.rect(var0, var1 - var5 * 0.14F, var7 + var3 * 0.74F, var5 * 0.28F, var3 * 0.12F, var4);
   }

   private static void drawHungerIcon(GuiGraphics var0, float var1, float var2, float var3, int var4) {
      float var5 = var3 * 0.32F;
      float var6 = var1 - var3 * 0.1F;
      float var7 = var2 - var3 * 0.08F;
      Gfx.circle(var0, var6, var7, var5, var4);
      Gfx.rect(var0, var6 - var5 * 0.55F, var7 - var5 * 0.95F, var5 * 1.1F, var5 * 0.9F, var4);
      float var8 = var6 + var5 * 0.55F;
      Gfx.line(var0, var8, var7 + var5 * 0.45F, var1 + var3 * 0.36F, var2 + var3 * 0.34F, Math.max(1.0F, var3 * 0.16F), -920071);
      Gfx.circle(var0, var1 + var3 * 0.36F, var2 + var3 * 0.34F, var3 * 0.12F, -920071);
   }

   public static void renderArmorDurability(GuiGraphics var0, LZConfig var1, boolean var2, float[] var3) {
      if (var0 != null && var1 != null && var1.extraHudEnabled && var1.extraHudArmorEnabled) {
         Minecraft var4 = Minecraft.getInstance();
         LocalPlayer var5 = var4 != null ? var4.player : null;
         ClientLevel var6 = var4 != null ? var4.level : null;
         if ((var5 == null || var6 == null) && !var2) {
            clearBox(var3);
         } else {
            int var7 = 0;
            boolean var8 = false;
            if (var5 != null) {
               for (int var9 = 0; var9 < 4; var9++) {
                  ItemStack var10 = var5.getItemBySlot(ARMOR_SLOTS[var9]);
                  if (var10 != null && !var10.isEmpty() && var10.isDamageableItem() && var10.getMaxDamage() > 0) {
                     int var11 = Math.max(1, var10.getMaxDamage());
                     int var12 = Math.max(0, var10.getDamageValue());
                     boolean var13 = var9 == 1 && var10.is(Items.ELYTRA);
                     updateArmorSlotCache(var9, var12, var11, var13);
                     FRAME_STACKS[var7] = var10;
                     FRAME_SLOT_INDICES[var7] = var9;
                     var7++;
                  } else {
                     clearArmorSlotCache(var9);
                  }
               }
            }

            if (var7 == 0) {
               if (!var2) {
                  clearBox(var3);
                  return;
               }

               var8 = true;
               var7 = 2;
            }

            float var66 = clampScale(var1.extraHudScale);
            int var67 = var0.guiWidth();
            int var68 = var0.guiHeight();
            String var69 = ExtraHud.font();
            boolean var70 = "minecraft".equals(var69);
            UiTheme var14 = ThemeRenderer.getTheme();
            float var15 = (var70 ? 6.1F : 6.3F) * var66;
            float var16 = 4.9F * var66;
            float var17 = 14.0F * var66;
            float var18 = 16.5F * var66;
            float var19 = 2.5F * var66;
            float var20 = 5.5F * var66;
            float var21 = 4.5F * var66;
            if (Math.abs(var16 - cachedBadgeMeasureFs) > 1.0E-4F) {
               cachedBadgeMeasureFs = var16;
               cachedElyBadgeW = Gfx.textWidth("ELY", Ui.FB, var16);
            }

            float var22 = 46.0F * var66;
            int var23 = -13315175;
            boolean var24 = false;
            if (var8) {
               if (Math.abs(var15 - cachedSampleFs) > 1.0E-4F) {
                  cachedSampleFs = var15;
                  cachedSampleDur0W = Gfx.textWidth("388 / 432", Ui.FB, var15);
                  cachedSampleDur1W = Gfx.textWidth("128 / 429", Ui.FB, var15);
               }

               var22 = Math.max(var22, cachedSampleDur0W + cachedElyBadgeW + 10.0F * var66);
               var23 = -13058568;
            } else {
               boolean var25 = Math.abs(var15 - cachedSlotMeasureFs) > 1.0E-4F;
               if (var25) {
                  cachedSlotMeasureFs = var15;
               }

               float var26 = 2.0F;

               for (int var27 = 0; var27 < var7; var27++) {
                  int var28 = FRAME_SLOT_INDICES[var27];
                  float var29 = cachedSlotRatio[var28];
                  slotAnim[var28] = Anim.approach(slotAnim[var28], var29, 18.0F);
                  if (var29 < var26) {
                     var26 = var29;
                     var23 = cachedSlotColor[var28];
                  }

                  if (var29 < 0.1F) {
                     var24 = true;
                  }

                  String var30 = cachedSlotText[var28];
                  if (var25 || !var30.equals(cachedSlotMeasureStr[var28])) {
                     cachedSlotMeasureStr[var28] = var30;
                     cachedSlotMeasureW[var28] = Gfx.textWidth(var30, Ui.FB, var15);
                  }

                  float var31 = cachedSlotMeasureW[var28];
                  if (lastSlotElytra[var28]) {
                     var31 += cachedElyBadgeW + 8.0F * var66;
                  }

                  if (var31 > var22) {
                     var22 = var31;
                  }
               }
            }

            float var71 = 94.0F * var66;
            float var72 = Math.min(var67 * 0.4F, 138.0F * var66);
            float var73 = Math.max(Math.min(var71, var72), Math.min(var72, var20 * 2.0F + 3.0F * var66 + var17 + 5.0F * var66 + var22 + 2.0F * var66));
            float var74 = var21 * 2.0F + var7 * var18 + (var7 - 1) * var19;
            float var75 = var67 - var73 - 8.0F;
            float var76 = 26.0F;
            if (var1.hudPlayer && ExtraHud.BOX[2][3] > 1.0F && var75 + var73 > ExtraHud.BOX[2][0] - 6.0F) {
               var76 = Math.max(var76, ExtraHud.BOX[2][1] + ExtraHud.BOX[2][3] + 4.0F);
            }

            float var77 = place(var1.extraHudArmorX, var75, var73, var67);
            float var32 = place(var1.extraHudArmorY, var76, var74, var68);
            writeBox(var3, var77, var32, var73, var74);
            boolean var33 = ExtraHud.round();
            boolean var34 = var14 == UiTheme.RE_GLASS || var14 == UiTheme.FOX_GLASS;
            float var35 = ExtraHud.rad((var34 ? 6.5F : (var14.isFlat ? 3.5F : 5.5F)) * var66);
            ExtraHud.drawSurface(var0, var77, var32, var73, var74, var35, var66);
            float var36 = 0.52F + 0.48F * (float)Math.sin(Anim.seconds() * 7.2);
            int var37 = var24 ? Col.lerp(-1096636, -219739, var36) : var23;
            float var38 = var33 ? Math.min(var35 * 0.65F, 4.0F * var66) : 0.0F;
            Gfx.round(var0, var77 + 1.2F * var66, var32 + var38, 1.8F * var66, Math.max(4.0F * var66, var74 - var38 * 2.0F), ExtraHud.rad(0.9F * var66), var37);
            int var39 = var34 ? ThemeRenderer.getSurfaceBg() : Col.alpha(ThemeRenderer.getCardBg(), 0.92F);
            int var40 = var34 ? ThemeRenderer.getTrackBg() : Col.alpha(ThemeRenderer.getBorder(), 0.55F);
            float var41 = ExtraHud.rad(3.2F * var66);
            float var42 = var77 + var73 - var20;
            float var43 = var32 + var21;

            for (int var44 = 0; var44 < var7; var44++) {
               ItemStack var45;
               String var46;
               float var47;
               float var48;
               int var49;
               boolean var50;
               if (var8) {
                  var45 = null;
                  if (var44 == 0) {
                     var46 = "388 / 432";
                     var47 = 0.8981481F;
                     var50 = true;
                  } else {
                     var46 = "128 / 429";
                     var47 = 0.2983683F;
                     var50 = false;
                  }

                  var48 = var47;
                  var49 = resolveDurabilityColor(var47);
               } else {
                  int var51 = FRAME_SLOT_INDICES[var44];
                  var45 = FRAME_STACKS[var44];
                  var46 = cachedSlotText[var51];
                  var47 = cachedSlotRatio[var51];
                  var48 = slotAnim[var51];
                  var49 = cachedSlotColor[var51];
                  var50 = lastSlotElytra[var51];
               }

               boolean var78 = var47 < 0.1F;
               if (var78) {
                  Gfx.round(
                     var0,
                     var77 + 4.0F * var66,
                     var43 - 0.5F * var66,
                     var73 - 8.0F * var66,
                     var18 + 1.0F * var66,
                     ExtraHud.rad(3.5F * var66),
                     Col.alpha(-1096636, 0.16F * var36)
                  );
               }

               float var52 = var77 + var20 + 1.8F * var66;
               float var53 = var43 + (var18 - var17) * 0.5F;
               int var54 = var50
                  ? Col.alpha(-13058568, 0.78F)
                  : (var78 ? Col.alpha(-1096636, 0.55F + 0.4F * var36) : Col.alpha(ThemeRenderer.getBorder(), 0.6F));
               Gfx.round(var0, var52, var53, var17, var17, var41, var39);
               Gfx.roundOutline(var0, var52, var53, var17, var17, var41, 0.55F, var54);
               if (var45 != null) {
                  float var55 = 0.7F * var66;
                  float var56 = 16.0F * var55;
                  float var57 = var52 + (var17 - var56) * 0.5F;
                  float var58 = var53 + (var17 - var56) * 0.5F;
                  var0.pose().pushMatrix();
                  var0.pose().translate(var57, var58);
                  var0.pose().scale(var55, var55);
                  var0.renderItem(var45, 0, 0);
                  var0.pose().popMatrix();
               } else {
                  Gfx.round(
                     var0,
                     var52 + 3.5F * var66,
                     var53 + 3.5F * var66,
                     var17 - 7.0F * var66,
                     var17 - 7.0F * var66,
                     ExtraHud.rad(2.0F * var66),
                     Col.alpha(var50 ? -13058568 : var49, 0.8F)
                  );
               }

               float var79 = var52 + var17 + 5.0F * var66;
               int var80 = var78 ? Col.lerp(-1096636, -219739, var36) : var49;
               float var81 = var43 + 2.0F * var66 + (var70 ? 0.0F : -0.2F * var66);
               if (var50) {
                  float var82 = cachedElyBadgeW + 5.0F * var66;
                  float var59 = 7.8F * var66;
                  float var60 = var43 + 1.5F * var66;
                  float var61 = ExtraHud.rad(ThemeRenderer.radius(var59 * 0.5F, 2.0F));
                  Gfx.round(var0, var79, var60, var82, var59, var61, Col.alpha(-13058568, 0.22F));
                  Gfx.roundOutline(var0, var79, var60, var82, var59, var61, 0.5F, Col.alpha(-13058568, 0.72F));
                  Gfx.textCentered(var0, "ELY", Ui.FB, var79 + var82 * 0.5F, var60 + (var59 - var16) * 0.5F - 0.1F * var66, var16, -13058568);
               }

               float var83 = var8 ? (var44 == 0 ? cachedSampleDur0W : cachedSampleDur1W) : cachedSlotMeasureW[FRAME_SLOT_INDICES[var44]];
               Gfx.text(var0, var46, Ui.FB, var42 - var83, var81, var15, var80);
               float var84 = var43 + var18 - 3.8F * var66;
               float var85 = Math.max(18.0F * var66, var42 - var79);
               float var86 = 2.2F * var66;
               float var62 = ExtraHud.rad(var86 * 0.5F);
               Gfx.round(var0, var79, var84, var85, var86, var62, var40);
               float var63 = Math.max(0.0F, Math.min(1.0F, var48));
               float var64 = var63 > 0.005F ? Math.max(var86, var85 * var63) : 0.0F;
               if (var64 > 0.0F) {
                  int var65 = var78 ? Col.alpha(var80, 0.45F + 0.55F * var36) : var80;
                  Gfx.round(var0, var79, var84, var64, var86, var62, var65);
               }

               var43 += var18 + var19;
            }
         }
      } else {
         clearBox(var3);
      }
   }

   public static String updateStatusCache(float var0, float var1, float var2, int var3, int var4) {
      int var5 = Math.round(Math.max(0.0F, var0) * 10.0F);
      int var6 = Math.round(Math.max(1.0F, var1) * 10.0F);
      int var7 = Math.round(Math.max(0.0F, var2) * 10.0F);
      if (var5 != lastHealthTenths || var6 != lastMaxHealthTenths || var7 != lastAbsorptionTenths) {
         lastHealthTenths = var5;
         lastMaxHealthTenths = var6;
         lastAbsorptionTenths = var7;
         String var8 = formatWholeOrTenths(var5);
         if (var7 > 0) {
            lastAbsorption = formatWholeOrTenths(var7);
            lastHealth = var8 + "+" + lastAbsorption;
         } else {
            lastAbsorption = "";
            lastHealth = var8 + "/" + formatWholeOrTenths(var6);
         }
      }

      if (var3 != lastFoodValue) {
         lastFoodValue = var3;
         lastFood = var3 + "/20";
      }

      if (var4 != lastArmorValue) {
         lastArmorValue = var4;
         lastArmor = var4 + "/20";
      }

      return lastHealth;
   }

   public static String updateXpCache(int var0) {
      int var1 = Math.max(0, var0);
      if (var1 != lastXpLevel) {
         lastXpLevel = var1;
         lastXpLevelStr = "Lv." + var1;
      }

      return lastXpLevelStr;
   }

   private static String formatWholeOrTenths(int var0) {
      int var1 = var0 / 10;
      int var2 = var0 % 10;
      return var2 == 0 ? Integer.toString(var1) : var1 + "." + var2;
   }

   private static void updateArmorSlotCache(int var0, int var1, int var2, boolean var3) {
      if (var1 != lastSlotDamage[var0] || var2 != lastSlotMaxDamage[var0] || var3 != lastSlotElytra[var0]) {
         lastSlotDamage[var0] = var1;
         lastSlotMaxDamage[var0] = var2;
         lastSlotElytra[var0] = var3;
         int var4 = Math.max(0, var2 - Math.max(0, var1));
         float var5 = var2 > 0 ? Math.max(0.0F, Math.min(1.0F, (float)var4 / var2)) : 0.0F;
         cachedSlotText[var0] = var4 + " / " + var2;
         cachedSlotRatio[var0] = var5;
         cachedSlotColor[var0] = resolveDurabilityColor(var5);
      }
   }

   private static void clearArmorSlotCache(int var0) {
      if (lastSlotDamage[var0] != -1) {
         lastSlotDamage[var0] = -1;
         lastSlotMaxDamage[var0] = -1;
         lastSlotElytra[var0] = false;
         cachedSlotText[var0] = "";
         cachedSlotRatio[var0] = 1.0F;
         cachedSlotColor[var0] = -13315175;
         slotAnim[var0] = 1.0F;
      }

      FRAME_STACKS[var0] = null;
   }

   public static int resolveDurabilityColor(float var0) {
      if (var0 > 0.5F) {
         return -13315175;
      } else {
         return var0 >= 0.2F ? -278748 : -1096636;
      }
   }

   private static float clampScale(float var0) {
      return Math.max(0.5F, Math.min(2.0F, var0 <= 0.0F ? 1.0F : var0));
   }

   private static float place(float var0, float var1, float var2, int var3) {
      float var4 = var0 < 0.0F ? var1 : var0 * var3;
      return Math.max(1.0F, Math.min(var3 - var2 - 1.0F, var4));
   }

   private static void writeBox(float[] var0, float var1, float var2, float var3, float var4) {
      if (var0 != null && var0.length >= 4) {
         var0[0] = var1;
         var0[1] = var2;
         var0[2] = var3;
         var0[3] = var4;
      }
   }

   private static void clearBox(float[] var0) {
      if (var0 != null && var0.length >= 4) {
         var0[0] = 0.0F;
         var0[1] = 0.0F;
         var0[2] = 0.0F;
         var0[3] = 0.0F;
      }
   }

   public static String getCachedHealthText() {
      return lastHealth;
   }

   public static String getCachedFoodText() {
      return lastFood;
   }

   public static String getCachedArmorText() {
      return lastArmor;
   }

   public static String getCachedXpLevelText() {
      return lastXpLevelStr;
   }
}
