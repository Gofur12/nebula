package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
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
public abstract class InventoryScreenMixin {
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected int imageWidth;
    @Shadow protected int imageHeight;
    @Shadow @Final protected AbstractContainerMenu menu;

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
    private void nebula$inventoryGlass(GuiGraphics graphics, float partialTick,
                                       int mouseX, int mouseY, CallbackInfo ci) {
        NebulaConfig config = NebulaConfig.get();
        if (config == null || !config.inventorySkinEnabled) return;

        ci.cancel(); // Do not draw the vanilla inventory texture.
        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        boolean crystal = config.inventorySkinStyle == 1;
        Draw.quality = config.quality;
        Draw.alpha = 1.0f;

        int radius = Math.max(4, Math.min(14, config.uiRoundness / 7));
        int outerTop = Draw.argb(light ? 0xF7F5FF : theme.bgTop(), light ? 0.97f : 0.94f);
        int outerBottom = Draw.argb(light ? 0xE5E0F5 : theme.bgBottom(), light ? 0.97f : 0.94f);
        int panelTop = Draw.argb(light ? 0xFFFFFF : theme.bgTop(), light ? 0.88f : 0.70f);
        int panelBottom = Draw.argb(light ? 0xEDE9FA : theme.bgBottom(), light ? 0.84f : 0.58f);
        int rim = Draw.argb(light ? theme.accent() : 0xFFFFFF, light ? 0.72f : 0.42f);
        int softRim = Draw.argb(theme.accent2(), 0.34f);

        // Main floating chassis replaces the complete rectangular vanilla texture.
        // Inventory skin is intentionally independent from the general menu skin toggle.
        Draw.roundGradient(graphics, leftPos, topPos, imageWidth, imageHeight,
                radius + 3, outerTop, outerBottom);
        Draw.outline(graphics, leftPos, topPos, imageWidth, imageHeight, radius + 3, rim);
        Draw.outline(graphics, leftPos + 2, topPos + 2, imageWidth - 4, imageHeight - 4,
                radius + 1, softRim);

        // Separate portrait, crafting and storage surfaces make the new silhouette readable.
        Draw.roundGradient(graphics, leftPos + 7, topPos + 7, 72, 91,
                Math.max(5, radius), panelTop, panelBottom);
        Draw.outline(graphics, leftPos + 7, topPos + 7, 72, 91,
                Math.max(5, radius), Draw.argb(theme.accent(), 0.36f));
        Draw.roundGradient(graphics, leftPos + 84, topPos + 7, imageWidth - 91, 91,
                Math.max(5, radius), panelTop, panelBottom);
        Draw.outline(graphics, leftPos + 84, topPos + 7, imageWidth - 91, 91,
                Math.max(5, radius), Draw.argb(theme.accent2(), 0.34f));
        Draw.roundGradient(graphics, leftPos + 7, topPos + 103, imageWidth - 14, 55,
                Math.max(5, radius), panelTop, panelBottom);
        Draw.outline(graphics, leftPos + 7, topPos + 103, imageWidth - 14, 55,
                Math.max(5, radius), Draw.argb(theme.accent(), 0.30f));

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
            Draw.roundGradient(graphics, leftPos + 11, topPos + 97, imageWidth - 22, 5, 2,
                    Draw.argb(theme.accent(), 0.42f), Draw.argb(theme.accent2(), 0.16f));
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
                Draw.roundGradient(graphics, x, y, w, 24, Math.min(12, radius + 3),
                        Draw.argb(light ? 0xFFFFFF : theme.bgTop(), light ? 0.74f : 0.56f),
                        Draw.argb(theme.bgBottom(), light ? 0.72f : 0.48f));
                Draw.outline(graphics, x, y, w, 24, Math.min(12, radius + 3),
                        Draw.argb(theme.accent2(), 0.44f));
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
            int slotRadius = crystal ? Math.max(6, radius + 1) : Math.max(2, radius - 3);
            int slotTop = Draw.argb(light ? 0xFFFFFF : theme.bgTop(),
                    hovered ? (light ? 0.98f : 0.88f) : (crystal ? 0.68f : 0.48f));
            int slotBottom = Draw.argb(theme.bgBottom(), hovered ? 0.80f : 0.44f);
            Draw.roundGradient(graphics, x, y, 18, 18, slotRadius, slotTop, slotBottom);
            Draw.outline(graphics, x, y, 18, 18, slotRadius,
                    Draw.argb(hovered ? theme.accent() : (light ? theme.accent2() : 0xFFFFFF),
                            hovered ? 1.0f : (crystal ? 0.48f : 0.30f)));
            if (crystal) {
                Draw.line(graphics, x + 3, y + 1, x + 14, y + 1,
                        Draw.argb(0xFFFFFF, light ? 0.82f : 0.58f));
                Draw.line(graphics, x + 2, y + 5, x + 2, y + 12,
                        Draw.argb(theme.accent2(), 0.56f));
            } else {
                Draw.line(graphics, x + 4, y + 1, x + 13, y + 1,
                        Draw.argb(0xFFFFFF, light ? 0.66f : 0.42f));
            }
            if (hovered) {
                Draw.outline(graphics, x + 1, y + 1, 16, 16, Math.max(1, slotRadius - 1),
                        Draw.argb(theme.accent(), 0.58f));
            }
        }
    }
}
