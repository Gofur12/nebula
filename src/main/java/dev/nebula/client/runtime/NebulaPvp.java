package dev.nebula.client.runtime;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Gated Nebula-native Combat runtime. Only AutoTotem and warning-only ArrowDodge execute in this pass. */
public final class NebulaPvp {
    private static final Map<String, String> STATUS = new ConcurrentHashMap<>();
    private static boolean failedOnce;
    private NebulaPvp() {}
    public static void initialize() { }
    public static String status(String id) { return STATUS.getOrDefault(id, "Off"); }

    public static void tick(Minecraft mc) {
        PvpUtil.beginTick();
        try {
            tickAutoTotem(mc);
            tickArrowDodge(mc);
            for (PvpModules.Mod module : PvpModules.MODULES) {
                String id = module.id();
                if (!PvpUtil.on(id)) STATUS.put(id, "Off");
                else if (!id.equals("auto_totem") && !id.equals("arrowdodge"))
                    STATUS.put(id, "Not implemented yet");
            }
        } catch (Throwable t) {
            if (!failedOnce) {
                failedOnce = true;
                NebulaClient.LOGGER.error("Nebula Combat runtime failed; disabling Combat modules", t);
            }
            stopAll(mc);
            if (disableAll()) NebulaConfig.save();
        }
    }

    private static void tickAutoTotem(Minecraft mc) {
        final String id = "auto_totem";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.gameMode == null || mc.screen != null) {
            STATUS.put(id, "Waiting for inventory access"); return;
        }
        if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
            STATUS.put(id, "Totem equipped"); return;
        }
        if (PvpModules.get("autototem_replace") == 0 && !mc.player.getOffhandItem().isEmpty()) {
            STATUS.put(id, "Offhand occupied"); return;
        }
        if (PvpUtil.cooling(id)) { STATUS.put(id, "Swap cooldown"); return; }
        if (!PvpUtil.claim()) { STATUS.put(id, "Waiting for action slot"); return; }
        if (PvpUtil.swapToOffhand(mc, PvpUtil.TOTEM)) {
            PvpUtil.cooldown(id, PvpModules.get("autototem_delay"));
            STATUS.put(id, "Totem equipped");
        } else STATUS.put(id, "No totem in inventory");
    }

    /** Straight-line trajectory warning only; it never moves the player or sends movement packets. */
    private static void tickArrowDodge(Minecraft mc) {
        final String id = "arrowdodge";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null) { STATUS.put(id, "Waiting for world"); return; }
        double radius = PvpModules.get("arrowdodge_radius");
        int horizon = PvpModules.get("arrowdodge_horizon");
        Vec3 playerPoint = mc.player.position().add(0.0, mc.player.getBbHeight() * 0.55, 0.0);
        boolean incoming = false;
        for (var entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof AbstractArrow arrow) || !arrow.isAlive() || arrow.getOwner() == mc.player) continue;
            Vec3 velocity = arrow.getDeltaMovement();
            double speedSquared = velocity.lengthSqr();
            if (speedSquared < 0.0001) continue;
            Vec3 relative = playerPoint.subtract(arrow.position());
            double t = relative.dot(velocity) / speedSquared;
            if (t < 0.0 || t > horizon) continue;
            Vec3 closest = arrow.position().add(velocity.scale(t));
            if (closest.distanceTo(playerPoint) <= radius) { incoming = true; break; }
        }
        if (incoming) {
            STATUS.put(id, "Incoming arrow");
            if (!PvpUtil.cooling("arrowdodge_alert")) {
                mc.player.displayClientMessage(Component.literal("Nebula: incoming arrow nearby"), true);
                PvpUtil.cooldown("arrowdodge_alert", 20);
            }
        } else STATUS.put(id, "Clear");
    }

    public static void stopAll(Minecraft mc) { PvpUtil.releaseAll(); }
    public static boolean disableAll() {
        boolean changed = false;
        NebulaConfig config = NebulaConfig.get();
        for (String id : PvpModules.ids()) {
            if (config.moduleStates.getOrDefault(id, false)) {
                config.moduleStates.put(id, false);
                changed = true;
            }
        }
        STATUS.clear();
        return changed;
    }
}