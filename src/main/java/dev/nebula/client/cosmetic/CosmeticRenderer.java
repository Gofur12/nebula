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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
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

    private static final java.util.Map<Object,java.util.UUID> OWNERS = new WeakHashMap<>();
    private CosmeticRenderer() {}

    /** Called while render states are extracted, so submit() can tell the local avatar apart. */
    public static void markIfLocal(Entity entity, Object renderState) {
        OWNERS.put(renderState, entity.getUUID());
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
            boolean local = isLocal(state);
            // mode hemat: cosmetic pemain lain hanya digambar dari dekat
            if (!local && NebulaConfig.get().perfCosmeticLite && state.distanceToCameraSq > 24 * 24) continue;
            if (local && cat.requiresPremium() && !dev.nebula.client.runtime.PremiumLicense.isActive()) continue;
            // Avoid drawing a second cape through the equipped vanilla elytra.
            var player = Minecraft.getInstance().player;
            boolean wearingElytra = player != null && player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
            if (wearingElytra && (cat == CosmeticCategory.CAPE_MINECRAFT
                    || cat == CosmeticCategory.CAPE_SKINPACK || cat == CosmeticCategory.JUBAH)) continue;
            CosmeticModel m = null;
            CosmeticTransform remoteTransform = null;
            if (local) m = CosmeticManager.enabledModel(cat);
            else {
                java.util.UUID owner = OWNERS.get(state);
                if (owner != null) for (var entry : CosmeticPresence.entries(owner)) {
                    CosmeticModel candidate = CosmeticManager.find(entry.id());
                    if (candidate != null && candidate.category() == cat) { m = candidate; remoteTransform = entry.transform(); break; }
                }
            }
            if (m == null) continue;
            Identifier tex = CosmeticTextures.textureId(m);
            if (tex == null) continue;
            CosmeticTransform t = local ? CosmeticManager.transformOf(m.id()) : remoteTransform != null ? remoteTransform : m.defaultTransform();
            ModelPart part = cat.anchor == CosmeticCategory.Anchor.HEAD ? model.head : model.body;

            stack.pushPose();
            // The player model's root can be animated independently of its body/head.
            // Apply it before the anchor so cosmetics inherit whole-body swim/flight poses.
            ModelPart root = model.root();
            if (root != part) root.translateAndRotate(stack);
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
            // Cosmetic wings are upside-down around their body-space attachment point.
            // Keep this separate from the vanilla elytra model and other cosmetic slots.
            if (cat == CosmeticCategory.SAYAP) {
                stack.mulPose(new Quaternionf().rotationZ((float) Math.PI));
            }
            float[] idle = CosmeticMotion.idle(cat);
            if (idle != null) {
                stack.translate(cat.modelX / 16f, (cat.modelY - idle[2]) / 16f, cat.modelZ / 16f);
                stack.mulPose(new Quaternionf().rotationZYX(idle[1], 0f, idle[0]));
                stack.translate(-cat.modelX / 16f, -cat.modelY / 16f, -cat.modelZ / 16f);
            }
            CosmeticMotion.Mesh mesh = CosmeticMotion.animate(m);
            submitGeometry(collector, stack, mesh, RenderTypes.entityTranslucent(tex),
                    m.emissive() ? 0x00F000F0 : state.lightCoords, m.tint());
            // Draw into the same outline buffer as the player, so both merge into one silhouette.
            if (state.appearsGlowing()) submitOutline(collector, stack, mesh, RenderTypes.outline(tex), state.outlineColor);
            stack.popPose();
        }
    }


    private static void submitOutline(SubmitNodeCollector collector, PoseStack stack, CosmeticMotion.Mesh mesh,
                                      RenderType type, int color) {
        final float[] pos = mesh.pos(), uv = mesh.uv();
        final int quads = mesh.quads();
        collector.submitCustomGeometry(stack, type, (pose, out) -> {
            for (int q = 0; q < quads; q++) {
                for (int k = 0; k < 4; k++) {
                    int p = q * 12 + k * 3, u = q * 8 + k * 2;
                    out.addVertex(pose, pos[p] / 16f, pos[p + 1] / 16f, pos[p + 2] / 16f)
                            .setUv(uv[u], uv[u + 1])
                            .setColor(color);
                }
            }
        });
    }

    private static void submitGeometry(SubmitNodeCollector collector, PoseStack stack, CosmeticMotion.Mesh mesh,
                                       RenderType type, int light, int tint) {
        final float[] pos = mesh.pos(), uv = mesh.uv(), nrm = mesh.nrm();
        final int quads = mesh.quads();
        collector.submitCustomGeometry(stack, type, (pose, out) -> {
            for (int q = 0; q < quads; q++) {
                float nx = nrm[q * 3], ny = nrm[q * 3 + 1], nz = nrm[q * 3 + 2];
                for (int k = 0; k < 4; k++) {
                    int p = q * 12 + k * 3, u = q * 8 + k * 2;
                    out.addVertex(pose, pos[p] / 16f, pos[p + 1] / 16f, pos[p + 2] / 16f)
                            .setColor(tint)
                            .setUv(uv[u], uv[u + 1])
                            .setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(light)
                            .setNormal(pose, nx, ny, nz);
                }
            }
        });
    }
}
