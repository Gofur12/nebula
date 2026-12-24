package dev.nebula.client.mixin;

import dev.nebula.client.font.FontManager;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Routes Minecraft's standard text faces through the selected Nebula font. */
@Mixin(net.minecraft.client.gui.font.FontManager.class)
public abstract class GlobalFontManagerMixin {
    @Invoker("getFontSetRaw")
    protected abstract FontSet nebula$invokeGetFontSetRaw(Identifier id);

    @Inject(method = "getFontSetRaw", at = @At("HEAD"), cancellable = true, require = 0)
    private void nebula$useSelectedGlobalFont(Identifier id, CallbackInfoReturnable<FontSet> cir) {
        if (!id.getNamespace().equals("minecraft")) return;
        String path = id.getPath();
        if (!path.equals("default") && !path.equals("uniform")) return;

        var selected = FontManager.current();
        Identifier replacement = Identifier.fromNamespaceAndPath("nebulaclient", selected.id);
        cir.setReturnValue(nebula$invokeGetFontSetRaw(replacement));
    }
}
