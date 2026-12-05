package dev.nebula.client.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Darkens actual baked block-model vertex colors while preserving the vanilla
 * model geometry, UVs, lighting and chunk mesh lifecycle.
 */
@Mixin(ModelBlockRenderer.class)
public abstract class BlockModelRendererMixin {
    @ModifyVariable(
            method = "tesselateBlock(Lnet/minecraft/world/level/BlockAndTintGetter;Ljava/util/List;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZI)V",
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

        private static int[] pcbPalette(int red, int green, int blue) {
            // Collapse the vanilla block's strong hue identity into a near-black PCB substrate.
            // A narrow luminance range preserves just enough surface relief to read block geometry,
            // while the blue/violet bias matches the reference's dark electronic ground.
            double luminance = red * 0.2126 + green * 0.7152 + blue * 0.0722;
            return new int[] {
                    clamp((int) Math.round(5.0 + luminance * 0.105)),
                    clamp((int) Math.round(3.0 + luminance * 0.075)),
                    clamp((int) Math.round(12.0 + luminance * 0.205))
            };
        }

        private static int clamp(int value) {
            return Math.max(0, Math.min(255, value));
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            int alpha = (color >>> 24) & 0xFF;
            int red = (color >>> 16) & 0xFF;
            int green = (color >>> 8) & 0xFF;
            int blue = color & 0xFF;
            int[] pcb = pcbPalette(red, green, blue);
            delegate.setColor(pcb[0], pcb[1], pcb[2], alpha);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            int[] pcb = pcbPalette(red, green, blue);
            delegate.setColor(pcb[0], pcb[1], pcb[2], alpha);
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
