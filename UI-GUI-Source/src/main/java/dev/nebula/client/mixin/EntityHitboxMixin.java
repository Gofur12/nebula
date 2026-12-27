package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.PvpModules;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.TridentItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Nebula-native port of the source Hitboxes pick-radius hook.
 * This affects only local client picking; it does not alter server collision boxes.
 */
@Mixin(Entity.class)
public abstract class EntityHitboxMixin {
    @Inject(method = "getPickRadius", at = @At("HEAD"), cancellable = true)
    private void nebula$expandSelectedHitboxes(CallbackInfoReturnable<Float> cir) {
        if (!NebulaConfig.get().moduleStates.getOrDefault("hitboxes", false)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        Entity entity = (Entity) (Object) this;
        if (!(entity instanceof LivingEntity living) || !living.isAlive() || entity == mc.player) return;

        boolean selected = entity instanceof Player
                ? PvpModules.get("hitboxes_players") != 0
                : entity instanceof Enemy
                    ? PvpModules.get("hitboxes_hostiles") != 0
                    : PvpModules.get("hitboxes_passives") != 0;
        if (!selected) return;

        if (entity instanceof Player player && PvpModules.get("hitboxes_ignore_friends") != 0) {
            String name = player.getGameProfile().name();
            for (String friend : NebulaConfig.get().triggerFriends) {
                if (friend != null && friend.trim().equalsIgnoreCase(name)) return;
            }
        }

        if (PvpModules.get("hitboxes_only_weapon") != 0 && !hasSelectedWeapon(mc.player.getMainHandItem())) return;
        float expansion = PvpModules.get("hitboxes_expand") / 100.0f;
        if (expansion > 0.0f) cir.setReturnValue(expansion);
    }

    private static boolean hasSelectedWeapon(ItemStack stack) {
        return (PvpModules.get("hitboxes_sword") != 0 && stack.is(ItemTags.SWORDS))
                || (PvpModules.get("hitboxes_axe") != 0 && stack.is(ItemTags.AXES))
                || (PvpModules.get("hitboxes_pickaxe") != 0 && stack.is(ItemTags.PICKAXES))
                || (PvpModules.get("hitboxes_shovel") != 0 && stack.is(ItemTags.SHOVELS))
                || (PvpModules.get("hitboxes_hoe") != 0 && stack.is(ItemTags.HOES))
                || (PvpModules.get("hitboxes_mace") != 0 && stack.getItem() instanceof MaceItem)
                || (PvpModules.get("hitboxes_spear") != 0 && stack.is(ItemTags.SPEARS))
                || (PvpModules.get("hitboxes_trident") != 0 && stack.getItem() instanceof TridentItem);
    }
}
