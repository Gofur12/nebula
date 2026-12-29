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
    @Inject(method = "mouseScrolled", at = @At("RETURN"), require = 0)
    private void soundify$scroll(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        var client = Minecraft.getInstance();
        if (Boolean.TRUE.equals(cir.getReturnValue()) && client.level != null && client.screen != null)
            com.soundify.sound.SoundifyPlayback.ui("tab_click", 1.0F, 0.25F);
    }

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

        // Recessed chassis rail: the track stays subtle while its stepped edge
        // remains readable against both dark and light menu backdrops.
        Draw.glassRound(graphics, x - 1, y, trackWidth + 2, trackHeight,
                crystal ? 2 : 0, track);
        Draw.outline(graphics, x - 1, y, trackWidth + 2, trackHeight,
                crystal ? 2 : 0,
                Draw.argb(light ? theme.accent() : 0xFFFFFF, crystal ? 0.34f : 0.24f));
        Draw.line(graphics, x, y + 3, x, y + Math.max(3, trackHeight - 3),
                Draw.argb(theme.accent(), crystal ? 0.34f : 0.48f));
        Draw.line(graphics, x + trackWidth, y + 3, x + trackWidth,
                y + Math.max(3, trackHeight - 3),
                Draw.argb(theme.accent2(), crystal ? 0.30f : 0.44f));

        // Thumb is an independent glass module with a crisp inner bevel and
        // short terminal marks; no text or list rows are covered.
        Draw.roundGradient(graphics, x, thumbY, thumbWidth, thumbHeight,
                crystal ? 2 : 0,
                hovered ? Draw.lerp(thumbTop, 0xFFFFFFFF, 0.18f) : thumbTop,
                thumbBottom);
        Draw.glassOutline(graphics, x, thumbY, thumbWidth, thumbHeight,
                crystal ? 2 : 0,
                Draw.argb(light ? theme.accent() : 0xFFFFFF, hovered ? 0.92f : 0.56f));
        Draw.outline(graphics, x + 1, thumbY + 1, Math.max(1, thumbWidth - 2),
                Math.max(1, thumbHeight - 2), 0,
                Draw.argb(theme.accent2(), hovered ? 0.62f : 0.34f));
        if (crystal) {
            Draw.line(graphics, x + 1, thumbY + 3, x + 1,
                    thumbY + Math.max(3, thumbHeight - 3), Draw.argb(0xFFFFFF, 0.60f));
            Draw.rect(graphics, x + 1, thumbY + 1, Math.max(1, thumbWidth - 2), 1,
                    Draw.argb(0xFFFFFF, 0.52f));
        } else {
            Draw.line(graphics, x + 1, thumbY + 3, x + 1,
                    thumbY + Math.max(3, thumbHeight - 3), Draw.argb(theme.accent2(), 0.88f));
            Draw.rect(graphics, x, thumbY + 1, thumbWidth, 1,
                    Draw.argb(0xFFFFFF, 0.40f));
        }
        if (thumbHeight >= 14) {
            Draw.rect(graphics, x + 1, thumbY + 4, Math.max(1, thumbWidth - 2), 1,
                    Draw.argb(0xFFFFFF, hovered ? 0.52f : 0.28f));
            Draw.rect(graphics, x + 1, thumbY + thumbHeight - 5,
                    Math.max(1, thumbWidth - 2), 1,
                    Draw.argb(theme.accent2(), hovered ? 0.72f : 0.48f));
        }
    }
}
