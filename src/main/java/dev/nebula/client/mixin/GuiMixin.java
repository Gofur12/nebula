package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Optional visual clean-up hooks. These affect only the local HUD renderer. */
@Mixin(Gui.class)
public abstract class GuiMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void nebula$renderLyricsOverlay(GuiGraphics graphics, DeltaTracker tickCounter, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.hideGui && !dev.nebula.client.ui.render.WorldGui.hudVisible()) {
            dev.nebula.client.hud.NebulaHudBars.render(graphics);
        }
    }

    /** HUD disembunyikan selama panel 3D terbuka supaya tidak ikut miring. */
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void nebula$hideHudInSpatial(GuiGraphics graphics, DeltaTracker tickCounter, CallbackInfo ci) {
        if (dev.nebula.client.ui.render.WorldGui.wanted()
                && !dev.nebula.client.ui.render.WorldGui.hudVisible()) ci.cancel();
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void nebula$customCrosshair(GuiGraphics graphics, DeltaTracker tickCounter, CallbackInfo ci) {
        // Crosshair tidak boleh ikut tertempel di panel.
        if (dev.nebula.client.ui.render.WorldGui.hudVisible()) {
            ci.cancel();
            return;
        }
        if (!NebulaFeatureRuntime.enabled("custom_crosshair")
                && !NebulaFeatureRuntime.enabled("dynamic_crosshair")
                && !NebulaFeatureRuntime.enabled("hit_color_indicator")) return;
        ci.cancel();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) return;

        NebulaConfig cfg = NebulaConfig.get();
        int centerX = graphics.guiWidth() / 2;
        int centerY = graphics.guiHeight() / 2;
        int arm = Math.max(3, 5 * cfg.crosshairSize / 100);
        int gap = Math.max(2, 3 * cfg.crosshairSize / 100);
        if (NebulaFeatureRuntime.enabled("dynamic_crosshair")) {
            double speed = Math.sqrt(mc.player.getDeltaMovement().horizontalDistanceSqr());
            gap += Math.min(10, (int) Math.round(speed * 18.0));
        }
        int thickness = Math.max(1, cfg.crosshairThickness);
        int color = cfg.crosshairColor | 0xFF000000;
        if (NebulaFeatureRuntime.enabled("hit_color_indicator")
                && mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult) {
            color = cfg.hitColor | 0xFF000000;
        }

        graphics.fill(centerX - gap - arm, centerY - thickness / 2, centerX - gap, centerY + (thickness + 1) / 2, color);
        graphics.fill(centerX + gap, centerY - thickness / 2, centerX + gap + arm, centerY + (thickness + 1) / 2, color);
        graphics.fill(centerX - thickness / 2, centerY - gap - arm, centerX + (thickness + 1) / 2, centerY - gap, color);
        graphics.fill(centerX - thickness / 2, centerY + gap, centerX + (thickness + 1) / 2, centerY + gap + arm, color);
    }

    @Inject(method = "renderVignette", at = @At("HEAD"), cancellable = true)
    private void nebula$hideVignette(GuiGraphics graphics, Entity entity, CallbackInfo ci) {
        if (NebulaFeatureRuntime.enabled("no_vignette")) ci.cancel();
    }

    @Inject(method = "renderSpyglassOverlay", at = @At("HEAD"), cancellable = true)
    private void nebula$hideSpyglass(GuiGraphics graphics, float scale, CallbackInfo ci) {
        if (NebulaFeatureRuntime.enabled("no_spyglass_overlay")) ci.cancel();
    }

    @Inject(method = "renderTextureOverlay", at = @At("HEAD"), cancellable = true)
    private void nebula$hideSelectedTextureOverlays(GuiGraphics graphics, Identifier texture,
                                                     float opacity, CallbackInfo ci) {
        String path = texture.getPath();
        if (path.contains("pumpkinblur") && NebulaFeatureRuntime.enabled("no_pumpkin_overlay")) ci.cancel();
        if (path.contains("fire") && NebulaFeatureRuntime.enabled("no_fire_overlay")) ci.cancel();
    }
}
