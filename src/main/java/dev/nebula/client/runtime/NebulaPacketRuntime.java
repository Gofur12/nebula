package dev.nebula.client.runtime;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.net.URI;
import java.net.URL;
import java.util.Locale;
import dev.nebula.client.mixin.ServerboundMovePlayerPacketAccessor;
import dev.nebula.client.mixin.Vec3Accessor;

/** Central packet and rideable-entity bridge for the ported Meteor modules. */
public final class NebulaPacketRuntime {
    private static Connection activeConnection;
    private static boolean lastOnGround;
    private static boolean ignoreNextMovePacket;
    private static boolean silentAcceptResourcePack;
    private static final ThreadLocal<Boolean> REWRITING = ThreadLocal.withInitial(() -> false);
    private static int vehicleDelay;
    private static double lastVehicleY = Double.MAX_VALUE;
    private static boolean restoreVehiclePacket;
    private static boolean restoringVehiclePacket;

    private NebulaPacketRuntime() {}

    public static void initialize() {
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.START_CLIENT_TICK.register(client -> {
            Connection connection = client.getConnection() == null ? null : client.getConnection().getConnection();
            if (connection != activeConnection) {
                activeConnection = connection;
                resetSessionState();
            }
            if (client.player == null || client.level == null || client.gameMode == null || connection == null
                    || !client.player.isAlive() || client.player.isSpectator() || client.player.level() != client.level) {
                resetSessionState();
                return;
            }
            boolean grounded = client.player.onGround();
            if (grounded && !lastOnGround && option("anti_hunger_on_ground", true)) ignoreNextMovePacket = true;
            lastOnGround = grounded;
            tickEntityControl(client);
            if (vehicleDelay > 0) vehicleDelay--;
            if (restoreVehiclePacket && client.player.getVehicle() != null && client.getConnection() != null) {
                ServerboundMoveVehiclePacket packet = ServerboundMoveVehiclePacket.fromEntity(client.player.getVehicle());
                ((Vec3Accessor) packet.position()).nebulaclient$setY(lastVehicleY);
                restoringVehiclePacket = true;
                try { client.getConnection().send(packet); }
                finally { restoringVehiclePacket = false; restoreVehiclePacket = false; }
            }
        });
    }

    /** Clears transient packet state when the multiplayer connection changes or closes. */
    private static void resetSessionState() {
        lastOnGround = false;
        ignoreNextMovePacket = false;
        silentAcceptResourcePack = false;
        vehicleDelay = 0;
        lastVehicleY = Double.MAX_VALUE;
        restoreVehiclePacket = false;
        restoringVehiclePacket = false;
    }

    /** Packet replacement/cancellation equivalent of Meteor's PacketEvent.Send. */
    public static boolean onSend(Packet<?> packet, Connection connection) {
        Minecraft mc = Minecraft.getInstance();
        if (REWRITING.get()) return true;
        if (connection == null || mc.getConnection() == null
                || mc.getConnection().getConnection() != connection) return true;
        if (silentAcceptResourcePack && enabled("server_spoof")
                && packet instanceof ServerboundResourcePackPacket) return false;

        if (enabled("server_spoof")) {
            if (packet instanceof ServerboundCustomPayloadPacket custom) {
                String id = custom.payload().type().id().toString().toLowerCase(Locale.ROOT);
                if (option("server_spoof_block_channels", true)
                        && (id.contains("fabric") || id.contains("minecraft:register"))) return false;
                if (option("server_spoof_brand", true)
                        && id.equals("minecraft:brand")) {
                    String brand = switch (PvpModules.get("server_spoof_brand_preset")) {
                        case 1 -> "fabric";
                        case 2 -> "lunarclient";
                        case 3 -> "vanilla";
                        default -> "vanilla";
                    };
                    REWRITING.set(true);
                    try {
                        connection.send(new ServerboundCustomPayloadPacket(new BrandPayload(brand)));
                    } finally {
                        REWRITING.set(false);
                    }
                    return false;
                }
            }
        }

        if (enabled("anti_hunger") && mc.player != null && mc.level != null && mc.gameMode != null
                && mc.player.level() == mc.level && mc.player.isAlive() && !mc.player.isSpectator()
                && !mc.player.isPassenger() && !mc.player.isInWater() && !mc.player.isUnderWater()) {
            if (ignoreNextMovePacket && packet instanceof ServerboundMovePlayerPacket) {
                ignoreNextMovePacket = false;
            } else {
                if (packet instanceof net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket command
                        && option("anti_hunger_sprint", true)
                        && command.getAction() == net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.START_SPRINTING) return false;
                if (packet instanceof ServerboundMovePlayerPacket movement
                        && option("anti_hunger_on_ground", true) && mc.player.onGround()
                        && mc.player.fallDistance <= 0.0F && !mc.gameMode.isDestroying()) {
                    ((ServerboundMovePlayerPacketAccessor) movement).nebulaclient$setOnGround(false);
                }
            }
        }

        if (!restoringVehiclePacket && enabled("entity_control")
                && packet instanceof ServerboundMoveVehiclePacket vehicle
                && option("entitycontrol_anti_kick", true) && mc.player != null && mc.level != null && mc.gameMode != null
                && mc.player.level() == mc.level && mc.player.isAlive() && !mc.player.isSpectator()
                && mc.player.getVehicle() != null && mc.player.getVehicle().level() == mc.level
                && !mc.player.getVehicle().onGround()
                && !mc.player.getVehicle().isFlyingVehicle()) {
            double y = vehicle.position().y;
            if (vehicleDelay <= 0 && lastVehicleY != Double.MAX_VALUE
                    && (y >= lastVehicleY || lastVehicleY - y < 0.03130D)) {
                ((Vec3Accessor) vehicle.position()).nebulaclient$setY(lastVehicleY - 0.03130D);
                vehicleDelay = Math.max(1, PvpModules.get("entitycontrol_delay"));
                restoreVehiclePacket = true;
            }
            lastVehicleY = y;
        }
        return true;
    }

