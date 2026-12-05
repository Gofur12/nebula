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
        PoseStack.Pose pose = poseStack.last();
        float alpha = 0.48F + (float) Math.sin(phase * 3.2F) * 0.10F;
        float scanY = 0.08F + (float) ((phase * 0.72F) % 1.0F) * Math.max(0.1F, height - 0.16F);
        float depth = half * 0.82F;

        // Match the reference's blocky humanoid silhouette: independent head, torso,
        // arms and legs instead of one rectangular cage around the whole player.
        double horizontalSpeed = entity.getDeltaMovement().horizontalDistance();
        float gaitStrength = Math.min(1.0F, (float) (horizontalSpeed * 5.5));
        float gait = (float) Math.sin(phase * 8.5F) * gaitStrength * half * 0.72F;
        int bands = Math.max(5, Math.min(10, (int) (height * 5.2F)));
        nebula$holoBodyPart(buffers, pose, 0.0F, height * 0.835F, height * 0.985F,
                half * 0.78F, depth * 0.92F, 0.0F, bands, phase, alpha); // head
        nebula$holoBodyPart(buffers, pose, 0.0F, height * 0.405F, height * 0.835F,
                half * 0.78F, depth * 0.66F, 0.0F, bands, phase + 0.8F, alpha); // torso
        nebula$holoBodyPart(buffers, pose, -half * 1.18F, height * 0.405F, height * 0.82F,
                half * 0.39F, depth * 0.58F, gait, bands, phase + 1.4F, alpha); // left arm
        nebula$holoBodyPart(buffers, pose, half * 1.18F, height * 0.405F, height * 0.82F,
                half * 0.39F, depth * 0.58F, -gait, bands, phase + 2.0F, alpha); // right arm
        nebula$holoBodyPart(buffers, pose, -half * 0.43F, 0.025F, height * 0.405F,
                half * 0.36F, depth * 0.62F, -gait, bands, phase + 2.6F, alpha); // left leg
        nebula$holoBodyPart(buffers, pose, half * 0.43F, 0.025F, height * 0.405F,
                half * 0.36F, depth * 0.62F, gait, bands, phase + 3.2F, alpha); // right leg

        // A bright horizontal scanner sweeps from feet to head, with a short trailing echo.
        float beamAlpha = 0.65F + 0.35F * (0.5F + 0.5F * (float) Math.sin(phase * 5.0F));
        int beam = ((int) (235 * beamAlpha) << 24) | 0x00BCEBFF;
        nebula$holoLine(buffers, pose, -half * 1.65F, scanY, 0,
                half * 1.65F, scanY, 0, beam);
        // Front/back beam rails keep the scan visible from every camera angle.
        nebula$holoLine(buffers, pose, -half * 1.65F, scanY, -depth * 1.2F,
                half * 1.65F, scanY, -depth * 1.2F, beam);
        nebula$holoLine(buffers, pose, -half * 1.65F, scanY, depth * 1.2F,
                half * 1.65F, scanY, depth * 1.2F, beam);
        int echo = (beam & 0x00FFFFFF) | 0x55000000;
        nebula$holoLine(buffers, pose, -half * 1.45F, scanY - 0.035F, 0,
                half * 1.45F, scanY - 0.035F, 0, echo);
        nebula$holoLine(buffers, pose, -half * 1.45F, scanY - 0.035F, -depth * 1.2F,
                half * 1.45F, scanY - 0.035F, -depth * 1.2F, echo);
        nebula$holoLine(buffers, pose, -half * 1.45F, scanY - 0.035F, depth * 1.2F,
                half * 1.45F, scanY - 0.035F, depth * 1.2F, echo);

    }

    /** Draw animated segmented bands on one cuboid body part. */
    private static void nebula$holoBodyPart(MultiBufferSource buffers, PoseStack.Pose pose,
                                             float centerX, float bottom, float top,
                                             float halfX, float halfZ, float zOffset, int bands,
                                             float phase, float alpha) {
        for (int band = 0; band < bands; band++) {
            float bandHeight = (top - bottom) / bands;
            float t = (band + 0.5F) / bands;
            float wave = 0.5F + 0.5F * (float) Math.sin(phase * 2.2F + band * 0.9F);
            float flicker = 0.82F + 0.18F * (float) Math.sin(phase * 8.0F + band * 2.7F);
            float scanDrift = (float) Math.sin(phase * 1.7F + band * 0.38F) * bandHeight * 0.07F;
            float y = bottom + (top - bottom) * t + scanDrift;
            boolean accent = band % 3 == 0;
            int a = Math.max(30, Math.min(195, (int) (((accent ? 92 : 50) + wave * 70) * flicker)));
            int color = (a << 24) | ((accent ? 190 : 112) << 16)
                    | ((accent ? 160 : 100) << 8) | 255;
            float gap = bandHeight * 0.10F;
            nebula$holoPanel(buffers, pose, centerX, halfX, halfZ, zOffset,
                    y - bandHeight * 0.40F + gap,
                    y + bandHeight * 0.40F - gap, color);
        }
        // Fine vertical edge rails make each segmented body part read as holographic volume.
        int rail = Math.max(35, Math.min(125, (int) (alpha * 210.0F)));
        int railColor = (rail << 24) | 0x008FDFFF;
        nebula$holoLine(buffers, pose, centerX - halfX, bottom, zOffset - halfZ,
                centerX - halfX, top, zOffset - halfZ, railColor);
        nebula$holoLine(buffers, pose, centerX + halfX, bottom, zOffset - halfZ,
                centerX + halfX, top, zOffset - halfZ, railColor);
    }

    /** Four translucent faces form a narrow scan band around a cuboid body segment. */
    private static void nebula$holoPanel(MultiBufferSource buffers, PoseStack.Pose pose,
                                          float centerX, float halfX, float halfZ, float zOffset,
                                          float bottom, float top, int color) {
        Identifier texture = Identifier.fromNamespaceAndPath("nebula", "textures/cyberspace/pcb_ground.png");
        VertexConsumer out = buffers.getBuffer(RenderTypes.entityTranslucent(texture));
        float left = centerX - halfX;
        float right = centerX + halfX;
        float front = zOffset - halfZ;
        float backFace = zOffset + halfZ;
        nebula$holoQuad(out, pose,
                left, bottom, front, right, bottom, front,
                right, top, front, left, top, front, 0, 0, -1, color);
        nebula$holoQuad(out, pose,
                right, bottom, backFace, left, bottom, backFace,
                left, top, backFace, right, top, backFace, 0, 0, 1, color);
        nebula$holoQuad(out, pose,
                left, bottom, backFace, left, bottom, front,
                left, top, front, left, top, backFace, -1, 0, 0, color);
        nebula$holoQuad(out, pose,
                right, bottom, front, right, bottom, backFace,
                right, top, backFace, right, top, front, 1, 0, 0, color);
        // Close the upper/lower edges so the hologram reads as a volumetric projection
        // instead of four floating strips when viewed from above or below.
        nebula$holoQuad(out, pose,
                left, top, front, right, top, front,
                right, top, backFace, left, top, backFace, 0, 1, 0, color);
        nebula$holoQuad(out, pose,
                left, bottom, backFace, right, bottom, backFace,
                right, bottom, front, left, bottom, front, 0, -1, 0, color);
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

    /** Always reacquire the line consumer: changing render types can flush the old batch. */
    private static void nebula$holoLine(MultiBufferSource buffers, PoseStack.Pose pose,
                                         float x1, float y1, float z1,
                                         float x2, float y2, float z2, int color) {
        VertexConsumer out = buffers.getBuffer(RenderTypes.LINES);
        out.addVertex(pose, x1, y1, z1).setColor(color)
                .setNormal(pose, 0, 1, 0).setLineWidth(1.5F);
        out.addVertex(pose, x2, y2, z2).setColor(color)
                .setNormal(pose, 0, 1, 0).setLineWidth(1.5F);
    }

}
