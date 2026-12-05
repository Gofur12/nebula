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

        private static VertexConsumer wrap(VertexConsumer delegate) {
            CyberspaceTerrainConsumer wrapper = LOCAL.get();
            wrapper.delegate = delegate;
            return wrapper;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            int alpha = (color >>> 24) & 0xFF;
            delegate.setColor(0, 0, 0, alpha);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            delegate.setColor(0, 0, 0, alpha);
            return this;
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
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            delegate.setLineWidth(width);
            return this;
        }
    }
}
