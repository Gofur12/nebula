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
        boolean light = ThemeManager.LIGHT_ID.equals(t.id());
        boolean hovered = self.isActive() && (self.isFocused()
                || mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h);
        boolean crystal = c.inventorySkinStyle == 1;
        int trackY = y + h - 4;
        int trackHeight = crystal ? 4 : 3;
        int trackRadius = crystal ? 2 : 0;
        Draw.glassRound(g, x + 1, trackY - trackHeight / 2, Math.max(1, w - 2), trackHeight, trackRadius, Draw.argb(t.bgBottom(), 0.88f));
        int fillW = Math.max(0, Math.min(w - 2, (int) Math.round((w - 2) * value)));
        if (fillW > 0) Draw.roundGradient(g, x + 1, trackY - trackHeight / 2, fillW, trackHeight, trackRadius,
                Draw.argb(t.accent(), 0.98f), Draw.argb(t.accent2(), 0.92f));
        int knobX = x + 1 + fillW;
        if (hovered && c.glowEnabled && c.glow > 0)
            Draw.glow(g, knobX - 5, trackY - 5, 10, 10, 5, t.accent(), (light ? 0.10f : 0.22f) * c.glow / 100f);
        if (crystal) {
            Draw.circle(g, knobX, trackY, 4, Draw.argb(0xFFFFFF, 0.96f));
            Draw.ring(g, knobX, trackY, 4, Draw.argb(t.accent(), 0.92f));
        } else {
            Draw.roundGradient(g, knobX - 4, trackY - 4, 8, 8, 1,
                    Draw.argb(0xFFFFFF, 0.98f), Draw.argb(t.accent2(), 0.96f));
            Draw.outline(g, knobX - 4, trackY - 4, 8, 8, 1, Draw.argb(t.accent(), 0.98f));
        }
        Component label = self.getMessage();
        var font = Minecraft.getInstance().font;
        String raw = label.getString();
        int available = Math.max(0, w - 8);
        String fitted = dev.nebula.client.ui.render.MenuSkin.fitLabel(raw, font, available);
        Component fittedLabel = dev.nebula.client.font.FontManager.styled(fitted);
        // The value is now on its own top line; the track and thumb sit below it.
        g.enableScissor(x + 4, y, x + w - 4, y + h - 6);
        try {
            g.drawString(font, fittedLabel, x + 4, y + 1,
                    Draw.col(light
                            ? (self.isActive() ? 0xFF242033 : 0xFF777184)
                            : (self.isActive() ? 0xFFF4EEFF : 0xFF8F83A6)), false);
        } finally {
            g.disableScissor();
        }
        ci.cancel();
    }
}
