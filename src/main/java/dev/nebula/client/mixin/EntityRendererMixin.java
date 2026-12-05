package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Configurable nametag visibility and distance, preserving vanilla behavior when disabled. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> {
    @Inject(method = "shouldShowName", at = @At("RETURN"), cancellable = true)
    private void nebula$customNameRange(T entity, double squaredDistanceToCamera,
                                        CallbackInfoReturnable<Boolean> cir) {
        boolean enabled = NebulaFeatureRuntime.enabled("custom_nametags")
                || (entity instanceof Player && NebulaFeatureRuntime.enabled("player_nametags"));
        if (!enabled) return;
        double maxDistance = Math.max(8, NebulaConfig.get().nametagDistance);
        cir.setReturnValue(squaredDistanceToCamera <= maxDistance * maxDistance);
    }
}
