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
        if (!cfg.cyberspaceEnabled || !cfg.cyberspaceGroundEnabled) return original;
        return CyberspaceTerrainConsumer.wrap(original);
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
            int red = vertical > 0.5f ? (normalY > 0 ? 74 : 24) : 42;
            int green = vertical > 0.5f ? (normalY > 0 ? 48 : 18) : 27;
            int blue = vertical > 0.5f ? (normalY > 0 ? 112 : 38) : 70;
            if (normalX < -0.5f || normalZ < -0.5f) {
                red += 10;
                green += 5;
                blue += 12;
            }
            // A restrained per-face lift keeps block edges readable without neon outlines.
            red = Math.min(255, red + Math.round(top * 4));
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
}
