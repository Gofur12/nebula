package dev.nebula.client.runtime;

import dev.nebula.client.config.NebulaConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Nebula-native Combat catalogue and option store. Modules are OFF by default and only run
 * while NebulaPolicyGate permits the current world/server.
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

    public static final List<Opt> SHARED = List.of();

    /** All 28 source modules are visible in Nebula's PvP catalogue. */
    public static final List<Mod> MODULES = List.of(
        mod("AnchorAura", "Places and detonates respawn anchors; implementation pending."),
        mod("AntiAnvil", "Defensive anvil placement helper; implementation pending."),
        mod("AntiBed", "Defensive bed-explosion helper; implementation pending."),
        mod("ArrowDodge", "Predicts nearby arrow paths and warns; runtime implementation pending."),
        mod("AutoAnvil", "Places an anvil near a target; implementation pending."),
        mod("AutoArmor", "Equips the best available armor; implementation pending."),
        mod("AutoCity", "Mines a target's surrounding block; implementation pending."),
        mod("AutoEXP", "Uses experience bottles while a held item is damaged.",
            num("autoexp_threshold", "Repair threshold", 80, 1, 100, "%"),
            num("autoexp_delay", "Use delay", 8, 1, 40, " ticks")),
        mod("AutoLog", "Disconnect helper; intentionally not implemented."),
        mod("AutoTotem", "Moves a totem into the offhand when needed; runtime implementation pending."),
        mod("AutoTrap", "Places blocks around a target; implementation pending."),
        mod("AutoWeapon", "Selects a weapon for combat; implementation pending."),
        mod("AutoWeb", "Places cobwebs around a target; implementation pending."),
        mod("BedAura", "Bed-based combat; implementation pending."),
        mod("BowAimbot", "Assisted bow aiming; implementation pending."),
        mod("BowSpam", "Bow firing automation; implementation pending."),
        mod("Burrow", "Places a block at the player's position; implementation pending."),
        mod("Criticals", "Critical-hit helper; implementation pending."),
        mod("CrystalAura", "End-crystal combat; implementation pending."),
        mod("Hitboxes", "Entity hitbox visualization; implementation pending."),
        mod("HoleFiller", "Fills nearby holes; implementation pending."),
        mod("KillAura", "Automated melee targeting; implementation pending."),
        mod("Offhand", "Keeps a selected item in the offhand.",
            pick("offhand_item", "Preferred offhand item", 0, "Totem", "End Crystal", "Golden Apple", "Shield", "Obsidian", "Cobweb"),
            num("offhand_delay", "Swap delay", 5, 1, 40, " ticks")),
        mod("Quiver", "Bow-effect preparation helper; implementation pending."),
        mod("SelfAnvil", "Places an anvil above the player; implementation pending."),
        mod("SelfTrap", "Places a small obsidian shell above the player.",
            num("selftrap_delay", "Place delay", 4, 1, 40, " ticks")),
        mod("SelfWeb", "Places cobwebs around the player; implementation pending."),
        mod("Surround", "Places obsidian around the player's feet.",
            num("surround_delay", "Place delay", 2, 1, 40, " ticks"),
            flag("surround_double", "Double height", false))
    );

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

    public static boolean flag(String key) {
        return get(key) != 0;
    }
}
