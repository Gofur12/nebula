package dev.nebula.client.runtime;

import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;

/** Packet-level compatibility hooks for modules that intentionally alter client movement reports. */
public final class NebulaPacketRuntime {
    private static boolean lastOnGround;
    private static boolean ignoreNextMovePacket;

    private NebulaPacketRuntime() {}

    public static void initialize() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                lastOnGround = false;
                ignoreNextMovePacket = false;
                return;
            }
            boolean grounded = client.player.onGround();
            if (grounded && !lastOnGround && option("anti_hunger_on_ground", true)) {
                // Preserve one truthful landing report so the server still applies fall damage.
                ignoreNextMovePacket = true;
            }
            lastOnGround = grounded;
        });
    }

    /** @return true to send the packet, false to cancel it. */
    public static boolean onSend(Packet<?> packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null || !enabled("anti_hunger")) return true;
        if (ignoreNextMovePacket && packet instanceof ServerboundMovePlayerPacket) {
            ignoreNextMovePacket = false;
            return true;
        }
        if (mc.player.isPassenger() || mc.player.isInWater() || mc.player.isUnderWater()) return true;

        if (packet instanceof ServerboundPlayerCommandPacket command
                && option("anti_hunger_sprint", true)
                && command.getAction() == ServerboundPlayerCommandPacket.Action.START_SPRINTING) {
            return false;
        }

        if (packet instanceof ServerboundMovePlayerPacket movement
                && option("anti_hunger_on_ground", true)
                && mc.player.onGround()
                && mc.player.fallDistance <= 0.0F
                && !mc.gameMode.isDestroying()) {
            ((ServerboundMovePlayerPacketAccessor) movement).nebulaclient$setOnGround(false);
        }
        return true;
    }

    private static boolean enabled(String id) {
        return NebulaConfig.get().moduleStates.getOrDefault(id, false);
    }

    private static boolean option(String key, boolean fallback) {
        Integer value = NebulaConfig.get().pvpOptions.get(key);
        return value == null ? fallback : value != 0;
    }
}
