package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import Dev.lyricszymu.gui.theme.ZymuVanillaThemeRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EditBox.class})
public abstract class ZymuTextFieldMixin {
   @Shadow
   private boolean field_2095;

   @Invoker("isEditable")
   protected abstract boolean lyricszymu$invokeIsEditable();
   private boolean lyricszymu$savedDrawsBg;
   private boolean lyricszymu$overrodeBg;

   @Inject(
      method = {"method_48579"},
      at = {@At("HEAD")},
      require = 0
   )
   private void lyricszymu$preRenderTextField(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      EditBox var6 = (EditBox)(Object)this;
      this.lyricszymu$overrodeBg = false;
      if (var6.visible && ZymuMenuRenderer.shouldStyleTextField(var6)) {
         if (this.field_2095) {
            this.lyricszymu$savedDrawsBg = true;
            this.lyricszymu$overrodeBg = true;
            this.field_2095 = false;
            ZymuVanillaThemeRenderer.renderTextFieldBg(var1, var6.getX(), var6.getY(), var6.getWidth(), var6.getHeight(), var6.isFocused(), this.lyricszymu$invokeIsEditable());
         }
      }
   }

   @Inject(
      method = {"method_48579"},
      at = {@At("RETURN")},
      require = 0
   )
   private void lyricszymu$postRenderTextField(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.lyricszymu$overrodeBg) {
         this.field_2095 = this.lyricszymu$savedDrawsBg;
         this.lyricszymu$overrodeBg = false;
      }
   }
}
