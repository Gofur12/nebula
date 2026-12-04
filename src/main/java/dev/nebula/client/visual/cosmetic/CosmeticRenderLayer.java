package dev.nebula.client.visual.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.nebula.client.NebulaClient;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Map;
import java.util.UUID;

/**
 * Renders baked Bedrock cosmetic meshes as a player render layer.
 *
 * <p>Placement chain (all in the entity's model space, which is Y-down and 24 px above the
 * feet): follow the live {@code ModelPart} pose (animation included) -> move from the part
 * pivot to the Bedrock origin ({@link CosmeticAttachment#originOffset}) -> per-item position
 * -> rotate/scale about the asset's own centre. The in-game layer and the menu preview both
 * go through this method, so they cannot disagree about scale or slot.</p>
 *
 * <p>Meshes, textures and transforms are prepared outside rendering; this class only
 * submits already-baked quads and keeps the pose stack balanced.</p>
 */
public final class CosmeticRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    /**
     * Menu previews are drawn through Minecraft's GUI entity renderer, which queues the
     * entity and renders it later in the same frame - after the code that asked for the
     * preview has returned. A scoped ThreadLocal would therefore already be cleared, so
     * the override is a short-lived timestamped value that the menu refreshes every frame.
     */
    private static final long PREVIEW_WINDOW_NANOS = 400_000_000L;
    private static volatile PreviewOverride preview;

    private record PreviewOverride(UUID playerId, CosmeticLoadoutManager.Slot slot, String assetId, long nanos) {}

    /** Marks one asset/slot as the menu preview for a player. Call once per menu frame. */
    public static void beginPreview(UUID playerId, CosmeticLoadoutManager.Slot slot, String assetId) {
        preview = new PreviewOverride(playerId, slot, assetId, System.nanoTime());
    }

    /**
     * Kept for call-site symmetry. The override intentionally expires on its own because
     * the GUI entity is rendered after this call returns (see {@link #PREVIEW_WINDOW_NANOS}).
     */
    public static void endPreview() {
        // no-op by design
    }

    public CosmeticRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void register() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, renderState) -> {
            if (renderer instanceof AvatarRenderer<?> avatarRenderer) {
                helper.register(new CosmeticRenderLayer((RenderLayerParent) avatarRenderer));
            }
        });
    }

    @Override
    public void submit(PoseStack matrices,
                       net.minecraft.client.renderer.SubmitNodeCollector queue,
                       int light,
                       AvatarRenderState state,
                       float yRot,
                       float xRot) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || !dev.nebula.client.config.NebulaConfig.get().cosmeticsEnabled) return;

        Entity entity = client.level.getEntity(state.id);
        if (entity == null || (client.player != null && entity.isInvisibleTo(client.player))) return;

        Map<CosmeticLoadoutManager.Slot, String> equipped;
        PreviewOverride override = preview;
        if (override != null && client.screen != null
                && System.nanoTime() - override.nanos() < PREVIEW_WINDOW_NANOS
                && override.playerId().equals(entity.getUUID())) {
            equipped = Map.of(override.slot(), override.assetId());
        } else {
            equipped = CosmeticLoadoutManager.equipped(entity.getUUID());
        }
        if (equipped.isEmpty()) return;

        for (Map.Entry<CosmeticLoadoutManager.Slot, String> entry : equipped.entrySet()) {
            CosmeticAssetManager.CosmeticAsset asset = CosmeticAssetManager.find(entry.getValue());
            if (asset == null || asset.mesh().isEmpty() || !CosmeticTextureManager.isUploaded(asset)) continue;
            draw(matrices, queue, light, asset, entry.getKey());
        }
    }

    private void draw(PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector queue, int light,
                      CosmeticAssetManager.CosmeticAsset asset, CosmeticLoadoutManager.Slot slot) {
        Identifier texture = CosmeticTextureManager.textureId(asset);
        CosmeticTransform transform = CosmeticTransformStore.get(asset);
        CosmeticMesh mesh = asset.mesh();
        float[] origin = CosmeticAttachment.originOffset(slot);
        float[] centre = mesh.center();

        matrices.pushPose();
        try {
            // 1. Live pose of the selected body part (position, rotation and animation).
            applyPartTransform(matrices, slot);
            // 2. Bedrock origin relative to the part pivot, plus the per-item offset
            //    (user Y is Bedrock-style up, model space is down).
            matrices.translate((origin[0] + transform.posX()) / 16.0f,
                    (origin[1] - transform.posY()) / 16.0f,
                    (origin[2] + transform.posZ()) / 16.0f);
            // 3. Rotate and scale about the asset's own centre so it never drifts away from the body.
            matrices.translate(centre[0] / 16.0f, centre[1] / 16.0f, centre[2] / 16.0f);
            matrices.mulPose(Axis.ZP.rotationDegrees(-transform.rotZ()));
            matrices.mulPose(Axis.YP.rotationDegrees(transform.rotY()));
            matrices.mulPose(Axis.XP.rotationDegrees(-transform.rotX()));
            matrices.scale(transform.effectiveScaleX(), transform.effectiveScaleY(), transform.effectiveScaleZ());
            matrices.translate(-centre[0] / 16.0f, -centre[1] / 16.0f, -centre[2] / 16.0f);

            queue.submitCustomGeometry(matrices, RenderTypes.entityCutoutNoCull(texture),
                    (entry, consumer) -> emit(entry, consumer, light, mesh));
        } finally {
            matrices.popPose();
        }
    }

    /** Applies only the chosen part's own transform, never a parent's or a sibling's. */
    private void applyPartTransform(PoseStack matrices, CosmeticLoadoutManager.Slot slot) {
        PlayerModel model = getParentModel();
        switch (slot) {
            case HEAD -> model.head.translateAndRotate(matrices);
            case BODY -> model.body.translateAndRotate(matrices);
            case LEFT_HAND -> model.leftArm.translateAndRotate(matrices);
            case RIGHT_HAND -> model.rightArm.translateAndRotate(matrices);
            case LEFT_LEG -> model.leftLeg.translateAndRotate(matrices);
            case RIGHT_LEG -> model.rightLeg.translateAndRotate(matrices);
        }
    }

    /** Writes the pre-baked quads. No per-quad allocation beyond one scratch vector. */
    private static void emit(PoseStack.Pose entry, VertexConsumer consumer, int light, CosmeticMesh mesh) {
        Matrix4f pose = entry.pose();
        Matrix3f normalMatrix = entry.normal();
        Vector3f normal = new Vector3f();
        float[] positions = mesh.positions;
        float[] uvs = mesh.uvs;
        float[] normals = mesh.normals;
        for (int quad = 0; quad < mesh.quadCount; quad++) {
            normalMatrix.transform(normals[quad * 3], normals[quad * 3 + 1], normals[quad * 3 + 2], normal);
            normal.normalize();
            for (int vertex = 0; vertex < 4; vertex++) {
                int p = quad * 12 + vertex * 3;
                int t = quad * 8 + vertex * 2;
                consumer.addVertex(pose, positions[p] / 16.0f, positions[p + 1] / 16.0f, positions[p + 2] / 16.0f)
                        .setColor(-1)
                        .setUv(uvs[t], uvs[t + 1])
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(normal.x, normal.y, normal.z);
            }
        }
    }
}
