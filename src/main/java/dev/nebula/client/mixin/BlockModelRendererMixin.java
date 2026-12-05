package dev.nebula.client.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.renderer.block.BlockModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Applies the Cyberspace material pass to actual baked block-model vertices.
 *
 * This is deliberately a vertex-color transform: original block geometry, UVs,
 * lightmaps, culling and chunk meshes remain owned by Minecraft.
 */
@Mixin(BlockModelRenderer.class)
public abstract class BlockModelRendererMixin {
    @ModifyVariable(
            method = "render(Lnet/minecraft/world/level/BlockAndTintGetter;Ljava/util/List;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZI)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private VertexConsumer nebula$applyCyberspaceMaterial(VertexConsumer original) {
        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.cyberspaceEnabled || !cfg.cyberspaceGroundEnabled) return original;
        return CyberspaceTerrainConsumer.wrap(original);
    }

    /**
     * Reusable per-render-thread adapter. Chunk compilation can invoke this for
     * thousands of blocks, so avoid allocating one wrapper per block.
     */
    private static final class CyberspaceTerrainConsumer implements VertexConsumer {
        private static final ThreadLocal<CyberspaceTerrainConsumer> LOCAL =
                ThreadLocal.withInitial(CyberspaceTerrainConsumer::new);

        private VertexConsumer delegate;

        private static VertexConsumer wrap(VertexConsumer delegate) {
            CyberspaceTerrainConsumer wrapper = LOCAL.get();
            wrapper.delegate = delegate;
            return wrapper;
        }

        private static int shade(int channel, float factor) {
            return Math.max(0, Math.min(255, Math.round(channel * factor)));
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            // Deep indigo base with a restrained blue lift: vanilla textures remain
            // legible, but the entire baked terrain takes on a dark digital material.
            delegate.setColor(shade(red, 0.24F), shade(green, 0.19F),
                    shade(blue, 0.48F), alpha);
            return this;
        }

        @Override
        public VertexConsumer setColor(int argb) {
            int alpha = (argb >>> 24) & 0xFF;
            int red = (argb >>> 16) & 0xFF;
            int green = (argb >>> 8) & 0xFF;
            int blue = argb & 0xFF;
            return setColor(red, green, blue, alpha);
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
