package dev.nebula.client.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Applies the Cyberspace material while chunk terrain is emitted.
 * Hooking renderBatched catches the actual chunk-mesh path, including foliage models,
 * instead of relying on a later world-space texture overlay to hide vanilla colors.
 */
@Mixin(BlockRenderDispatcher.class)
public abstract class BlockRenderDispatcherMixin {
    @ModifyVariable(
            method = "renderBatched(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLjava/util/List;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private VertexConsumer nebula$applyCyberspaceMaterial(VertexConsumer original) {
        NebulaConfig cfg = NebulaConfig.get();
        VertexConsumer result = original;
        if (cfg.cyberspaceEnabled && cfg.cyberspaceGroundEnabled) {
            result = CyberspaceTerrainConsumer.wrap(result);
        }
        if (cfg.moduleStates.getOrDefault("world_glow", false)) {
            result = WorldLightConsumer.wrap(result);
        }
        return result;
    }

    private static final class CyberspaceTerrainConsumer implements VertexConsumer {
        private static final ThreadLocal<CyberspaceTerrainConsumer> LOCAL =
                ThreadLocal.withInitial(CyberspaceTerrainConsumer::new);
        private VertexConsumer delegate;
        private float normalX, normalY, normalZ;
        private int pendingAlpha = 255;
        private boolean normalReady;

        private static VertexConsumer wrap(VertexConsumer delegate) {
            CyberspaceTerrainConsumer wrapper = LOCAL.get();
            wrapper.delegate = delegate;
            return wrapper;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            normalReady = false;
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            pendingAlpha = (color >>> 24) & 0xFF;
            if (normalReady) applyFaceMaterial();
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            pendingAlpha = alpha;
            if (normalReady) applyFaceMaterial();
            return this;
        }

        /**
         * Give each face a different deep-violet material tint. Previously every vertex
         * was forced to black, so the world became an almost invisible silhouette and
         * the separate circuit lines were the only readable geometry.
         */
        private void applyFaceMaterial() {
            float top = Math.max(0.0f, normalY);
            float vertical = Math.abs(normalY);
            // Separate top, underside and each side plane more decisively so the terrain
            // reads as individual blocks instead of one dark silhouette under the PCB.
            int red;
            int green;
            int blue;
            if (vertical > 0.5f) {
                red = normalY > 0 ? 92 : 18;
                green = normalY > 0 ? 62 : 12;
                blue = normalY > 0 ? 142 : 30;
            } else if (normalX > 0.5f || normalZ > 0.5f) {
                red = 50;
                green = 31;
                blue = 88;
            } else {
                red = 34;
                green = 21;
                blue = 61;
            }
            // A small top-facing lift preserves a soft violet material rather than a neon edge.
            red = Math.min(255, red + Math.round(top * 3));
            delegate.setColor(red, green, blue, pendingAlpha);
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            normalX = x;
            normalY = y;
            normalZ = z;
            normalReady = true;
            applyFaceMaterial();
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            delegate.setLineWidth(width);
            return this;
        }
    }
    /** Terrain emissive lighting; preserves geometry, texture and tint. */
    private static final class WorldLightConsumer implements VertexConsumer {
        private static final ThreadLocal<WorldLightConsumer> LOCAL =
                ThreadLocal.withInitial(WorldLightConsumer::new);
        private VertexConsumer delegate;
        static VertexConsumer wrap(VertexConsumer delegate) {
            WorldLightConsumer wrapper = LOCAL.get();
            wrapper.delegate = delegate;
            return wrapper;
        }
        @Override public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z); return this;
        }
        @Override public VertexConsumer setColor(int r, int g, int b, int a) {
            delegate.setColor(r, g, b, a); return this;
        }
        @Override public VertexConsumer setColor(int color) {
            delegate.setColor(color); return this;
        }
        @Override public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v); return this;
        }
        @Override public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v); return this;
        }
        @Override public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(240, 240); return this;
        }
        @Override public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z); return this;
        }
        @Override public VertexConsumer setLineWidth(float width) {
            delegate.setLineWidth(width); return this;
        }
    }

}
