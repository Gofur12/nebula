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
        VertexConsumer result = original;
        if (cfg.cyberspaceEnabled && cfg.cyberspaceGroundEnabled) {
            result = CyberspaceTerrainConsumer.wrap(result);
        }
        if (cfg.moduleStates.getOrDefault("world_glow", false)) {
            result = WorldLightConsumer.wrap(result);
        }
        return result;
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

    private static final class CyberspaceTerrainConsumer implements VertexConsumer {
        private static final ThreadLocal<CyberspaceTerrainConsumer> LOCAL =
                ThreadLocal.withInitial(CyberspaceTerrainConsumer::new);

        private VertexConsumer delegate;

        private static VertexConsumer wrap(VertexConsumer delegate) {
            CyberspaceTerrainConsumer wrapper = LOCAL.get();
            wrapper.delegate = delegate;
            return wrapper;
        }

        // The PCB skin and circuit details are drawn by CyberspaceRenderer. Force the
        // baked terrain RGB to black so vanilla grass/stone/dirt texels cannot bleed through;
        // retain alpha so cutout foliage and other transparent geometry keep their shape.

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
