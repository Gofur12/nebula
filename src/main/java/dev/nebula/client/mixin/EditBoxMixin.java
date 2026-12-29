package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.MenuSkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds a Nebula glass frame to text inputs while leaving native editing and caret logic intact. */
@Mixin(EditBox.class)
public abstract class EditBoxMixin {
    @Inject(method = "insertText", at = @At("TAIL"), require = 0)
    private void soundify$textInput(String text, CallbackInfo ci) {
        if (text == null || text.isEmpty()) return;
        var client = Minecraft.getInstance();
        if (client.level != null && client.screen != null && ((EditBox) (Object) this).isFocused())
            com.soundify.sound.SoundifyPlayback.ui("type", 1.0F, 0.45F);
    }

    @Inject(method = "renderWidget", at = @At("TAIL"))
    private void nebula$glassInput(GuiGraphics graphics, int mouseX, int mouseY,
                                   float partialTick, CallbackInfo ci) {
        NebulaConfig config = NebulaConfig.get();
        var screen = Minecraft.getInstance().screen;
        if (config == null || !config.menuSkin || screen == null || !MenuSkin.active(screen)) return;

        EditBox box = (EditBox) (Object) this;
        int x = box.getX(), y = box.getY(), w = box.getWidth(), h = box.getHeight();
        if (w < 4 || h < 4) return;

        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        boolean crystal = config.inventorySkinStyle == 1;
        boolean focused = box.isFocused();
        boolean hovered = box.isActive() && mouseX >= x && mouseX < x + w
                && mouseY >= y && mouseY < y + h;
        // Keep the input silhouette aligned with Pixel Modern: near-square Crystal, square Aurora.
        int radius = crystal ? 2 : 0;
        int edge = Draw.argb(focused ? theme.accent() : (light ? theme.accent() : 0xFFFFFF),
                focused ? 0.92f : hovered ? 0.62f : 0.34f);
        Draw.outline(graphics, x, y, w, h, radius, edge);
        Draw.line(graphics, x + radius + 2, y + 1, x + w - radius - 2, y + 1,
                Draw.argb(0xFFFFFF, crystal ? 0.38f : 0.24f));
        if (focused) {
            Draw.line(graphics, x + 3, y + h - 2, x + w - 3, y + h - 2,
                    Draw.argb(theme.accent2(), 0.82f));
        }
    }
}
