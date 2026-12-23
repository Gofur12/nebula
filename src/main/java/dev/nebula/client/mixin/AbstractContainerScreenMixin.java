package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Shared skin pass for handled screens. It paints after each screen-specific
 * background and before Minecraft renders slot contents and item stacks.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected int imageWidth;
    @Shadow protected int imageHeight;
    @Shadow @Final protected AbstractContainerMenu menu;

    private static void nebula$panel(GuiGraphics g, int x, int y, int w, int h,
                                     int top, int bottom, int accent, int accent2,
                                     boolean crystal) {
        if (w < 2 || h < 2) return;
        int cut = crystal ? 6 : 3;
        for (int row = 0; row < h; row++) {
            int inset = row < cut ? cut - row : row >= h - cut ? row - (h - cut - 1) : 0;
            int width = w - inset * 2;
            if (width > 0) Draw.rect(g, x + inset, y + row, width, 1,
                    Draw.lerp(top, bottom, row / (float) Math.max(1, h - 1)));
        }
        Draw.line(g, x + cut, y, x + w - cut, y, Draw.argb(0xFFFFFF, crystal ? 0.78f : 0.62f));
        Draw.line(g, x, y + cut, x, y + h - cut, Draw.argb(accent, 0.92f));
        Draw.line(g, x + cut, y + h, x + w - cut, y + h, Draw.argb(accent2, 0.92f));
        Draw.line(g, x + w, y + cut, x + w, y + h - cut, Draw.argb(accent2, 0.88f));
        if (!crystal) {
            Draw.line(g, x + 8, y + 2, x + w - 8, y + 2, Draw.argb(0xFFFFFF, 0.36f));
            Draw.line(g, x + 4, y + h / 2, x + 4, y + h / 2 + 4, Draw.argb(accent, 0.86f));
        } else {
            Draw.line(g, x + cut + 2, y + 2, x + w / 2, y + 2, Draw.argb(0xFFFFFF, 0.48f));
        }
    }

    @Inject(method = "render", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V",
            shift = At.Shift.AFTER
    ))
    private void nebula$skinHandledScreens(GuiGraphics graphics, int mouseX, int mouseY,
                                           float partialTick, CallbackInfo ci) {
        if (((Object) this) instanceof InventoryScreen || ((Object) this) instanceof CreativeModeInventoryScreen) return;
        NebulaConfig config = NebulaConfig.get();
        if (config == null || !config.inventorySkinEnabled) return;

        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        boolean crystal = config.inventorySkinStyle == 1;
        int previousDrawQuality = Draw.quality;
        float previousDrawAlpha = Draw.alpha;
        Draw.quality = config.quality;
        Draw.alpha = 1.0f;

        int chassisTop = Draw.argb(light ? 0xF8F6FF : theme.bgTop(), 0.97f);
        int chassisBottom = Draw.argb(light ? 0xE4DFF2 : theme.bgBottom(), 0.96f);
        int panelTop = Draw.argb(light ? 0xFFFFFF : theme.bgTop(), crystal ? 0.88f : 0.76f);
        int panelBottom = Draw.argb(light ? 0xEAE5F8 : theme.bgBottom(), crystal ? 0.82f : 0.66f);

        // Replace the vanilla texture within its original dimensions. Titles, labels,
        // slot coordinates, item rendering and click handling remain native.
        nebula$panel(graphics, leftPos, topPos, imageWidth, imageHeight,
                chassisTop, chassisBottom, theme.accent(), theme.accent2(), crystal);
        dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, leftPos + 1, topPos + 1,
                imageWidth - 2, imageHeight - 2, config.inventorySkinStyle, crystal ? 0.24f : 0.32f);

        // Frame the full dynamic slot grid: works with single/double chests and
        // other handled screens without hard-coded menu dimensions.
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (Slot slot : menu.slots) {
            minX = Math.min(minX, slot.x);
            minY = Math.min(minY, slot.y);
            maxX = Math.max(maxX, slot.x + 16);
            maxY = Math.max(maxY, slot.y + 16);
        }
        if (minX != Integer.MAX_VALUE) {
            int pad = 7;
            nebula$panel(graphics, leftPos + minX - pad, topPos + minY - pad,
                    maxX - minX + pad * 2, maxY - minY + pad * 2,
                    panelTop, panelBottom, theme.accent(), theme.accent2(), crystal);
            dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, leftPos + minX - pad + 1,
                    topPos + minY - pad + 1, maxX - minX + pad * 2 - 2,
                    maxY - minY + pad * 2 - 2, config.inventorySkinStyle, 0.20f);
        }

        // Draw angular glass slot wells underneath the vanilla item stacks.
        for (Slot slot : menu.slots) {
            int x = leftPos + slot.x - 1;
            int y = topPos + slot.y - 1;
            boolean hovered = mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18;
            int top = Draw.argb(light ? 0xFFFFFF : theme.bgTop(),
                    hovered ? 0.98f : (crystal ? 0.72f : 0.58f));
            int bottom = Draw.argb(theme.bgBottom(), hovered ? 0.88f : 0.52f);
            nebula$panel(graphics, x, y, 18, 18, top, bottom,
                    theme.accent(), theme.accent2(), crystal);
            Draw.line(graphics, x + 3, y + 1, x + 14, y + 1,
                    Draw.argb(0xFFFFFF, hovered ? 0.88f : 0.56f));
            if (hovered) Draw.line(graphics, x + 2, y + 4, x + 2, y + 13,
                    Draw.argb(theme.accent2(), 0.98f));
        }
        Draw.quality = previousDrawQuality;
        Draw.alpha = previousDrawAlpha;
    }
}
