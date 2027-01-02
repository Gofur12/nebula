package dev.nebula.client.mixin;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the vanilla inventory background with one of two Nebula layouts.
 * Vanilla continues to render labels, player preview, stacks, interactions and tooltips.
 */
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractContainerScreen<InventoryMenu> {
    // leftPos, menu, dst. milik AbstractContainerScreen: diwarisi, bukan di-@Shadow
    private InventoryScreenMixin() {
        super(null, null, null);
    }

    private static boolean nebula$inventoryHookReported = false;

    private static void skinPanel(GuiGraphics g, int x, int y, int w, int h,
                                  int top, int bottom, int accentA, int accentB, boolean crystal) {
        if (w <= 0 || h <= 0) return;
        int bevel = crystal ? 6 : 3;
        for (int row = 0; row < h; row++) {
            int inset = row < bevel ? bevel - row : (row >= h - bevel ? row - (h - bevel - 1) : 0);
            if (!crystal && row > h / 3 && row < h * 2 / 3) inset = 0;
            int rw = w - inset * 2;
            if (rw > 0) Draw.rect(g, x + inset, y + row, rw, 1,
                    Draw.lerp(top, bottom, row / (float)Math.max(1, h - 1)));
        }
        int hi = Draw.argb(0xFFFFFF, crystal ? 0.76f : 0.58f);
        int lo = Draw.argb(accentB, crystal ? 0.88f : 0.78f);
        Draw.line(g, x + bevel, y, x + w - bevel, y, hi);
        Draw.line(g, x, y + bevel, x, y + h - bevel, Draw.argb(accentA, 0.92f));
        Draw.line(g, x + bevel, y + h, x + w - bevel, y + h, lo);
        Draw.line(g, x + w, y + bevel, x + w, y + h - bevel, Draw.argb(accentB, 0.92f));
        Draw.line(g, x, y + bevel, x + bevel, y, hi);
        Draw.line(g, x + w - bevel, y, x + w, y + bevel, lo);
        Draw.line(g, x, y + h - bevel, x + bevel, y + h, lo);
        Draw.line(g, x + w - bevel, y + h, x + w, y + h - bevel, lo);
        if (!crystal) {
            Draw.line(g, x + 7, y + 2, x + w - 7, y + 2, Draw.argb(0xFFFFFF, 0.34f));
            Draw.line(g, x + 4, y + h / 2, x + 4, y + h / 2 + 4, Draw.argb(accentA, 0.92f));
            Draw.line(g, x + w - 4, y + h / 2 - 3, x + w - 4, y + h / 2 + 1, Draw.argb(accentB, 0.92f));
        } else {
            Draw.line(g, x + bevel + 2, y + 2, x + w / 2, y + 2, Draw.argb(0xFFFFFF, 0.52f));
            Draw.line(g, x + 2, y + bevel + 2, x + 2, y + h / 2, Draw.argb(accentA, 0.82f));
        }
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true, require = 1)
    private void nebula$inventoryGlass(GuiGraphics graphics, float partialTick,
                                       int mouseX, int mouseY, CallbackInfo ci) {
        NebulaConfig config = NebulaConfig.get();
        if (!nebula$inventoryHookReported) {
            nebula$inventoryHookReported = true;
            NebulaClient.LOGGER.info("[Nebula] InventoryScreenMixin renderBg hook active; inventorySkinEnabled={}, style={}",
                    config != null && config.inventorySkinEnabled, config == null ? -1 : config.inventorySkinStyle);
        }
        // With the bundled diorama active, vanilla renderBg runs and its texture is swapped.
        if (config == null || !config.menuSkin || !config.inventorySkinEnabled
                || dev.nebula.client.ui.render.NebulaGuiPack.active()) return;

        ci.cancel(); // Do not draw the vanilla inventory texture.
        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        boolean crystal = config.inventorySkinStyle == 1;
        int previousDrawQuality = Draw.quality;
        float previousDrawAlpha = Draw.alpha;
        Draw.quality = config.quality;
        Draw.alpha = 1.0f;
        try {

        int outerTop = Draw.argb(light ? 0xF7F5FF : theme.bgTop(), light ? 0.97f : 0.94f);
        int outerBottom = Draw.argb(light ? 0xE5E0F5 : theme.bgBottom(), light ? 0.97f : 0.94f);
        int panelTop = Draw.argb(light ? 0xFFFFFF : theme.bgTop(), light ? 0.88f : 0.70f);
        int panelBottom = Draw.argb(light ? 0xEDE9FA : theme.bgBottom(), light ? 0.84f : 0.58f);
        // Main floating chassis replaces the complete rectangular vanilla texture.
        // Survival inventory follows the same paired master + inventory-skin toggles as Creative and handled containers.
        skinPanel(graphics, leftPos, topPos, imageWidth, imageHeight, outerTop, outerBottom, theme.accent(), theme.accent2(), crystal);
        dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, leftPos + 1, topPos + 1,
                imageWidth - 2, imageHeight - 2, config.inventorySkinStyle, crystal ? 0.30f : 0.36f);

        // Separate portrait, crafting and storage surfaces make the new silhouette readable.
        skinPanel(graphics, leftPos + 7, topPos + 7, 72, 91, panelTop, panelBottom, theme.accent(), theme.accent2(), crystal);
        dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, leftPos + 8, topPos + 8,
                70, 89, config.inventorySkinStyle, 0.20f);

        skinPanel(graphics, leftPos + 84, topPos + 7, imageWidth - 91, 91, panelTop, panelBottom, theme.accent(), theme.accent2(), crystal);
        dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, leftPos + 85, topPos + 8,
                imageWidth - 93, 89, config.inventorySkinStyle, 0.18f);

        skinPanel(graphics, leftPos + 7, topPos + 103, imageWidth - 14, 55, panelTop, panelBottom, theme.accent(), theme.accent2(), crystal);
        dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, leftPos + 8, topPos + 104,
                imageWidth - 16, 53, config.inventorySkinStyle, 0.16f);


        // Hand-drawn corner facets and edge rails replace tiled decorative overlays.
        if (crystal) {
            Draw.line(graphics, leftPos + 10, topPos + 22, leftPos + 28, topPos + 9, Draw.argb(0xFFFFFF, 0.34f));
            Draw.line(graphics, leftPos + 28, topPos + 9, leftPos + 43, topPos + 9, Draw.argb(theme.accent2(), 0.48f));
            Draw.line(graphics, leftPos + imageWidth - 10, topPos + 22, leftPos + imageWidth - 28, topPos + 9, Draw.argb(0xFFFFFF, 0.34f));
            Draw.line(graphics, leftPos + imageWidth - 28, topPos + 9, leftPos + imageWidth - 43, topPos + 9, Draw.argb(theme.accent(), 0.48f));
            Draw.line(graphics, leftPos + 12, topPos + 100, leftPos + imageWidth / 2 - 18, topPos + 100, Draw.argb(0xFFFFFF, 0.30f));
            Draw.line(graphics, leftPos + imageWidth / 2 + 18, topPos + 100, leftPos + imageWidth - 12, topPos + 100, Draw.argb(theme.accent2(), 0.46f));
        } else {
            Draw.line(graphics, leftPos + 9, topPos + 18, leftPos + 9, topPos + 31, Draw.argb(theme.accent(), 0.92f));
            Draw.line(graphics, leftPos + 9, topPos + 31, leftPos + 22, topPos + 31, Draw.argb(theme.accent(), 0.92f));
            Draw.line(graphics, leftPos + imageWidth - 9, topPos + 18, leftPos + imageWidth - 9, topPos + 31, Draw.argb(theme.accent2(), 0.92f));
            Draw.line(graphics, leftPos + imageWidth - 9, topPos + 31, leftPos + imageWidth - 22, topPos + 31, Draw.argb(theme.accent2(), 0.92f));
        }

        if (crystal) {
            // Crystal Wave: layered flowing rails, offset highlights and separated glass tiles.
            int railY = topPos + 101;
            Draw.line(graphics, leftPos + 13, railY, leftPos + imageWidth - 13,
                    railY, Draw.argb(theme.accent(), light ? 0.78f : 0.88f));
            Draw.line(graphics, leftPos + 23, railY + 2, leftPos + imageWidth - 23,
                    railY + 2, Draw.argb(theme.accent2(), 0.52f));
            Draw.line(graphics, leftPos + 35, topPos + 5, leftPos + 59, topPos + 5,
                    Draw.argb(0xFFFFFF, light ? 0.78f : 0.48f));
            Draw.line(graphics, leftPos + imageWidth - 59, topPos + 5, leftPos + imageWidth - 35,
                    topPos + 5, Draw.argb(theme.accent2(), 0.72f));
            skinPanel(graphics, leftPos + 11, topPos + 97, imageWidth - 22, 5, Draw.argb(theme.accent(), 0.42f), Draw.argb(theme.accent2(), 0.16f), theme.accent(), theme.accent2(), crystal);
        } else {
            // Aurora Bar: continuous rails group each slot row into glass modules.
            for (int i = 0; i < menu.slots.size(); i++) {
                Slot slot = menu.slots.get(i);
                boolean firstInRow = true;
                for (int j = 0; j < i; j++) {
                    if (menu.slots.get(j).y == slot.y) { firstInRow = false; break; }
                }
                if (!firstInRow) continue;
                int minX = slot.x, maxX = slot.x;
                for (int j = i + 1; j < menu.slots.size(); j++) {
                    Slot other = menu.slots.get(j);
                    if (other.y == slot.y) {
                        minX = Math.min(minX, other.x);
                        maxX = Math.max(maxX, other.x);
                    }
                }
                int x = leftPos + minX - 4;
                int y = topPos + slot.y - 3;
                int w = maxX - minX + 26;
                skinPanel(graphics, x, y, w, 24, Draw.argb(light ? 0xFFFFFF : theme.bgTop(), light ? 0.74f : 0.56f), Draw.argb(theme.bgBottom(), light ? 0.72f : 0.48f), theme.accent(), theme.accent2(), crystal);
                Draw.line(graphics, x + 9, y + 1, x + w - 9, y + 1,
                        Draw.argb(0xFFFFFF, light ? 0.82f : 0.52f));
                Draw.line(graphics, x + 5, y + 12, x + 5, y + 18,
                        Draw.argb(theme.accent(), 0.76f));
                Draw.line(graphics, x + w - 5, y + 6, x + w - 5, y + 12,
                        Draw.argb(theme.accent2(), 0.82f));
            }
        }

        // Recreate the vanilla player preview after replacing its background texture.
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics,
                    leftPos + 51, topPos + 75, leftPos + 51, topPos + 75,
                    30, 0.0625F, (float) (leftPos + 51) - mouseX,
                    (float) (topPos + 25) - mouseY, minecraft.player);
        }

        // Slot wells are rendered here; vanilla draws the actual item stacks afterward.
        for (Slot slot : menu.slots) {
            int x = leftPos + slot.x - 1;
            int y = topPos + slot.y - 1;
            boolean hovered = mouseX >= x && mouseX < x + 18
                    && mouseY >= y && mouseY < y + 18;
            int slotTop = Draw.argb(light ? 0xFFFFFF : theme.bgTop(),
                    hovered ? (light ? 0.98f : 0.88f) : (crystal ? 0.68f : 0.48f));
            int slotBottom = Draw.argb(theme.bgBottom(), hovered ? 0.80f : 0.44f);
            skinPanel(graphics, x, y, 18, 18, slotTop, slotBottom, theme.accent(), theme.accent2(), crystal);
            dev.nebula.client.ui.render.MenuSkin.drawSlotTexture(graphics, x, y, 18, config.inventorySkinStyle, hovered ? 0.82f : 0.60f);

            if (crystal) {
                Draw.line(graphics, x + 3, y + 1, x + 14, y + 1,
                        Draw.argb(0xFFFFFF, light ? 0.82f : 0.58f));
                Draw.line(graphics, x + 2, y + 5, x + 2, y + 12,
                        Draw.argb(theme.accent2(), 0.56f));
            } else {
                Draw.line(graphics, x + 4, y + 1, x + 13, y + 1,
                        Draw.argb(0xFFFFFF, light ? 0.66f : 0.42f));
            }
        }
        } finally {
            Draw.quality = previousDrawQuality;
            Draw.alpha = previousDrawAlpha;
        }
    }
}
