package dev.nebula.client.mixin;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies the Nebula inventory chassis to Creative Inventory as well.
 * Creative category tabs and vanilla item/slot interaction remain handled by Minecraft.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin
        extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
    // leftPos, menu, dst. diwarisi dari AbstractContainerScreen
    private CreativeModeInventoryScreenMixin() {
        super(null, null, null);
    }
    private static boolean nebula$inventoryHookReported = false;

    private static void panel(GuiGraphics g, int x, int y, int w, int h,
                              int top, int bottom, int accent, int accent2, boolean crystal) {
        if (w <= 0 || h <= 0) return;
        int bevel = crystal ? 7 : 4;
        for (int row = 0; row < h; row++) {
            int inset = row < bevel ? bevel - row : row >= h - bevel ? row - (h - bevel - 1) : 0;
            int width = w - inset * 2;
            if (width > 0) Draw.rect(g, x + inset, y + row, width, 1,
                    Draw.lerp(top, bottom, row / (float)Math.max(1, h - 1)));
        }
        Draw.line(g, x + bevel, y, x + w - bevel, y, Draw.argb(0xFFFFFF, 0.88f));
        Draw.line(g, x, y + bevel, x, y + h - bevel, Draw.argb(accent, 0.95f));
        Draw.line(g, x + bevel, y + h, x + w - bevel, y + h, Draw.argb(accent2, 0.95f));
        Draw.line(g, x + w, y + bevel, x + w, y + h - bevel, Draw.argb(accent2, 0.95f));
        Draw.line(g, x, y + bevel, x + bevel, y, Draw.argb(0xFFFFFF, 0.78f));
        Draw.line(g, x + w - bevel, y, x + w, y + bevel, Draw.argb(accent2, 0.88f));
        if (!crystal) {
            Draw.line(g, x + 10, y + 2, x + w - 10, y + 2, Draw.argb(0xFFFFFF, 0.42f));
            Draw.line(g, x + 5, y + h / 2, x + 5, y + h / 2 + 5, Draw.argb(accent, 0.9f));
        }
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true, require = 1)
    private void nebula$creativeInventoryGlass(GuiGraphics graphics, float partialTick,
                                               int mouseX, int mouseY, CallbackInfo ci) {
        NebulaConfig config = NebulaConfig.get();
        if (!nebula$inventoryHookReported) {
            nebula$inventoryHookReported = true;
            NebulaClient.LOGGER.info("[Nebula] CreativeModeInventoryScreenMixin renderBg hook active; inventorySkinEnabled={}, style={}",
                    config != null && config.inventorySkinEnabled, config == null ? -1 : config.inventorySkinStyle);
        }
        // With the bundled diorama active, vanilla renderBg runs and its texture is swapped.
        if (config == null || !config.menuSkin || !config.inventorySkinEnabled
                || dev.nebula.client.ui.render.NebulaGuiPack.active()) return;

        ci.cancel();
        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        boolean crystal = config.inventorySkinStyle == 1;
        int previousDrawQuality = Draw.quality;
        float previousDrawAlpha = Draw.alpha;
        Draw.quality = config.quality;
        Draw.alpha = 1.0f;
        try {

        int baseTop = Draw.argb(light ? 0xF8F5FF : theme.bgTop(), 0.99f);
        int baseBottom = Draw.argb(light ? 0xE5DFF4 : theme.bgBottom(), 0.99f);
        int surfaceTop = Draw.argb(light ? 0xFFFFFF : theme.bgTop(), 0.94f);
        int surfaceBottom = Draw.argb(light ? 0xEAE5F8 : theme.bgBottom(), 0.91f);

        // Full opaque chassis: vanilla's grey creative-inventory texture is not drawn.
        panel(graphics, leftPos, topPos, imageWidth, imageHeight,
                baseTop, baseBottom, theme.accent(), theme.accent2(), crystal);
        dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, leftPos + 1, topPos + 1,
                imageWidth - 2, imageHeight - 2, config.inventorySkinStyle, crystal ? 0.24f : 0.32f);

        // Distinct glass zones for the avatar/equipment area and the item catalogue.
        int portraitW = Math.min(72, imageWidth / 3);
        panel(graphics, leftPos + 7, topPos + 7, portraitW, Math.min(82, imageHeight - 14),
                surfaceTop, surfaceBottom, theme.accent(), theme.accent2(), crystal);
        dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, leftPos + 8, topPos + 8,
                portraitW - 2, Math.min(80, imageHeight - 16), config.inventorySkinStyle, 0.18f);
        panel(graphics, leftPos + portraitW + 14, topPos + 7,
                Math.max(1, imageWidth - portraitW - 21), Math.min(82, imageHeight - 14),
                surfaceTop, surfaceBottom, theme.accent(), theme.accent2(), crystal);
        dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, leftPos + portraitW + 15, topPos + 8,
                Math.max(1, imageWidth - portraitW - 23), Math.max(1, Math.min(80, imageHeight - 16)),
                config.inventorySkinStyle, 0.18f);
        panel(graphics, leftPos + 7, topPos + 94, imageWidth - 14,
                Math.max(1, imageHeight - 101), surfaceTop, surfaceBottom,
                theme.accent(), theme.accent2(), crystal);
        dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, leftPos + 8, topPos + 95,
                imageWidth - 16, Math.max(1, imageHeight - 103), config.inventorySkinStyle, 0.16f);

        // Rebuild the player preview in the same central portrait zone.
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            int px = leftPos + Math.min(imageWidth - 25, portraitW + 24);
            int py = topPos + Math.min(imageHeight - 12, 76);
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics,
                    px, py, px, py, 30, 0.0625F,
                    (float) px - mouseX, (float) (topPos + 25) - mouseY, minecraft.player);
        }

        // Draw custom angular wells; Minecraft still draws item stacks and handles clicks.
        for (Slot slot : menu.slots) {
            int x = leftPos + slot.x - 1;
            int y = topPos + slot.y - 1;
            boolean hovered = mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18;
            int a = Draw.argb(light ? 0xFFFFFF : theme.bgTop(),
                    hovered ? 0.96f : (crystal ? 0.80f : 0.62f));
            int b = Draw.argb(theme.bgBottom(), hovered ? 0.88f : 0.68f);
            panel(graphics, x, y, 18, 18, a, b, theme.accent(), theme.accent2(), crystal);
            dev.nebula.client.ui.render.MenuSkin.drawSlotTexture(graphics, x, y, 18, config.inventorySkinStyle, hovered ? 0.84f : 0.62f);
            Draw.line(graphics, x + 3, y + 1, x + 14, y + 1, Draw.argb(0xFFFFFF, 0.72f));
        }
        } finally {
            Draw.quality = previousDrawQuality;
            Draw.alpha = previousDrawAlpha;
        }
    }
}
