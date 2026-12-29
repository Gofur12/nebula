package dev.nebula.client.mixin;

import com.soundify.sound.SoundifyPlayback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Soundify's inventory and chat open/close cues, limited to in-world transitions. */
@Mixin(Minecraft.class)
public abstract class SoundifyScreenMixin {
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void soundify$screenChanged(Screen next, CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        if (client.level == null) return;
        Screen previous = client.screen;
        if (previous == next) return;
        if (previous instanceof ChatScreen && !(next instanceof ChatScreen))
            SoundifyPlayback.ui("chatclose", 1.0F, 1.0F);
        if (next instanceof ChatScreen && !(previous instanceof ChatScreen))
            SoundifyPlayback.ui("chatopen", 1.0F, 1.0F);
        if (previous instanceof InventoryScreen && !(next instanceof InventoryScreen))
            SoundifyPlayback.inventory("inventory_close", 1.0F, 1.0F);
        if (next instanceof InventoryScreen && !(previous instanceof InventoryScreen))
            SoundifyPlayback.inventory("inventory_open", 1.0F, 1.0F);
        if (next != null && !(next instanceof AbstractContainerScreen<?>) && !(next instanceof ChatScreen))
            SoundifyPlayback.ui("tab_open", 1.0F, 0.55F);
        if (previous instanceof AbstractContainerScreen<?> && !(previous instanceof InventoryScreen))
            SoundifyPlayback.inventory("inventory_close", 1.0F, 0.8F);
        if (next instanceof AbstractContainerScreen<?> && !(next instanceof InventoryScreen)) {
            String n = next.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
            String cue = n.contains("enderchest") ? "ender_chest_open" : n.contains("crafter") ? "crafter_open" : n.contains("lectern") ? "lectern_open" : n.contains("craft") ? "crafting_table_open" : n.contains("blast") ? "blast_furnace_open" : n.contains("smoker") ? "smoker_open" : n.contains("furnace") ? "furnace_open" : n.contains("hopper") ? "hopper_open" : n.contains("anvil") ? "anvil_open" : n.contains("brewing") ? "brewing_stand_open" : n.contains("enchant") ? "enchanting_table_open" : n.contains("grindstone") ? "grindstone_open" : n.contains("loom") ? "loom_open" : n.contains("smithing") ? "smithing_table_open" : n.contains("stonecutter") ? "stonecutter_open" : n.contains("cartograph") ? "cartography_table_open" : n.contains("beacon") ? "beacon_open" : "container_open";
            SoundifyPlayback.inventory(cue, 1.0F, 0.8F);
        }
    }
}
