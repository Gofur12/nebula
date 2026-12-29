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
    @Unique private boolean soundify$wasDrawingBow;
    @Unique private boolean soundify$wasDrawingCrossbow;
    @Unique private int soundify$lastSlot = -1;

    @Inject(method = "tick", at = @At("TAIL"))
    private void soundify$draw(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer)(Object)this;
        if (player != Minecraft.getInstance().player) return;
        boolean bow = player.isUsingItem() && player.getUseItem().getItem() instanceof BowItem;
        boolean crossbow = player.isUsingItem() && player.getUseItem().getItem() instanceof CrossbowItem;
        if (bow && !soundify$wasDrawingBow)
            SoundifyPlayback.inventory("bow_pull", 1.0F, 0.65F);
        soundify$wasDrawingBow = bow;
        soundify$wasDrawingCrossbow = crossbow;
        int slot = player.getInventory().getSelectedSlot();
        if (slot != soundify$lastSlot && soundify$lastSlot >= 0) {
            var item = player.getMainHandItem().getItem();
            if (item instanceof BowItem) SoundifyPlayback.inventory("bow_select", 1.0F, 0.65F);
            else if (item instanceof CrossbowItem) SoundifyPlayback.inventory("crossbow_select", 1.0F, 0.65F);
            else if (item instanceof FishingRodItem) SoundifyPlayback.inventory("fishing_rod_select", 1.0F, 0.65F);
        }
        soundify$lastSlot = slot;
    }
}
