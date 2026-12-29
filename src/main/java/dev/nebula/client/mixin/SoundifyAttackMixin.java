package dev.nebula.client.mixin;

import com.soundify.sound.SoundifyPlayback;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Local attack swing cue; damage and kill confirmation remain separate from input. */
@Mixin(MultiPlayerGameMode.class)
public abstract class SoundifyAttackMixin {
    @Inject(method = "attack", at = @At("HEAD"))
    private void soundify$attack(Player player, Entity target, CallbackInfo ci) {
        if (player == null || target == null) return;
        ItemStack held = player.getMainHandItem();
        String cue;
        if (held.is(ItemTags.SWORDS)) cue = "sword_swing";
        else if (held.is(ItemTags.AXES)) cue = "axe_swing";
        else if (held.isEmpty()) cue = "stick_swing";
        else cue = "tool_swing";
        SoundifyPlayback.combat(cue, 1.0F, 0.7F);
        com.soundify.sound.CombatCueTracker.record(target);
    }
}
