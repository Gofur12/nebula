package dev.nebula.client.mixin;

import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Local-only enchantment glint controls; stack data and enchantments are untouched. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "hasFoil", at = @At("RETURN"), cancellable = true)
    private void nebula$controlGlint(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (NebulaFeatureRuntime.enabled("enchantment_glint_control")) {
            cir.setReturnValue(false);
            return;
        }

        if (NebulaFeatureRuntime.enabled("armor_glint_control")) {
            Equippable equippable = self.get(DataComponents.EQUIPPABLE);
            if (equippable != null && equippable.slot().isArmor()) {
                cir.setReturnValue(false);
            }
        }
    }
}
