package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import dev.nebula.client.visual.sky.CustomSkyRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.BlockHitResult;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Applies the configured color to the vanilla target-block outline. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    /**
     * LevelRenderer clears the main framebuffer with fogColor before the sky pass.
     * Vanilla's daytime sky is largely this clear color, so replacing only the
     * SkyRenderer disc leaves a blue/white background visible during daytime.
     * Keep the clear color in the same deep-cosmic range while Custom Sky is on;
     * terrain fog remains supplied separately through terrainFog.
     */
    @ModifyVariable(method = "renderLevel", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Vector4f nebula$customSkyClearColor(Vector4f vanillaColor) {
        if (!NebulaConfig.get().customSkyEnabled) return vanillaColor;
        return CustomSkyRenderer.getDaylightClearColor(Minecraft.getInstance());
    }
    @ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int nebula$customBlockOutlineColor(int vanillaColor) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !(mc.hitResult instanceof BlockHitResult blockHit)) {
            return vanillaColor;
        }
        boolean blockHighlight = NebulaFeatureRuntime.enabled("block_highlight")
                || NebulaFeatureRuntime.enabled("block_outline_customization");
        boolean containerHighlight = NebulaFeatureRuntime.enabled("container_highlight")
                && mc.level.getBlockState(blockHit.getBlockPos()).hasBlockEntity();
        if (!blockHighlight && !containerHighlight) return vanillaColor;
        NebulaConfig cfg = NebulaConfig.get();
        int selected = containerHighlight ? cfg.containerHighlightColor : cfg.blockOutlineColor;
        return 0xFF000000 | selected;
    }
}
