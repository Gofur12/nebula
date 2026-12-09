package Dev.lyricszymu.mixin;

import Dev.lyricszymu.app.sky.WorldSky;
import Dev.lyricszymu.config.ConfigManager;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({FogRenderer.class})
public abstract class FogRendererMixin {
   @Inject(
      method = {"method_62185"},
      at = {@At("RETURN")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$skyFog(Camera camera, float pt, ClientLevel level, int renderDistance, float darken, CallbackInfoReturnable<Vector4f> cir) {
      if (camera.getFluidInCamera() == FogType.NONE && ConfigManager.get().enabled) {
         Vector4f v = (Vector4f)cir.getReturnValue();
         if (v != null && WorldSky.tintFog(v)) {
            cir.setReturnValue(v);
         }
      }
   }
}
