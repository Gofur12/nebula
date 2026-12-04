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
        if (!(entity instanceof Player) || entity != mc.player
                || !cfg.cyberspaceEnabled || !cfg.cyberspaceHologramEnabled) return;

        // Lightweight world-space scanline cage. It follows the vanilla player model transform
        // and never changes model dimensions, hitbox, skin, armor, or entity state.
        float half = entity.getBbWidth() * 0.53F;
        float height = entity.getBbHeight();
        float phase = (System.nanoTime() / 1_000_000_000.0F)
                * (cfg.cyberspaceAnimationSpeed / 100.0F);
        float scanY = 0.12F + (float) ((phase * 0.72F) % 1.0F) * Math.max(0.1F, height - 0.24F);
        VertexConsumer out = buffers.getBuffer(RenderTypes.LINES);
        PoseStack.Pose pose = poseStack.last();
        float alpha = 0.42F + (float) Math.sin(phase * 3.2F) * 0.12F;
        int purple = Math.max(40, Math.min(255, (int) (185 * alpha)));
        int cyan = Math.max(35, Math.min(255, (int) (225 * alpha)));
        out.setLineWidth(1.5F);
        for (int band = 0; band < 5; band++) {
            float y = 0.12F + (height - 0.24F) * band / 4.0F;
            int a = band == 2 ? cyan : purple;
            float r = band == 2 ? 0.35F : 0.68F;
            float g = band == 2 ? 0.82F : 0.35F;
            float b = 1.0F;
            nebula$holoRect(out, pose, half, y, r, g, b, a);
        }
        nebula$holoRect(out, pose, half * 1.015F, scanY, 0.55F, 0.88F, 1.0F, 235);
        out.setLineWidth(1.0F);
    }

    private static void nebula$holoRect(VertexConsumer out, PoseStack.Pose pose,
                                         float half, float y, float r, float g, float b, int alpha) {
        int packed = (Math.max(0, Math.min(255, alpha)) << 24)
                | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
        nebula$holoLine(out, pose, -half, y, -half, half, y, -half, packed);
        nebula$holoLine(out, pose, half, y, -half, half, y, half, packed);
        nebula$holoLine(out, pose, half, y, half, -half, y, half, packed);
        nebula$holoLine(out, pose, -half, y, half, -half, y, -half, packed);
    }

    private static void nebula$holoLine(VertexConsumer out, PoseStack.Pose pose,
                                         float x1, float y1, float z1,
                                         float x2, float y2, float z2, int color) {
        out.addVertex(pose, x1, y1, z1).setColor(color).setNormal(pose, 0, 1, 0).setLineWidth(1.5F);
        out.addVertex(pose, x2, y2, z2).setColor(color).setNormal(pose, 0, 1, 0).setLineWidth(1.5F);
    }

}
