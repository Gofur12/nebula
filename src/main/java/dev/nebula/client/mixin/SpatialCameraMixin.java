package dev.nebula.client.mixin;

import dev.nebula.client.ui.render.WorldGui;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Third person: kamera geser ke samping saat menu terbuka, supaya player tidak ketutup panel. */
@Mixin(Camera.class)
public abstract class SpatialCameraMixin {
    @Shadow
    protected abstract void setPosition(Vec3 pos);

    @Inject(method = "setup", at = @At("TAIL"))
    private void nebula$shoulder(CallbackInfo ci) {
        Camera self = (Camera) (Object) this;
        Vec3 shifted = WorldGui.shoulderPosition(self);
        if (shifted != null) setPosition(shifted);
    }
}
