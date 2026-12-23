package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.MenuSkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractScrollArea;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nebula scrollbar skin. Scroll position and pointer handling remain vanilla-owned. */
@Mixin(AbstractScrollArea.class)
public abstract class AbstractScrollAreaMixin {
    @Shadow protected abstract boolean scrollbarVisible();
    @Shadow protected abstract int scrollBarX();
    @Shadow protected abstract int scrollBarY();
    @Shadow protected abstract int scrollerHeight();

    @Inject(method = "renderScrollbar", at = @At("HEAD"), cancellable = true)
    private void nebula$renderScrollbar(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        NebulaConfig config = NebulaConfig.get();
        var screen = Minecraft.getInstance().screen;
        if (config == null || !config.menuSkin || screen == null || !MenuSkin.active(screen)) return;

        ci.cancel();
        AbstractScrollArea self = (AbstractScrollArea) (Object) this;
        if (!scrollbarVisible()) return;

        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        boolean crystal = config.inventorySkinStyle == 1;
        int x = scrollBarX();
        int y = self.getY() + 2;
        int trackHeight = Math.max(8, self.getHeight() - 4);
        int thumbY = scrollBarY();
        int thumbHeight = Math.max(8, scrollerHeight());
        int trackWidth = crystal ? 5 : 4;
        int thumbWidth = crystal ? 5 : 4;
        int track = Draw.argb(light ? 0xA9A2B9 : 0x080611, light ? 0.40f : 0.70f);
        int thumbTop = Draw.argb(theme.accent(), light ? 0.92f : 0.96f);
        int thumbBottom = Draw.argb(theme.accent2(), light ? 0.84f : 0.92f);
        boolean hovered = mouseX >= x - 2 && mouseX < x + 8
                && mouseY >= thumbY && mouseY < thumbY + thumbHeight;

        Draw.glassRound(graphics, x, y, trackWidth, trackHeight,
                crystal ? 2 : 0, track);
        Draw.roundGradient(graphics, x, thumbY, thumbWidth, thumbHeight,
                crystal ? 2 : 0,
                hovered ? Draw.lerp(thumbTop, 0xFFFFFFFF, 0.18f) : thumbTop,
                thumbBottom);
        Draw.outline(graphics, x, thumbY, thumbWidth, thumbHeight,
                crystal ? 2 : 0,
                Draw.argb(light ? theme.accent() : 0xFFFFFF, hovered ? 0.92f : 0.56f));
        if (crystal) {
            Draw.line(graphics, x + 1, thumbY + 3, x + 1,
                    thumbY + Math.max(3, thumbHeight - 3), Draw.argb(0xFFFFFF, 0.60f));
        } else {
            Draw.line(graphics, x + 1, thumbY + 3, x + 1,
                    thumbY + Math.max(3, thumbHeight - 3), Draw.argb(theme.accent2(), 0.88f));
        }
    }
}
