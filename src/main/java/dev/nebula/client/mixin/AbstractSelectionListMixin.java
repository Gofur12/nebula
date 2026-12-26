package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.MenuSkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nebula glass surface for world, server, and other vanilla selection lists. */
@Mixin(AbstractSelectionList.class)
public abstract class AbstractSelectionListMixin {
    @Inject(method = "renderListBackground", at = @At("HEAD"), cancellable = true)
    private void nebula$renderListBackground(GuiGraphics graphics, CallbackInfo ci) {
        NebulaConfig config = NebulaConfig.get();
        var screen = Minecraft.getInstance().screen;
        if (screen != null && dev.nebula.client.ui.menu.SelectMenu.applies(screen)) {
            ci.cancel(); // panel kaca sudah ada di belakang, cukup gambar kartunya
            dev.nebula.client.ui.menu.SelectMenuSkin.rows(graphics, (AbstractSelectionList<?>) (Object) this);
            return;
        }
        if (config == null || !config.menuSkin || screen == null || !MenuSkin.active(screen)) return;

        ci.cancel();
        AbstractSelectionList<?> list = (AbstractSelectionList<?>) (Object) this;
        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        boolean crystal = config.inventorySkinStyle == 1;
        int oldQuality = Draw.quality;
        float oldAlpha = Draw.alpha;
        try {
            Draw.quality = config.quality;
            Draw.alpha = 1f;
            int x = list.getX();
            int y = list.getY();
            int width = list.getWidth();
            int height = list.getHeight();
            // Pixel Modern silhouette: both palettes use stepped near-square corners.
            int radius = crystal ? 2 : 0;
            int top = Draw.argb(light ? 0xF7F3FF : theme.bgTop(), light ? 0.90f : 0.78f);
            int bottom = Draw.argb(light ? 0xE4DDF3 : theme.bgBottom(), light ? 0.88f : 0.72f);
            int rim = Draw.argb(light ? theme.accent() : 0xFFFFFF, crystal ? 0.56f : 0.42f);
            Draw.glassRound(graphics, x, y, width, height, radius, top);
            Draw.roundGradient(graphics, x + 1, y + 1, Math.max(1, width - 2),
                    Math.max(1, height - 2), radius, top, bottom);
            MenuSkin.drawPanelTexture(graphics, x + 1, y + 1, Math.max(1, width - 2),
                    Math.max(1, height - 2), config.inventorySkinStyle, crystal ? 0.20f : 0.30f);
            Draw.glassOutline(graphics, x, y, width, height, radius, rim);
            Draw.outline(graphics, x + 1, y + 1, Math.max(1, width - 2),
                    Math.max(1, height - 2), 0,
                    Draw.argb(theme.accent(), crystal ? 0.28f : 0.18f));

            // A thin top reflection and paired side rails frame the scrolling content
            // without crossing the text/item region or changing vanilla row layout.
            int inset = crystal ? 4 : 3;
            Draw.line(graphics, x + inset, y + 2, x + Math.max(inset, width - inset), y + 2,
                    Draw.argb(0xFFFFFF, crystal ? 0.48f : 0.34f));
            Draw.line(graphics, x + 1, y + 4, x + 1, y + Math.max(4, height - 5),
                    Draw.argb(theme.accent(), crystal ? 0.64f : 0.78f));
            Draw.line(graphics, x + width - 2, y + 4, x + width - 2,
                    y + Math.max(4, height - 5),
                    Draw.argb(theme.accent2(), crystal ? 0.56f : 0.78f));
            if (crystal) {
                Draw.rect(graphics, x + 3, y + 3, 3, 1, Draw.argb(0xFFFFFF, 0.72f));
                Draw.rect(graphics, x + width - 6, y + height - 4, 3, 1,
                        Draw.argb(theme.accent2(), 0.82f));
            } else {
                Draw.rect(graphics, x + 2, y + 7, 2, 3, Draw.argb(theme.accent(), 0.90f));
                Draw.rect(graphics, x + width - 4, y + height - 10, 2, 3,
                        Draw.argb(theme.accent2(), 0.90f));
            }
        } finally {
            Draw.quality = oldQuality;
            Draw.alpha = oldAlpha;
        }
    }

    /** Sembunyikan garis pemisah dan kotak seleksi vanilla di layar dunia/server. */
    @Inject(method = {"renderListSeparators", "renderSelection"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void nebula$hideVanillaDecor(CallbackInfo ci) {
        var screen = Minecraft.getInstance().screen;
        if (screen != null && dev.nebula.client.ui.menu.SelectMenu.applies(screen)) ci.cancel();
    }
}
