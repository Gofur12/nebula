package dev.nebula.client.runtime;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

import java.util.Locale;

/**
 * Client automation policy gate. Enables modules while the player is in a loaded world;
 * remote servers remain authoritative and may reject or correct client interactions.
 * Nothing here hides or disguises automation or grants server-side permissions.
 */
public final class NebulaPolicyGate {
    public record Status(boolean allowed, String text) {}

    private static final Status OFFLINE = new Status(false, "Disabled: not in a world");
    private static volatile Status current = OFFLINE;
    private static Object lastLevel;
    private static ServerData lastServer;

    private NebulaPolicyGate() {}

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(NebulaPolicyGate::tick);
    }

    /** Latest status, recomputed once per client tick. Safe to call from UI code. */
    public static Status status() {
        return current;
    }

    public static boolean allowed() {
        return current.allowed();
    }

    /** Address of the multiplayer server currently detected by the client, or empty. */
    public static String currentAddress() {
        ServerData server = Minecraft.getInstance().getCurrentServer();
        return server == null || server.ip == null ? "" : normalize(server.ip);
    }

    /** Legacy allowlist lookup for UI/config compatibility; it does not control runtime access. */
    public static boolean currentServerApproved() {
        String address = currentAddress();
        return !address.isEmpty() && isAllowlisted(address);
    }

    /** Add the automatically detected server to the legacy allowlist; runtime access does not depend on it. */
    public static boolean approveCurrentServer() {
        String address = currentAddress();
        return !address.isEmpty() && addToAllowlist(address);
    }

    private static void tick(Minecraft mc) {
        Object level = mc.level;
        ServerData server = mc.getCurrentServer();
        if (level != lastLevel || server != lastServer) {
            // World or server changed: every bot and macro stops, whatever the new status is.
            lastLevel = level;
            lastServer = server;
            NebulaAutomation.stopAllAndDisable(mc);
        }
        current = compute(mc);
    }

    private static Status compute(Minecraft mc) {
        if (mc.player == null || mc.level == null) return OFFLINE;
        if (mc.hasSingleplayerServer()) {
            return new Status(true, "Active here: singleplayer / own LAN world");
        }
        ServerData server = mc.getCurrentServer();
        // A loaded remote level is sufficient to identify an active multiplayer
        // session. Some connection paths (notably relayed/hosted sessions) do not
        // expose a ServerData address, but that must not disable client features.
        // Address lookup is informational only; it is not an execution prerequisite.
        if (server == null || server.ip == null || server.ip.isBlank()) {
            return new Status(true, "Active on multiplayer · server-side validation still applies");
        }
        // Client-side features retain their original mechanics and use the normal
        // game interaction path. The remote server remains authoritative.
        return new Status(true, "Active on multiplayer: " + normalize(server.ip)
                + " · server rules and server-side validation still apply");
    }

    public static boolean isAllowlisted(String address) {
        String full = normalize(address);
        String host = hostOf(full);
        for (String entry : NebulaConfig.get().serverAllowlist) {
            String e = normalize(entry);
            if (e.isEmpty()) continue;
            if (e.equals(full)) return true;
            // An entry without a port covers every port of that host.
            if (!e.contains(":") && e.equals(host)) return true;
        }
        return false;
    }

    /** @return true if the address was added (false when empty or already present). */
    public static boolean addToAllowlist(String address) {
        String n = normalize(address);
        if (n.isEmpty() || n.length() > 80) return false;
        var list = NebulaConfig.get().serverAllowlist;
        for (String e : list) if (normalize(e).equals(n)) return false;
        list.add(n);
        NebulaConfig.save();
        return true;
    }

    public static void removeFromAllowlist(String address) {
        NebulaConfig.get().serverAllowlist.removeIf(e -> normalize(e).equals(normalize(address)));
        NebulaConfig.save();
    }

    private static String normalize(String s) {
        if (s == null) return "";
        String n = s.trim().toLowerCase(Locale.ROOT);
        while (n.endsWith(".")) n = n.substring(0, n.length() - 1);
        return n;
    }

    private static String hostOf(String normalized) {
        if (normalized.startsWith("[")) {
            int end = normalized.indexOf(']');
            if (end > 0) return normalized.substring(0, end + 1);
        }
        int colon = normalized.lastIndexOf(':');
        // Strip a port only for an unambiguous hostname/IPv4 address.
        if (colon > 0 && normalized.indexOf(':') == colon) return normalized.substring(0, colon);
        return normalized;
    }

    static void log(String msg) {
        NebulaClient.LOGGER.info(msg);
    }
}
