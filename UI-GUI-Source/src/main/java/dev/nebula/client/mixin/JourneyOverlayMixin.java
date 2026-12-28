package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Menutup layar loading resource (logo Mojang). Hanya memakai fill biasa karena shader mod
 * belum tentu sudah dimuat pada tahap ini.
 */
@Mixin(LoadingOverlay.class)
public abstract class JourneyOverlayMixin {
    @Shadow private float currentProgress;
    @Shadow private long fadeOutStart;

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void nebula$cover(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!NebulaConfig.get().animations) return;
        long now = System.nanoTime() / 1_000_000L; // sama dengan jam yang dipakai overlay
        float fade = fadeOutStart < 0 ? 1f : 1f - Math.min(1f, (now - fadeOutStart) / 800f);
        if (fade <= 0f) return;
        int w = g.guiWidth(), h = g.guiHeight();
        int alpha = Math.round(fade * 255) << 24;
        g.nextStratum();
        g.fillGradient(0, 0, w, h, alpha | 0x07041A, alpha | 0x1A0A36);
        // bintang melesat dari tengah
        for (int i = 0; i < 70; i++) {
            double a = i * 2.39996;
            double k = (now / 2600.0 + i * 0.137) % 1.0;
            double r = k * k * Math.max(w, h) * 0.65;
            int x = w / 2 + (int) (Math.cos(a) * r), y = h / 2 + (int) (Math.sin(a) * r);
            int size = k > 0.7 ? 2 : 1;
            g.fill(x, y, x + size, y + size, Math.round((float) k * fade * 230) << 24
                    | (i % 3 == 0 ? 0x69DFFF : i % 3 == 1 ? 0xC79BFF : 0xFFFFFF));
        }
        int half = w / 6, y = h - h / 7;
        g.fill(w / 2 - half, y, w / 2 + half, y + 2, Math.round(fade * 60) << 24 | 0xFFFFFF);
        int fill = Math.round(half * 2 * Math.max(0f, Math.min(1f, currentProgress)));
        g.fill(w / 2 - half, y, w / 2 - half + fill, y + 2, alpha | 0x9F6BFF);
    }
}
