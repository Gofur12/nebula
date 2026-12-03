package dev.nebula.client.runtime;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PvP module runtime. Ticked from {@link NebulaAutomation} only after {@link NebulaPolicyGate} allowed the
 * current world/server, so every module here is inside the same safe-mode rules as Auto, Trigger Bot and Macro:
 * off by default, stopped on world/server change, stopped by the Panic key. No module hides, spoofs or randomises.
 */
public final class NebulaPvp {
    private static final Map<String, String> STATUS = new ConcurrentHashMap<>();
    private static boolean failedOnce;

    private NebulaPvp() {}

    public static void initialize() {
        // Nothing to register: modules are driven by NebulaAutomation's tick (after the gate check).
    }

    public static String status(String id) {
        return STATUS.getOrDefault(id, "Off");
    }

    static void status(String id, String text) {
        STATUS.put(id, text);
    }

    public static void tick(Minecraft mc) {
        PvpUtil.beginTick();
        try {
            // Module ticks go here. Order = priority for the one-action-per-tick claim (hotbar slot / view / item use).
        } catch (Throwable t) {
            if (!failedOnce) {
                failedOnce = true;
                NebulaClient.LOGGER.error("Nebula PvP failed; disabling PvP modules", t);
            }
            stopAll(mc);
            if (disableAll()) NebulaConfig.save();
        }
    }

    /** Stops every running sequence and releases held keys. Modules keep their on/off flag. */
    public static void stopAll(Minecraft mc) {
        PvpUtil.releaseAll();
    }

    /** Switches every PvP module off in the config. @return true when something changed (caller saves). */
    public static boolean disableAll() {
        boolean changed = false;
        NebulaConfig cfg = NebulaConfig.get();
        for (String id : PvpModules.ids()) {
            if (cfg.moduleStates.getOrDefault(id, false)) {
                cfg.moduleStates.put(id, false);
                changed = true;
            }
        }
        STATUS.clear();
        return changed;
    }

}
