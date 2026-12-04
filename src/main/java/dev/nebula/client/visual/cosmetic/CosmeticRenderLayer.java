package dev.nebula.client.visual.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Renders Bedrock cosmetic geometry as a player render layer.
 *
 * Assets are selected by the local player's saved UUID loadout. Geometry and PNG
 * decoding are completed before render; this class only submits prepared meshes.
 */
public final class CosmeticRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final ThreadLocal<PreviewOverride> PREVIEW = new ThreadLocal<>();
    /** Guards the one-shot diagnostic so a broken lookup logs once, not every frame. */
    private static final java.util.concurrent.atomic.AtomicBoolean LOOKUP_WARNED =
            new java.util.concurrent.atomic.AtomicBoolean();

    private record PreviewOverride(java.util.UUID playerId, int entityId,
                                   CosmeticLoadoutManager.Slot slot, String assetId) {}

    /**
     * Temporarily substitutes one asset while Minecraft renders the player in the GUI.
     *
     * <p>The entity id is captured from the real player so the preview can be matched
     * without ever asking the level to resolve {@code AvatarRenderState.id}. If that
     * id is not the network entity id, the preview still works, and the first failed
     * lookup is logged once so the in-game path can be diagnosed from a real run.</p>
     */
    public static void beginPreview(net.minecraft.world.entity.player.Player player,
                                    CosmeticLoadoutManager.Slot slot, String assetId) {
        PREVIEW.set(new PreviewOverride(player.getUUID(), player.getId(), slot, assetId));
    }

    /** Back-compat entry point for callers that only have a UUID; loses the id fast path. */
    public static void beginPreview(java.util.UUID playerId, CosmeticLoadoutManager.Slot slot, String assetId) {
        PREVIEW.set(new PreviewOverride(playerId, -1, slot, assetId));
    }

    /** Logs the render-state id mismatch once per session instead of every frame. */
    private static void warnLookupOnce(AvatarRenderState state, PreviewOverride preview) {
        if (!LOOKUP_WARNED.compareAndSet(false, true)) return;
        dev.nebula.client.NebulaClient.LOGGER.warn(
                "Cosmetic layer could not resolve AvatarRenderState.id={} to a level entity "
                        + "(preview entity id {}); cosmetics will be skipped until this is fixed",
                state.id, preview == null ? "-" : preview.entityId());
    }

    public static void endPreview() {
        PREVIEW.remove();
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
        if (entity == null) {
            // Preview is matched by the captured player id below, so a missing level
            // entity must not disable the GUI preview. In-world we log once and skip.
            PreviewOverride active = PREVIEW.get();
            if (active == null || active.playerId() == null) {
                warnLookupOnce(state, active);
                return;
            }
            entity = null;
        }
        if (entity != null && client.player != null && entity.isInvisibleTo(client.player)) return;

        PreviewOverride preview = PREVIEW.get();
        java.util.UUID entityId = entity != null ? entity.getUUID() : preview.playerId();
        Map<CosmeticLoadoutManager.Slot, String> equipped;
        if (preview != null && preview.playerId().equals(entityId)) {
            equipped = Map.of(preview.slot(), preview.assetId());
        } else {
            equipped = CosmeticLoadoutManager.equipped(entityId);
        }
        if (equipped.isEmpty()) return;

        // Resolve each slot through the reload-built id index instead of scanning the
        // full asset list once per slot per player per frame.
        for (Map.Entry<CosmeticLoadoutManager.Slot, String> equippedEntry : equipped.entrySet()) {
            CosmeticAssetManager.CosmeticAsset asset = CosmeticAssetManager.asset(equippedEntry.getValue());
            if (asset == null || !CosmeticTextureManager.isUploaded(asset)) continue;

            Identifier texture = CosmeticTextureManager.textureId(asset);
            matrices.pushPose();
            CosmeticLoadoutManager.Slot slot = equippedEntry.getKey();
            applySlotTransform(matrices, slot);
            applyBedrockAttachmentOrigin(matrices, slot);
            applyAssetTransform(matrices, asset.definition());
            queue.submitCustomGeometry(matrices, RenderTypes.entityCutoutNoCull(texture),
                    (entry, consumer) -> renderAsset(entry.pose(), entry.normal(), consumer, light, asset));
            matrices.popPose();
        }
    }

    /** Apply the live player-model part transform so cosmetics follow limb/head animation. */
    private void applySlotTransform(PoseStack matrices, CosmeticLoadoutManager.Slot slot) {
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

    /**
     * Bedrock player geometry uses a full-player coordinate space (Y-up), while
     * this layer is attached to an already-positioned Minecraft body part. Move
     * the Bedrock origin back to the selected attachment pivot before applying
     * bone transforms; otherwise head/limb cosmetics inherit the full-player
     * offset a second time and appear detached or incorrectly scaled/positioned.
     */
    private static void applyBedrockAttachmentOrigin(PoseStack matrices,
                                                       CosmeticLoadoutManager.Slot slot) {
        float x;
        float y;
        float z = 0.0f;
        switch (slot) {
            case HEAD, BODY -> { x = 0.0f; y = 24.0f; }
            case LEFT_HAND -> { x = 5.0f; y = 22.0f; }
            case RIGHT_HAND -> { x = -5.0f; y = 22.0f; }
            case LEFT_LEG -> { x = 1.9f; y = 12.0f; }
            case RIGHT_LEG -> { x = -1.9f; y = 12.0f; }
            default -> { x = 0.0f; y = 24.0f; }
        }
        // Convert Bedrock's Y-up pixel coordinates to Minecraft's Y-down model space.
        matrices.translate(-x / 16.0f, y / 16.0f, -z / 16.0f);
    }

    /**
     * Applies one cosmetic's own transform. Every component is read per axis so a
     * single item can be stretched or nudged without changing any other cosmetic.
     *
     * <p>An absent per-axis key falls back to the asset's uniform {@code scale} and
     * to the legacy {@code yaw/pitch/roll} keys, so existing definitions keep their
     * original proportions (uniform scale) instead of being rescaled by a new
     * global default.</p>
     */
    private static void applyAssetTransform(PoseStack matrices, com.google.gson.JsonObject definition) {
        float uniform = clamp(number(definition, "scale", 1.0f), 0.01f, 8.0f);
        float scaleX = clamp(number(definition, "scaleX", uniform), 0.01f, 8.0f);
        float scaleY = clamp(number(definition, "scaleY", uniform), 0.01f, 8.0f);
        float scaleZ = clamp(number(definition, "scaleZ", uniform), 0.01f, 8.0f);
        float x = clamp(number(definition, "x", 0.0f), -64.0f, 64.0f);
        float y = clamp(number(definition, "y", 0.0f), -64.0f, 64.0f);
        float z = clamp(number(definition, "z", 0.0f), -64.0f, 64.0f);
        float yaw = clamp(number(definition, "rotY", number(definition, "yaw", 0.0f)), -360.0f, 360.0f);
        float pitch = clamp(number(definition, "rotX", number(definition, "pitch", 0.0f)), -360.0f, 360.0f);
        float roll = clamp(number(definition, "rotZ", number(definition, "roll", 0.0f)), -360.0f, 360.0f);

        // Cosmetic definition offsets use Bedrock's Y-up convention; Minecraft models use Y-down.
        matrices.translate(x, -y, z);
        matrices.mulPose(Axis.YP.rotationDegrees(yaw));
        matrices.mulPose(Axis.XP.rotationDegrees(pitch));
        matrices.mulPose(Axis.ZP.rotationDegrees(roll));
        matrices.scale(scaleX, scaleY, scaleZ);
    }

    private static float clamp(float value, float min, float max) {
        return Float.isFinite(value) ? Math.max(min, Math.min(max, value)) : min;
    }

    private static void renderAsset(Matrix4f basePose, Matrix3f baseNormal, VertexConsumer consumer,
                                    int light, CosmeticAssetManager.CosmeticAsset asset) {
        for (CosmeticGeometryCompiler.Geometry geometry : asset.geometry()) {
            Map<String, CosmeticGeometryCompiler.Bone> byName = new java.util.HashMap<>();
            for (CosmeticGeometryCompiler.Bone bone : geometry.bones()) byName.put(bone.name(), bone);
            Map<String, Matrix4f> transforms = new java.util.HashMap<>();
            for (CosmeticGeometryCompiler.Bone bone : geometry.bones()) {
                Matrix4f bonePose = boneTransform(basePose, bone, byName, transforms, new java.util.HashSet<>());
                for (CosmeticGeometryCompiler.Cube cube : bone.cubes()) {
                    Matrix4f cubePose = new Matrix4f(bonePose);
                    CosmeticGeometryCompiler.Vec3 cubePivot = cube.pivot();
                    cubePose.translate(cubePivot.x() / 16.0f, -cubePivot.y() / 16.0f,
                            cubePivot.z() / 16.0f);
                    cubePose.rotateXYZ((float) -Math.toRadians(cube.rotation().x()),
                            (float) Math.toRadians(cube.rotation().y()),
                            (float) -Math.toRadians(cube.rotation().z()));
                    cubePose.translate(-cubePivot.x() / 16.0f, cubePivot.y() / 16.0f,
                            -cubePivot.z() / 16.0f);
                    renderCube(cubePose, consumer, light, geometry, cube);
                }
            }
        }
    }

    private static Matrix4f boneTransform(Matrix4f base,
                                          CosmeticGeometryCompiler.Bone bone,
                                          Map<String, CosmeticGeometryCompiler.Bone> byName,
                                          Map<String, Matrix4f> cache,
                                          Set<String> visiting) {
        Matrix4f cached = cache.get(bone.name());
        if (cached != null) return new Matrix4f(cached);
        if (!visiting.add(bone.name())) return new Matrix4f(base);

        Matrix4f parent = base;
        if (!bone.parent().isBlank()) {
            CosmeticGeometryCompiler.Bone parentBone = byName.get(bone.parent());
            if (parentBone != null) parent = boneTransform(base, parentBone, byName, cache, visiting);
        }
        CosmeticGeometryCompiler.Vec3 pivot = bone.pivot();
        Matrix4f result = new Matrix4f(parent)
                .translate(pivot.x() / 16.0f, -pivot.y() / 16.0f, pivot.z() / 16.0f)
                .rotateXYZ((float) -Math.toRadians(bone.rotation().x()),
                        (float) Math.toRadians(bone.rotation().y()),
                        (float) -Math.toRadians(bone.rotation().z()))
                .translate(-pivot.x() / 16.0f, pivot.y() / 16.0f, -pivot.z() / 16.0f);
        visiting.remove(bone.name());
        cache.put(bone.name(), new Matrix4f(result));
        return result;
    }

    private static void renderCube(Matrix4f pose, VertexConsumer consumer, int light,
                                   CosmeticGeometryCompiler.Geometry geometry,
                                   CosmeticGeometryCompiler.Cube cube) {
        CosmeticGeometryCompiler.Vec3 origin = cube.origin();
        CosmeticGeometryCompiler.Vec3 size = cube.size();
        float inflate = cube.inflate();
        float x0 = (origin.x() - inflate) / 16.0f;
        float x1 = (origin.x() + size.x() + inflate) / 16.0f;
        float y0 = -(origin.y() + size.y() + inflate) / 16.0f;
        float y1 = -(origin.y() - inflate) / 16.0f;
        float z0 = (origin.z() - inflate) / 16.0f;
        float z1 = (origin.z() + size.z() + inflate) / 16.0f;

        Face[] faces = {
                new Face("north", new float[][]{{x0,y0,z0},{x1,y0,z0},{x1,y1,z0},{x0,y1,z0}}, 0,0,-1),
                new Face("south", new float[][]{{x1,y0,z1},{x0,y0,z1},{x0,y1,z1},{x1,y1,z1}}, 0,0,1),
                new Face("east",  new float[][]{{x1,y0,z0},{x1,y0,z1},{x1,y1,z1},{x1,y1,z0}}, 1,0,0),
                new Face("west",  new float[][]{{x0,y0,z1},{x0,y0,z0},{x0,y1,z0},{x0,y1,z1}}, -1,0,0),
                new Face("up",    new float[][]{{x0,y1,z0},{x1,y1,z0},{x1,y1,z1},{x0,y1,z1}}, 0,1,0),
                new Face("down",  new float[][]{{x0,y0,z1},{x1,y0,z1},{x1,y0,z0},{x0,y0,z0}}, 0,-1,0)
        };

        for (Face face : faces) {
            UvRect uv = uvFor(face.name, cube, size, geometry);
            if (uv == null) continue;
            // Bedrock cosmetics are frequently flat planes: a tattoo, an eye, a sign or
            // a decal has one zero dimension. Such a cube must render as a single
            // two-sided textured quad instead of two coincident faces fighting for the
            // same depth pixels (which is why these assets showed up as flickering or
            // invisible). Emit the plane once, facing the player, with a flipped copy.
            if (isFlatZero(face, size)) {
                emitQuad(consumer, pose, face, texFor(uv, geometry), light);
                emitQuad(consumer, pose, flipped(face), texFor(uv, geometry), light);
                continue;
            }
            Vector3f normal = new Vector3f(face.nx, face.ny, face.nz);
            Matrix3f normalMatrix = new Matrix3f(pose).invert().transpose();
            normalMatrix.transform(normal).normalize();
            float[][] tex = texFor(uv, geometry);
            for (int i = 0; i < 4; i++) {
                float[] point = face.vertices[i];
                consumer.addVertex(pose, point[0], point[1], point[2])
                        .setColor(-1)
                        .setUv(tex[i][0], tex[i][1])
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(normal.x, normal.y, normal.z);
            }
        }
    }

    /** A face collapses to a plane when the cube is zero-thick on that face's axis. */
    private static boolean isFlatZero(Face face, CosmeticGeometryCompiler.Vec3 size) {
        return (face.ny == 0.0f && size.y() == 0.0f)
                || (face.nz == 0.0f && size.z() == 0.0f)
                || (face.nx == 0.0f && size.x() == 0.0f);
    }

    private static float[][] texFor(UvRect uv, CosmeticGeometryCompiler.Geometry geometry) {
        return new float[][]{
                {uv.u / geometry.textureWidth(), (uv.v + uv.height) / geometry.textureHeight()},
                {(uv.u + uv.width) / geometry.textureWidth(), (uv.v + uv.height) / geometry.textureHeight()},
                {(uv.u + uv.width) / geometry.textureWidth(), uv.v / geometry.textureHeight()},
                {uv.u / geometry.textureWidth(), uv.v / geometry.textureHeight()}
        };
    }

    private static void emitQuad(VertexConsumer consumer, Matrix4f pose, Face face,
                                 float[][] tex, int light) {
        Vector3f normal = new Vector3f(face.nx, face.ny, face.nz);
        Matrix3f normalMatrix = new Matrix3f(pose).invert().transpose();
        normalMatrix.transform(normal).normalize();
        for (int i = 0; i < 4; i++) {
            float[] point = face.vertices[i];
            consumer.addVertex(pose, point[0], point[1], point[2])
                    .setColor(-1)
                    .setUv(tex[i][0], tex[i][1])
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(normal.x, normal.y, normal.z);
        }
    }

    /** Same quad with reversed winding so the decal is visible from the other side. */
    private static Face flipped(Face face) {
        return new Face(face.name,
                new float[][]{face.vertices[3], face.vertices[2], face.vertices[1], face.vertices[0]},
                -face.nx, -face.ny, -face.nz);
    }

    private static UvRect uvFor(String face, CosmeticGeometryCompiler.Cube cube,
                                CosmeticGeometryCompiler.Vec3 size,
                                CosmeticGeometryCompiler.Geometry geometry) {
        CosmeticGeometryCompiler.FaceUv perFace = cube.faceUvs().get(face);
        if (perFace != null) return new UvRect(perFace.u(), perFace.v(), perFace.width(), perFace.height());
        CosmeticGeometryCompiler.Uv base = cube.uv();
        if (base == null) return null;
        float w = size.x(), h = size.y(), d = size.z(), u = base.u(), v = base.v();
        return switch (face) {
            case "north" -> new UvRect(u + d, v + d, w, h);
            case "south" -> new UvRect(u + d + w, v + d, w, h);
            case "east" -> new UvRect(u, v + d, d, h);
            case "west" -> new UvRect(u + d + w, v + d, d, h);
            case "up" -> new UvRect(u + d, v, w, d);
            case "down" -> new UvRect(u + d + w, v, w, d);
            default -> null;
        };
    }

    private static float number(com.google.gson.JsonObject object, String key, float fallback) {
        try {
            return object.has(key) && object.get(key).isJsonPrimitive()
                    ? object.get(key).getAsFloat() : fallback;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private record UvRect(float u, float v, float width, float height) {}
    private record Face(String name, float[][] vertices, float nx, float ny, float nz) {}
}
