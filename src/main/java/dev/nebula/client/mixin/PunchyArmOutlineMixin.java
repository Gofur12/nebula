package dev.nebula.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Mod Punchy menggambar armor di tangan orang pertama memakai warna outline badan. Akibatnya bayangan
 * outline muncul terpisah dari tangan, jadi warna outline untuk tangan dimatikan.
 * Dicek pada Punchy 3.2c; tidak berefek kalau Punchy tidak terpasang.
 */
@Pseudo
@Mixin(targets = "punchy.client.render.PunchyArmRenderer", remap = false)
public abstract class PunchyArmOutlineMixin {
    /** index 8 = parameter terakhir (outlineColor) dari method static ini. */
    @ModifyVariable(method = "renderArmorLayersOnPart", at = @At("HEAD"), argsOnly = true, index = 8,
            remap = false, require = 0)
    private static int nebula$noHandOutline(int outlineColor) {
        return 0;
    }
}
