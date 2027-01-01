package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.cosmetic.CosmeticCategory;
import dev.nebula.client.cosmetic.CosmeticManager;
import dev.nebula.client.cosmetic.CosmeticRenderer;
import dev.nebula.client.cosmetic.CosmeticTextures;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Use the selected cape texture for the local player's vanilla elytra layer. */
@Mixin(WingsLayer.class)
public abstract class CosmeticWingsMixin {
    @Inject(method = "getPlayerElytraTexture", at = @At("RETURN"), cancellable = true)
    private static void nebula$capeOnElytra(HumanoidRenderState state,
                                            CallbackInfoReturnable<Identifier> cir) {
        if (!NebulaConfig.get().cosmeticsEnabled || !CosmeticRenderer.isLocal(state)) return;
        for (CosmeticCategory category : new CosmeticCategory[] {
                CosmeticCategory.CAPE_MINECRAFT, CosmeticCategory.CAPE_SKINPACK}) {
            var model = CosmeticManager.enabledModel(category);
            if (model == null) continue;
            Identifier texture = CosmeticTextures.textureId(model);
            if (texture != null) cir.setReturnValue(texture);
            return;
        }
    }
}
