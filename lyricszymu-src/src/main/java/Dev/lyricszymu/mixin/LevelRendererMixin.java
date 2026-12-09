package Dev.lyricszymu.mixin;

import Dev.lyricszymu.app.Core;
import Dev.lyricszymu.app.sky.WorldSky;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.render.Chroma;
import Dev.lyricszymu.render.Hud;
import Dev.lyricszymu.render.WorldLyrics;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LevelRenderer.class})
public abstract class LevelRendererMixin {
   @Shadow
   @Final
   private RenderBuffers field_20951;
   @Shadow
   @Final
   private LevelRenderState field_61737;

   @Inject(
      method = {"method_22710"},
      at = {@At("HEAD")},
      require = 0
   )
   private void lyricszymu$matrices(
      GraphicsResourceAllocator var1,
      DeltaTracker var2,
      boolean var3,
      Camera var4,
      Matrix4f var5,
      Matrix4f var6,
      Matrix4f var7,
      GpuBufferSlice var8,
      Vector4f var9,
      boolean var10,
      CallbackInfo var11
   ) {
      if (ConfigManager.get().enabled) {
         Chroma.capture(var4, var5, var6, var8);
      }
   }

   @Inject(
      method = {"method_62214(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/class_11658;Lnet/minecraft/class_3695;Lorg/joml/Matrix4f;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;ZLnet/minecraft/class_9925;Lnet/minecraft/class_9925;)V"},
      slice = {@Slice(
         from = @At(
            value = "INVOKE_STRING",
            target = "Lnet/minecraft/class_3695;method_15405(Ljava/lang/String;)V",
            args = {"ldc=submitEntities"}
         )
      )},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_4618;method_23285()V",
         shift = Shift.AFTER,
         ordinal = 0
      )},
      require = 0
   )
   private void lyricszymu$afterEntities(CallbackInfo var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2 != null && var2.level != null && var2.player != null) {
         PoseStack var3 = new PoseStack();
         BufferSource var4 = this.field_20951 != null ? this.field_20951.bufferSource() : var2.renderBuffers().bufferSource();
         Vec3 var5 = this.field_61737 != null && this.field_61737.cameraRenderState != null && this.field_61737.cameraRenderState.pos != null
            ? this.field_61737.cameraRenderState.pos
            : var2.gameRenderer.getMainCamera().position();
         WorldSky.render(var3, var4, var5);
         if (!Chroma.drawsLate() && !WorldLyrics.lateForShaders()) {
            Hud.renderWorldSky(var3, var4);
            WorldLyrics.renderWorld(var3, var4);
         } else {
            Chroma.deferred = true;
         }
      }
   }

   @Inject(
      method = {"method_62214(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/class_11658;Lnet/minecraft/class_3695;Lorg/joml/Matrix4f;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;ZLnet/minecraft/class_9925;Lnet/minecraft/class_9925;)V"},
      at = {@At(
         value = "INVOKE:LAST",
         target = "Lnet/minecraft/class_4597$class_4598;method_22993()V"
      )},
      require = 0
   )
   private void lyricszymu$endMain(CallbackInfo var1) {
      Core.renderWorldPhoneMenu(new PoseStack());
   }
}