    /** Incoming packet equivalent of Meteor's PacketEvent.Receive. */
    public static boolean onReceive(Packet<?> packet, Connection connection) {
        Minecraft mc = Minecraft.getInstance();
        if (connection == null || mc.getConnection() == null
                || mc.getConnection().getConnection() != connection) return true;
        if (enabled("server_spoof") && option("server_spoof_resource_pack", false)
                && packet instanceof ClientboundResourcePackPushPacket pack) {
            try {
                URL url = URI.create(pack.url()).toURL();
                String protocol = url.getProtocol();
                if (!"http".equalsIgnoreCase(protocol) && !"https".equalsIgnoreCase(protocol)) return false;
                connection.send(new ServerboundResourcePackPacket(pack.id(), ServerboundResourcePackPacket.Action.ACCEPTED));
                connection.send(new ServerboundResourcePackPacket(pack.id(), ServerboundResourcePackPacket.Action.DOWNLOADED));
                connection.send(new ServerboundResourcePackPacket(pack.id(), ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED));
                silentAcceptResourcePack = true;
                mc.getDownloadedPackSource().pushPack(pack.id(), url, pack.hash());
                if (mc.player != null) mc.player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal("Nebula: accepting server resource pack."), false);
            } catch (Exception ex) {
                if (mc.player != null) mc.player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal("Nebula: invalid server resource-pack URL."), false);
            }
            return false;
        }
        if (enabled("entity_control") && packet instanceof ClientboundMoveVehiclePacket
                && option("entitycontrol_cancel_server_packets", false)
                && mc.player != null && mc.level != null && mc.gameMode != null
                && mc.player.level() == mc.level && mc.player.isAlive()
                && !mc.player.isSpectator() && mc.player.getVehicle() != null
                && mc.player.getVehicle().level() == mc.level
                && mc.player.getVehicle().getControllingPassenger() == mc.player) return false;
        return true;
    }

    public static void onPackReloadSuccess() { silentAcceptResourcePack = false; }
    public static boolean isSilentAcceptResourcePack() { return silentAcceptResourcePack; }

    private static void sendCriticalPositions(Minecraft mc, double... heights) {
        if (mc == null || mc.player == null || mc.level == null || mc.gameMode == null
                || mc.getConnection() == null || !mc.player.isAlive() || mc.player.isSpectator()
                || mc.player.level() != mc.level) return;
        for (double height : heights) {
            mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(
                    mc.player.getX(), mc.player.getY() + height, mc.player.getZ(), false, false));
        }
    }

    private static void tickEntityControl(Minecraft mc) {
        if (!enabled("entity_control") || mc.player == null || mc.level == null
                || mc.gameMode == null || mc.getConnection() == null || mc.options == null
                || mc.screen != null || !mc.player.isAlive() || mc.player.isSpectator()
                || mc.player.level() != mc.level) return;
        Entity vehicle = mc.player.getVehicle();
        if (vehicle == null || vehicle.level() != mc.level
                || vehicle.getControllingPassenger() != mc.player) return;
        String type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).toString();
        if (type.equals("minecraft:minecart") || type.equals("minecraft:llama")
                || type.equals("minecraft:trader_llama")) return;

        Vec3 velocity = vehicle.getDeltaMovement();
        double vx = velocity.x, vy = velocity.y, vz = velocity.z;
        if (option("entitycontrol_speed", false)
                && (!option("entitycontrol_only_ground", false) || vehicle.onGround() || vehicle.isFlyingVehicle())
                && (option("entitycontrol_in_water", true) || !vehicle.isInWater())) {
            double forward = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
            double sideways = (mc.options.keyLeft.isDown() ? 1 : 0) - (mc.options.keyRight.isDown() ? 1 : 0);
            double length = Math.sqrt(forward * forward + sideways * sideways);
            if (length > 0) {
                forward /= length; sideways /= length;
                double yaw = Math.toRadians(mc.player.getYRot());
                double speed = PvpModules.get("entitycontrol_horizontal_speed") / 20.0;
                vx = (sideways * Math.cos(yaw) - forward * Math.sin(yaw)) * speed;
                vz = (forward * Math.cos(yaw) + sideways * Math.sin(yaw)) * speed;
            }
        }
        if (option("entitycontrol_flight", false)) {
            vy = 0;
            if (mc.options.keyJump.isDown()) vy += PvpModules.get("entitycontrol_vertical_speed") / 20.0;
            if (mc.options.keySprint.isDown()) vy -= PvpModules.get("entitycontrol_vertical_speed") / 20.0;
            else vy -= PvpModules.get("entitycontrol_fall_speed") / 20.0;
        }
        vehicle.setDeltaMovement(vx, vy, vz);
        if (option("entitycontrol_lock_yaw", true)) vehicle.setYRot(mc.player.getYRot());
    }

    private static boolean enabled(String id) {
        return NebulaConfig.get().moduleStates.getOrDefault(id, false);
    }
    private static boolean option(String key, boolean fallback) {
        Integer value = NebulaConfig.get().pvpOptions.get(key);
        return value == null ? fallback : value != 0;
    }
}
