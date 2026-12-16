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
        int trackY = y + h - 4;
        Draw.glassRound(g, x + 1, trackY - 2, Math.max(1, w - 2), 4, 2, Draw.argb(t.bgBottom(), 0.88f));
        int fillW = Math.max(0, Math.min(w - 2, (int) Math.round((w - 2) * value)));
        if (fillW > 0) Draw.roundGradient(g, x + 1, trackY - 2, fillW, 4, 2,
                Draw.argb(t.accent(), 0.98f), Draw.argb(t.accent2(), 0.92f));
        int knobX = x + 1 + fillW;
        if (hovered) Draw.glow(g, knobX - 5, trackY - 5, 10, 10, 5, t.accent(), 0.38f * c.glow / 100f);
        Draw.circle(g, knobX, trackY, 4, Draw.argb(0xFFFFFF, 0.96f));
        Draw.ring(g, knobX, trackY, 4, Draw.argb(t.accent(), 0.92f));
        Component label = self.getMessage();
        var font = Minecraft.getInstance().font;
        String raw = label.getString();
        int available = Math.max(0, w - 8);
        while (!raw.isEmpty() && font.width(raw) > available) raw = raw.substring(0, raw.length() - 1);
        if (!raw.equals(label.getString()) && available >= font.width("…")) raw += "…";
        // The value is now on its own top line; the track and thumb sit below it.
        g.enableScissor(x + 4, y, x + w - 4, y + h - 6);
        try {
            g.drawString(font, raw, x + 4, y + 1,
                    Draw.col(self.isActive() ? 0xFFF4EEFF : 0xFF8F83A6), false);
        } finally {
            g.disableScissor();
        }
        ci.cancel();
    }
}
