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
    // Di Creative, InventoryScreen langsung diganti CreativeModeInventoryScreen.
    // Keduanya dianggap satu layar supaya suaranya hanya bunyi sekali.
    @org.spongepowered.asm.mixin.Unique
    private static boolean nebula$isInventory(Screen screen) {
        return screen instanceof InventoryScreen
                || screen instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
    }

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
        if (nebula$isInventory(previous) && !(nebula$isInventory(next)))
            SoundifyPlayback.inventory("inventory_close", 1.0F, 1.0F);
        if (nebula$isInventory(next) && !(nebula$isInventory(previous)))
            SoundifyPlayback.inventory("inventory_open", 1.0F, 1.0F);
        if (next != null && !(next instanceof AbstractContainerScreen<?>) && !(next instanceof ChatScreen)
                && !(next instanceof net.minecraft.client.gui.screens.inventory.LecternScreen))
            SoundifyPlayback.ui("tab_open", 1.0F, 0.55F);
        if (previous instanceof AbstractContainerScreen<?> && !(nebula$isInventory(previous)))
            SoundifyPlayback.inventory("inventory_close", 1.0F, 0.8F);
        if (next instanceof AbstractContainerScreen<?> container && !(nebula$isInventory(next))) {
            var menu = container.getMenu();
            boolean enderChest = next.getTitle().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents title
                    && "container.enderchest".equals(title.getKey());
            String cue = enderChest ? "ender_chest_open"
                    : menu instanceof net.minecraft.world.inventory.CrafterMenu ? "crafter_open"
                    : menu instanceof net.minecraft.world.inventory.CraftingMenu ? "crafting_table_open"
                    : menu instanceof net.minecraft.world.inventory.BlastFurnaceMenu ? "blast_furnace_open"
                    : menu instanceof net.minecraft.world.inventory.SmokerMenu ? "smoker_open"
                    : menu instanceof net.minecraft.world.inventory.FurnaceMenu ? "furnace_open"
                    : menu instanceof net.minecraft.world.inventory.HopperMenu ? "hopper_open"
                    : menu instanceof net.minecraft.world.inventory.AnvilMenu ? "anvil_open"
                    : menu instanceof net.minecraft.world.inventory.BrewingStandMenu ? "brewing_stand_open"
                    : menu instanceof net.minecraft.world.inventory.EnchantmentMenu ? "enchanting_table_open"
                    : menu instanceof net.minecraft.world.inventory.GrindstoneMenu ? "grindstone_open"
                    : menu instanceof net.minecraft.world.inventory.LoomMenu ? "loom_open"
                    : menu instanceof net.minecraft.world.inventory.SmithingMenu ? "smithing_table_open"
                    : menu instanceof net.minecraft.world.inventory.StonecutterMenu ? "stonecutter_open"
                    : menu instanceof net.minecraft.world.inventory.CartographyTableMenu ? "cartography_table_open"
                    : menu instanceof net.minecraft.world.inventory.BeaconMenu ? "beacon_open" : "container_open";
            SoundifyPlayback.inventory(cue, 1.0F, 0.8F);
        }
        if (next instanceof net.minecraft.client.gui.screens.inventory.LecternScreen && !(previous instanceof net.minecraft.client.gui.screens.inventory.LecternScreen))
            SoundifyPlayback.inventory("lectern_open", 1.0F, 0.8F);
    }
}
