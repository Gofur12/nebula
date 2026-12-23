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
            int radius = crystal ? 7 : 2;
            int top = Draw.argb(light ? 0xF7F3FF : theme.bgTop(), light ? 0.90f : 0.78f);
            int bottom = Draw.argb(light ? 0xE4DDF3 : theme.bgBottom(), light ? 0.88f : 0.72f);
            Draw.glassRound(graphics, x, y, width, height, radius, top);
            Draw.roundGradient(graphics, x + 1, y + 1, Math.max(1, width - 2),
                    Math.max(1, height - 2), Math.max(1, radius - 1), top, bottom);
            MenuSkin.drawPanelTexture(graphics, x + 1, y + 1, Math.max(1, width - 2),
                    Math.max(1, height - 2), config.inventorySkinStyle, crystal ? 0.20f : 0.30f);
            Draw.outline(graphics, x, y, width, height, radius,
                    Draw.argb(light ? theme.accent() : 0xFFFFFF, crystal ? 0.54f : 0.38f));
            Draw.line(graphics, x + radius + 2, y + 2,
                    x + Math.max(radius + 2, width - radius - 2), y + 2,
                    Draw.argb(0xFFFFFF, crystal ? 0.46f : 0.30f));
        } finally {
            Draw.quality = oldQuality;
            Draw.alpha = oldAlpha;
        }
    }
}
