package dev.nebula.client.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.gui.font.FontTexture;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

/** Linear filtering for Nebula font atlases; nearest sampling makes TTF text blocky. */
@Mixin(FontTexture.class)
public abstract class FontSmoothingMixin extends AbstractTexture {
    @Inject(method = "<init>", at = @At("TAIL"), require = 0)
    private void nebula$smooth(Supplier<String> label, GlyphRenderTypes types, boolean colored, CallbackInfo ci) {
        String name = label.get();
        if (name == null || !name.startsWith("nebulaclient:")) return;
        this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        // Clear the 256x256 page so filtering never samples leftover pixels.
        try (NativeImage blank = new NativeImage(
                colored ? NativeImage.Format.RGBA : NativeImage.Format.LUMINANCE, 256, 256, true)) {
            RenderSystem.getDevice().createCommandEncoder()
                    .writeToTexture(this.getTexture(), blank, 0, 0, 0, 0, 256, 256, 0, 0);
        }
    }
}
