package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Configurable nametag visibility and distance, preserving vanilla behavior when disabled. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> {
    @Inject(method = "shouldShowName", at = @At("RETURN"), cancellable = true)
    private void nebula$customNameRange(T entity, double squaredDistanceToCamera,
                                        CallbackInfoReturnable<Boolean> cir) {
        boolean enabled = NebulaFeatureRuntime.enabled("custom_nametags")
                || (entity instanceof Player && NebulaFeatureRuntime.enabled("player_nametags"));
        if (!enabled) return;
        double maxDistance = Math.max(8, NebulaConfig.get().nametagDistance);
        cir.setReturnValue(squaredDistanceToCamera <= maxDistance * maxDistance);
    }
    @Inject(method = "render", at = @At("TAIL"))
    private void nebula$cyberspaceHologram(T entity, float entityYaw, float partialTick,
                                           PoseStack poseStack, MultiBufferSource buffers,
                                           int packedLight, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        NebulaConfig cfg = NebulaConfig.get();
        if (!(entity instanceof Player)
                || !cfg.cyberspaceEnabled || !cfg.cyberspaceHologramEnabled) return;

        // Lightweight world-space scanline cage for rendered player entities. It follows each
        // vanilla player model transform and never changes model dimensions, hitbox, skin,
        // armor, or entity state.
        float half = entity.getBbWidth() * 0.53F;
        float height = entity.getBbHeight();
        float phase = (System.nanoTime() / 1_000_000_000.0F)
                * (cfg.cyberspaceAnimationSpeed / 100.0F);
        float scanY = 0.12F + (float) ((phase * 0.72F) % 1.0F) * Math.max(0.1F, height - 0.24F);
        VertexConsumer out = buffers.getBuffer(RenderTypes.LINES);
        Identifier holoTexture = Identifier.fromNamespaceAndPath("nebula", "textures/cyberspace/pcb_ground.png");
        VertexConsumer panels = buffers.getBuffer(RenderTypes.entityTranslucent(holoTexture));
        PoseStack.Pose pose = poseStack.last();
        float alpha = 0.42F + (float) Math.sin(phase * 3.2F) * 0.12F;
        int purple = Math.max(40, Math.min(255, (int) (185 * alpha)));
        int cyan = Math.max(35, Math.min(255, (int) (225 * alpha)));
        out.setLineWidth(1.5F);

        // Dense horizontal bands reproduce the segmented hologram surface in the reference.
        // Their alpha alternates so the vanilla skin remains visible between the light strips.
        int bandCount = Math.max(16, Math.min(26, (int) (height * 12.0F)));
        for (int band = 0; band < bandCount; band++) {
            float t = band / (float) (bandCount - 1);
            float y = 0.10F + (height - 0.20F) * t;
            float wave = 0.5F + 0.5F * (float) Math.sin(phase * 2.1F + band * 0.72F);
            boolean accent = band % 4 == 0;
            int a = Math.max(38, Math.min(210,
                    (int) ((accent ? 96.0F : 58.0F) + wave * (accent ? 82.0F : 48.0F))));
            float r = accent ? 0.78F : 0.54F;
            float g = accent ? 0.56F : 0.43F;
            float b = 1.0F;
            int panelAlpha = Math.min(150, (int) ((accent ? 76.0F : 42.0F) + wave * (accent ? 34.0F : 28.0F)));
            int panelColor = (panelAlpha << 24) | ((accent ? 174 : 110) << 16)
                    | ((accent ? 118 : 90) << 8) | 255;
            nebula$holoPanel(panels, pose, half * 0.985F, y - 0.018F, y + 0.018F, panelColor);
            nebula$holoRect(out, pose, half * (accent ? 1.035F : 1.0F), y, r, g, b, a);
        }

        // Four faint vertical rails give the scan bands a holographic volume without
        // changing the player's model, dimensions, or collision.
        int rail = Math.max(25, Math.min(105, (int) (105.0F * alpha)));
        nebula$holoLine(out, pose, -half, 0.10F, -half, -half, height - 0.10F, -half,
                (rail << 24) | (rail << 16) | (rail << 8) | 255);
        nebula$holoLine(out, pose, half, 0.10F, -half, half, height - 0.10F, -half,
                0xFF000000 | (rail << 16) | (rail << 8) | 255);
        nebula$holoLine(out, pose, -half, 0.10F, half, -half, height - 0.10F, half,
                0xFF000000 | (rail << 16) | (rail << 8) | 255);
        nebula$holoLine(out, pose, half, 0.10F, half, half, height - 0.10F, half,
                0xFF000000 | (rail << 16) | (rail << 8) | 255);

        // A brighter scan beam travels continuously from feet to head.
        nebula$holoRect(out, pose, half * 1.045F, scanY, 0.55F, 0.88F, 1.0F, 235);
        out.setLineWidth(1.0F);
    }

    /**
     * Thin translucent PCB strips turn the player cage into a segmented hologram surface.
     * Small vertical gaps between strips retain the horizontal scanline rhythm of the reference.
     */
    private static void nebula$holoPanel(VertexConsumer out, PoseStack.Pose pose,
                                          float half, float bottom, float top, int color) {
        nebula$holoQuad(out, pose,
                -half, bottom, -half, half, bottom, -half,
                half, top, -half, -half, top, -half, 0, 0, -1, color);
        nebula$holoQuad(out, pose,
                half, bottom, half, -half, bottom, half,
                -half, top, half, half, top, half, 0, 0, 1, color);
        nebula$holoQuad(out, pose,
                -half, bottom, half, -half, bottom, -half,
                -half, top, -half, -half, top, half, -1, 0, 0, color);
        nebula$holoQuad(out, pose,
                half, bottom, -half, half, bottom, half,
                half, top, half, half, top, -half, 1, 0, 0, color);
    }

    private static void nebula$holoQuad(VertexConsumer out, PoseStack.Pose pose,
                                         float x0, float y0, float z0,
                                         float x1, float y1, float z1,
                                         float x2, float y2, float z2,
                                         float x3, float y3, float z3,
                                         float nx, float ny, float nz, int color) {
        nebula$holoVertex(out, pose, x0, y0, z0, 0, 0, nx, ny, nz, color);
        nebula$holoVertex(out, pose, x1, y1, z1, 1, 0, nx, ny, nz, color);
        nebula$holoVertex(out, pose, x2, y2, z2, 1, 1, nx, ny, nz, color);
        nebula$holoVertex(out, pose, x3, y3, z3, 0, 1, nx, ny, nz, color);
    }

    private static void nebula$holoVertex(VertexConsumer out, PoseStack.Pose pose,
                                           float x, float y, float z, float u, float v,
                                           float nx, float ny, float nz, int color) {
        out.addVertex(pose, x, y, z).setColor(color)
                .setUv(u, v).setUv1(0, 0).setUv2(240, 240)
                .setNormal(pose, nx, ny, nz);
    }

    private static void nebula$holoRect(VertexConsumer out, PoseStack.Pose pose,
                                         float half, float y, float r, float g, float b, int alpha) {
        int packed = (Math.max(0, Math.min(255, alpha)) << 24)
                | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
        // Outer silhouette plus inner scan strips across the front, back and side faces.
        nebula$holoLine(out, pose, -half, y, -half, half, y, -half, packed);
        nebula$holoLine(out, pose, half, y, -half, half, y, half, packed);
        nebula$holoLine(out, pose, half, y, half, -half, y, half, packed);
        nebula$holoLine(out, pose, -half, y, half, -half, y, -half, packed);
        int innerAlpha = Math.max(18, alpha * 3 / 5);
        int inner = (innerAlpha << 24) | ((int) (r * 220) << 16)
                | ((int) (g * 220) << 8) | (int) (b * 220);
        float inset = half * 0.82F;
        float front = -half * 0.985F;
        float back = half * 0.985F;
        // Three parallel scan strokes on each visible face make the hologram read as
        // a surface treatment rather than a floating rectangular wire cage.
        nebula$holoLine(out, pose, -inset, y, front, inset, y, front, inner);
        nebula$holoLine(out, pose, -inset, y, back, inset, y, back, inner);
        nebula$holoLine(out, pose, -half, y, -inset, -half, y, inset, inner);
        nebula$holoLine(out, pose, half, y, -inset, half, y, inset, inner);
    }

    private static void nebula$holoLine(VertexConsumer out, PoseStack.Pose pose,
                                         float x1, float y1, float z1,
                                         float x2, float y2, float z2, int color) {
        out.addVertex(pose, x1, y1, z1).setColor(color).setNormal(pose, 0, 1, 0).setLineWidth(1.5F);
        out.addVertex(pose, x2, y2, z2).setColor(color).setNormal(pose, 0, 1, 0).setLineWidth(1.5F);
    }

}
