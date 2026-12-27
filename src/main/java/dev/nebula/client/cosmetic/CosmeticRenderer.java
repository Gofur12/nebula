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
            submitGeometry(collector, stack, m.geometry(), RenderTypes.entityTranslucent(tex), state.lightCoords);
            stack.popPose();
        }
    }


    /** Temporary astronaut equipment, attached to the live avatar model during landing. */
    public static void submitJourneyGear(LivingEntityRenderState state, PoseStack stack,
                                         SubmitNodeCollector collector, PlayerModel model) {
        if (!dev.nebula.client.journey.Journey.running() || state.isInvisible) return;
        var phase = dev.nebula.client.journey.Journey.phase();
        if (phase != dev.nebula.client.journey.Journey.Phase.ASSEMBLE
                && phase != dev.nebula.client.journey.Journey.Phase.FLYBY) return;
        stack.pushPose();
        model.head.translateAndRotate(stack);
        // Helmet shell, rim and visor in model pixels.
        box(stack, collector, -4.6f,-8.6f,-4.6f, 4.6f,-7.7f,4.6f, 0xFFE0DDF8, state.lightCoords);
        box(stack, collector, -4.6f,-0.5f,-4.6f, 4.6f,0.4f,4.6f, 0xFF8877BD, state.lightCoords);
        box(stack, collector, -4.6f,-7.7f,-4.6f, -4.0f,-0.5f,4.6f, 0xFFB9AFE8, state.lightCoords);
        box(stack, collector, 4.0f,-7.7f,-4.6f, 4.6f,-0.5f,4.6f, 0xFFB9AFE8, state.lightCoords);
        box(stack, collector, -4f,-7.7f,4f, 4f,-0.5f,4.6f, 0xFFB9AFE8, state.lightCoords);
        box(stack, collector, -4f,-7.3f,-4.65f, 4f,-1f,-4.35f, 0xFF4579A8, state.lightCoords);
        stack.popPose();
        stack.pushPose();
        model.body.translateAndRotate(stack);
        box(stack, collector, -4.4f,1f,2f, 4.4f,11f,5f, 0xFF8574B7, state.lightCoords);
        for (int side = -1; side <= 1; side += 2) {
            float x = side * 3.2f;
            box(stack, collector, x-1.3f,1.5f,4.5f, x+1.3f,10.5f,7f, 0xFFD6D1EF, state.lightCoords);
            box(stack, collector, x-1f,10.5f,4.8f, x+1f,12f,6.7f, 0xFF665292, state.lightCoords);
            // Exhaust follows the body through descent and fades at touchdown.
            {
                float progress = dev.nebula.client.journey.Journey.flyby();
                float fade = phase == dev.nebula.client.journey.Journey.Phase.ASSEMBLE
                        ? Math.max(0f, Math.min(1f, (0.24f - progress) / 0.08f))
                        : 0f;
                float pulse = 0.85f + 0.15f * (float)Math.sin(progress * 90f + side);
                float length = 4.5f * fade * pulse;
                if (length > 0.1f) {
                    box(stack, collector, x-0.8f,12f,5f, x+0.8f,12f+length,6.5f, 0xFF7D61FF, 0x00F000F0);
                    box(stack, collector, x-0.45f,12f,5.2f, x+0.45f,12f+length*0.72f,6.3f, 0xFF8DEBFF, 0x00F000F0);
                }
            }
        }
        stack.popPose();
    }

    private static void box(PoseStack stack, SubmitNodeCollector collector,
                            float x, float y, float z, float X, float Y, float Z, int color, int light) {
        final float a=x/16f,b=y/16f,c=z/16f,d=X/16f,e=Y/16f,f=Z/16f;
        final float[][] faces = {
            {a,b,c, a,e,c, d,e,c, d,b,c, 0,0,-1},
            {d,b,f, d,e,f, a,e,f, a,b,f, 0,0,1},
            {a,b,f, a,e,f, a,e,c, a,b,c, -1,0,0},
            {d,b,c, d,e,c, d,e,f, d,b,f, 1,0,0},
            {a,b,f, a,b,c, d,b,c, d,b,f, 0,-1,0},
            {a,e,c, a,e,f, d,e,f, d,e,c, 0,1,0}
        };
        var type = RenderTypes.entitySolid(Identifier.withDefaultNamespace("textures/block/white_concrete.png"));
        collector.submitCustomGeometry(stack, type, (pose, out) -> {
            for (float[] face : faces) {
                for (int k=0;k<4;k++) {
                    int i=k*3;
                    out.addVertex(pose, face[i], face[i+1], face[i+2])
                        .setColor(color).setUv(k==1 || k==2 ? 1f : 0f, k>=2 ? 1f : 0f)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                        .setNormal(pose, face[12], face[13], face[14]);
                }
            }
        });
    }

    private static void submitGeometry(SubmitNodeCollector collector, PoseStack stack, CosmeticGeometry g,
                                       RenderType type, int light) {
        final float[] pos = g.pos, uv = g.uv, nrm = g.nrm;
        final int quads = g.quadCount;
        collector.submitCustomGeometry(stack, type, (pose, out) -> {
            for (int q = 0; q < quads; q++) {
                float nx = nrm[q * 3], ny = nrm[q * 3 + 1], nz = nrm[q * 3 + 2];
                for (int k = 0; k < 4; k++) {
                    int p = q * 12 + k * 3, u = q * 8 + k * 2;
                    out.addVertex(pose, pos[p] / 16f, pos[p + 1] / 16f, pos[p + 2] / 16f)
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
