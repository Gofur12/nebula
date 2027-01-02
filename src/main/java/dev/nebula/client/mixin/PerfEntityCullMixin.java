package dev.nebula.client.mixin;

import dev.nebula.client.perf.Perf;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Entity yang jauh tidak digambar sama sekali. */
@Mixin(EntityRenderDispatcher.class)
public abstract class PerfEntityCullMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true, require = 0)
    private void nebula$cullFar(Entity entity, Frustum frustum, double x, double y, double z,
                                CallbackInfoReturnable<Boolean> cir) {
        if (Perf.cull(entity, x, y, z)) cir.setReturnValue(false);
    }
}
