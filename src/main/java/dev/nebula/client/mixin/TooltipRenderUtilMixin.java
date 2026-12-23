package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Uses the bundled Crystal Wave/Aurora panel textures for tooltip surfaces.
 * Skins the vanilla tooltip panel while leaving Minecraft responsible for tooltip
 * layout, text, item data, advanced details and positioning.
 */
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil")
public abstract class TooltipRenderUtilMixin {
    @Inject(method = "renderTooltipBackground", at = @At("HEAD"), cancellable = true)
    private static void nebula$tooltipGlass(GuiGraphics graphics, int x, int y,
                                            int width, int height, int z,
                                            CallbackInfo ci) {
        NebulaConfig config = NebulaConfig.get();
        if (config == null || !config.menuSkin || !config.inventorySkinEnabled) return;

        ci.cancel();
        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        boolean crystal = config.inventorySkinStyle == 1;
        Draw.quality = config.quality;
        Draw.alpha = 1.0f;

        int radius = crystal ? 7 : 4;
        // Minecraft's native tooltip text uses bright semantic colours; keep a dark
        // glass surface even in Light UI so item names and enchantment details stay legible.
        int top = Draw.argb(light ? 0x302443 : theme.bgTop(), 0.97f);
        int bottom = Draw.argb(light ? 0x171024 : theme.bgBottom(), 0.96f);
        int rim = Draw.argb(theme.accent(), light ? 0.92f : 0.86f);
        int inner = Draw.argb(0xFFFFFF, light ? 0.34f : 0.22f);

        Draw.roundGradient(graphics, x - 2, y - 2, width + 4, height + 4,
                radius + 2, top, bottom);
        dev.nebula.client.ui.render.MenuSkin.drawPanelTexture(graphics, x, y, width, height,
                config.inventorySkinStyle, crystal ? 0.24f : 0.30f);
        Draw.outline(graphics, x - 2, y - 2, width + 4, height + 4,
                radius + 2, rim);
        Draw.outline(graphics, x - 1, y - 1, width + 2, height + 2,
                radius + 1, inner);

        if (crystal) {
            Draw.line(graphics, x + 5, y - 1, x + Math.max(5, width - 5), y - 1,
                    Draw.argb(theme.accent2(), light ? 0.72f : 0.56f));
        } else {
            Draw.roundGradient(graphics, x, y, width, Math.min(2, height), 1,
                    Draw.argb(theme.accent2(), light ? 0.62f : 0.54f),
                    Draw.argb(theme.accent(), light ? 0.22f : 0.20f));
        }
    }
}
