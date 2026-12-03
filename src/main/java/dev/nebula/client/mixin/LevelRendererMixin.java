package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Applies the configured color to the vanilla target-block outline. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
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
