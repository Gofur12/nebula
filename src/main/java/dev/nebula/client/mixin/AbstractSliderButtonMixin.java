package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the Nebula glass track and thumb to vanilla option sliders. */
@Mixin(AbstractSliderButton.class)
public abstract class AbstractSliderButtonMixin {
    @Shadow protected double value;

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void nebula$renderSlider(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        NebulaConfig c = NebulaConfig.get();
        if (!c.menuSkin) return;
        var screen = Minecraft.getInstance().screen;
        if (screen == null || !dev.nebula.client.ui.render.MenuSkin.active(screen)) return;

        AbstractSliderButton self = (AbstractSliderButton) (Object) this;
        int x = self.getX(), y = self.getY(), w = self.getWidth(), h = self.getHeight();
        Theme t = ThemeManager.current();
        boolean hovered = self.isActive() && (self.isFocused()
                || mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h);
        int trackY = y + h / 2 - 2;
        Draw.glassRound(g, x, trackY, w, 4, 2, Draw.argb(t.bgBottom(), 0.88f));
        int fillW = Math.max(0, Math.min(w, (int) Math.round(w * value)));
        if (fillW > 0) Draw.roundGradient(g, x, trackY, fillW, 4, 2,
                Draw.argb(t.accent(), 0.98f), Draw.argb(t.accent2(), 0.92f));
        int knobX = x + fillW;
        if (hovered) Draw.glow(g, knobX - 5, y + h / 2 - 5, 10, 10, 5, t.accent(), 0.38f * c.glow / 100f);
        Draw.circle(g, knobX, y + h / 2, 5, Draw.argb(0xFFFFFF, 0.96f));
        Draw.ring(g, knobX, y + h / 2, 5, Draw.argb(t.accent(), 0.92f));
        Component label = self.getMessage();
        var font = Minecraft.getInstance().font;
        int tw = font.width(label);
        // Keep the option value inside the slider's own hitbox; drawing it above
        // the widget caused adjacent rows to collide on compact Android layouts.
        int labelX = x + Math.max(6, (w - tw) / 2);
        g.enableScissor(x + 4, y, x + w - 4, y + h);
        try {
            g.drawString(font, label, labelX, y + (h - font.lineHeight) / 2,
                    Draw.col(self.isActive() ? 0xFFF4EEFF : 0xFF8F83A6), false);
        } finally {
            g.disableScissor();
        }
        ci.cancel();
    }
}
