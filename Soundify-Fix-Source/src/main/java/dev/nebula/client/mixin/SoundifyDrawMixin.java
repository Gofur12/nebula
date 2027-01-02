package dev.nebula.client.mixin;

import com.soundify.sound.SoundifyPlayback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.FishingRodItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class SoundifyDrawMixin {
    @Unique private int soundify$loadWindow;
    @Unique private net.minecraft.world.InteractionHand soundify$loadHand;

    @Inject(method = "tick", at = @At("TAIL"))
    private void soundify$draw(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer)(Object)this;
        if (player != Minecraft.getInstance().player) return;
        if (player.isUsingItem() && player.getUseItem().getItem() instanceof CrossbowItem) {
            // Komponen "terisi" dari server bisa telat beberapa tick setelah tombol dilepas.
            soundify$loadWindow = 20;
            soundify$loadHand = player.getUsedItemHand();
        }
        if (soundify$loadWindow <= 0) return;
        soundify$loadWindow--;
        var held = player.getItemInHand(soundify$loadHand);
        if (!(held.getItem() instanceof CrossbowItem)) {
            soundify$loadWindow = 0;
            return;
        }
        var charged = held.get(net.minecraft.core.component.DataComponents.CHARGED_PROJECTILES);
        if (charged == null || charged.isEmpty()) return;
        soundify$loadWindow = 0;
        if (charged.contains(net.minecraft.world.item.Items.FIREWORK_ROCKET)) {
            SoundifyPlayback.movement("firework_ready", 1.0F, 0.65F);
        } else {
            var registry = player.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
            if (net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(
                    registry.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PIERCING), held) > 0)
                SoundifyPlayback.movement("crossbow_piercing_ready", 1.0F, 0.65F);
        }
    }
}
