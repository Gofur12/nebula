package dev.nebula.client.runtime;

import dev.nebula.client.config.NebulaConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Catalogue and option store for the PvP page. Every module is OFF by default and only runs while
 * {@link NebulaPolicyGate} allows it (singleplayer, own LAN, or a server the user approved).
 * Option values live in {@code NebulaConfig.pvpOptions} (so profiles carry them); defaults are not stored.
 */
public final class PvpModules {
    public record Opt(String key, String label, int def, int min, int max, String suffix, String[] choices) {}
    public record Mod(String id, String name, String detail, List<Opt> opts) {}

    private PvpModules() {}

    private static Opt num(String key, String label, int def, int min, int max, String suffix) {
        return new Opt(key, label, def, min, max, suffix, null);
    }

    private static Opt flag(String key, String label, boolean def) {
        return new Opt(key, label, def ? 1 : 0, 0, 1, "", null);
    }

    private static Opt pick(String key, String label, int def, String... choices) {
        return new Opt(key, label, def, 0, choices.length - 1, "", choices);
    }

    private static Mod mod(String name, String detail, Opt... opts) {
        String id = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
        return new Mod(id, name, detail, List.of(opts));
    }

    /** Timing shared by the placing and clicking modules (empty until new modules need it). */
    public static final List<Opt> SHARED = List.of();

    /** Catalogue shown on the PvP page. Add new modules here with mod(name, detail, options...). */
    public static final List<Mod> MODULES = List.of();

    private static final Map<String, Opt> OPTS = new HashMap<>();
    static {
        for (Opt o : SHARED) OPTS.put(o.key(), o);
        for (Mod m : MODULES) for (Opt o : m.opts()) OPTS.put(o.key(), o);
    }

    public static List<String> ids() {
        List<String> ids = new ArrayList<>();
        for (Mod m : MODULES) ids.add(m.id());
        return ids;
    }

    public static int get(String key) {
        Opt o = OPTS.get(key);
        if (o == null) return 0;
        Integer v = NebulaConfig.get().pvpOptions.get(key);
        return v == null ? o.def() : Math.max(o.min(), Math.min(o.max(), v));
    }

    public static void set(String key, int value) {
        Opt o = OPTS.get(key);
        if (o == null) return;
        NebulaConfig.get().pvpOptions.put(key, Math.max(o.min(), Math.min(o.max(), value)));
    }
}
