package dev.nebula.client.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Quaternionf;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * In-world cosmetic rendering. Called from {@code CosmeticRenderMixin} after it has rebuilt the
 * avatar's model-space pose stack, so the geometry follows body / head animation (head turn, sneak,
 * lean) through the live {@link ModelPart} transforms. Only the local player gets cosmetics.
 */
public final class CosmeticRenderer {
    private static final Set<Object> LOCAL_STATES = Collections.newSetFromMap(new WeakHashMap<>());

    private static final float HANG_FROM = -6f;   // model pixels; everything below swings

    private CosmeticRenderer() {}

    /** Called while render states are extracted, so submit() can tell the local avatar apart. */
    public static void markIfLocal(Entity entity, Object renderState) {
        if (entity == Minecraft.getInstance().player) LOCAL_STATES.add(renderState);
        else LOCAL_STATES.remove(renderState);
    }

    public static boolean isLocal(Object renderState) {
        return LOCAL_STATES.contains(renderState);
    }

    /** The pose stack must already be in the player's model space (same sequence vanilla uses). */
    public static void submit(LivingEntityRenderState state, PoseStack stack, SubmitNodeCollector collector,
                              PlayerModel model) {
        if (!NebulaConfig.get().cosmeticsEnabled || state.isInvisible) return;
        CosmeticMotion.update();
        for (CosmeticCategory cat : CosmeticCategory.values()) {
            CosmeticModel m = CosmeticManager.enabledModel(cat);
            if (m == null) continue;
            Identifier tex = CosmeticTextures.textureId(m);
            if (tex == null) continue;
            CosmeticTransform t = CosmeticManager.transformOf(m.id());
            ModelPart part = cat.anchor == CosmeticCategory.Anchor.HEAD ? model.head : model.body;

            stack.pushPose();
            part.translateAndRotate(stack);
            // pin the cosmetic's attach point to the player's attach point, then apply the user's transform
            stack.translate(cat.playerX / 16f, cat.playerY / 16f, cat.playerZ / 16f);
            // editor axes: X + = right, Y + = up, Z + = forward  ->  model space is (-x, -y, -z)
            stack.translate(-t.x, -t.y, -t.z);
            if (t.rotX != 0f || t.rotY != 0f || t.rotZ != 0f) {
                stack.mulPose(new Quaternionf().rotationZYX(
                        (float) Math.toRadians(t.rotZ), (float) Math.toRadians(t.rotY), (float) Math.toRadians(t.rotX)));
            }
            stack.scale(t.scale, t.scale, t.scale);
            stack.translate(-cat.modelX / 16f, -cat.modelY / 16f, -cat.modelZ / 16f);
            if (cat.slot().equals("cape")) {
                // swing around the shoulder edge the cape hangs from
                stack.translate(0f, 0f, 2f / 16f);
                stack.mulPose(new Quaternionf().rotationX(CosmeticMotion.cape()));
                stack.translate(0f, 0f, -2f / 16f);
            }
            boolean strings = cat == CosmeticCategory.KASA;
            // head pitch is removed so hanging strings keep pointing down
            float swingZ = strings ? CosmeticMotion.forward() - model.head.xRot : 0f;
            float swingX = strings ? CosmeticMotion.side() : 0f;
            submitGeometry(collector, stack, m.geometry(), RenderTypes.entityTranslucent(tex), state.lightCoords,
                    swingX, swingZ);
            stack.popPose();
        }
    }


    private static void submitGeometry(SubmitNodeCollector collector, PoseStack stack, CosmeticGeometry g,
                                       RenderType type, int light, float swingX, float swingZ) {
        final float[] pos = g.pos, uv = g.uv, nrm = g.nrm;
        final int quads = g.quadCount;
        collector.submitCustomGeometry(stack, type, (pose, out) -> {
            for (int q = 0; q < quads; q++) {
                float nx = nrm[q * 3], ny = nrm[q * 3 + 1], nz = nrm[q * 3 + 2];
                for (int k = 0; k < 4; k++) {
                    int p = q * 12 + k * 3, u = q * 8 + k * 2;
                    float x = pos[p], y = pos[p + 1], z = pos[p + 2];
                    float hang = y - HANG_FROM;
                    if (hang > 0f && (swingX != 0f || swingZ != 0f)) {
                        x += hang * Mth.sin(swingX);
                        z += hang * Mth.sin(swingZ);
                        y -= hang * (2f - Mth.cos(swingX) - Mth.cos(swingZ));
                    }
                    out.addVertex(pose, x / 16f, y / 16f, z / 16f)
                            .setColor(0xFFFFFFFF)
                            .setUv(uv[u], uv[u + 1])
                            .setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(light)
                            .setNormal(pose, nx, ny, nz);
                }
            }
        });
    }
}
