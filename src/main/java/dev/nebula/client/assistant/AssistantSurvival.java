package dev.nebula.client.assistant;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Read-only survival status, based on data already visible to the client. */
public final class AssistantSurvival {
    private AssistantSurvival() {}
    public static String status(boolean coordinates) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return "Belum masuk dunia Minecraft.";
        if (coordinates) {
            var pos = player.blockPosition();
            return "Koordinat: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
        }
        return "HP: " + Math.round(player.getHealth()) + " / " + Math.round(player.getMaxHealth())
            + " | Hunger: " + player.getFoodData().getFoodLevel() + " / 20";
    }
}
