package dev.nebula.client.runtime;

import dev.nebula.client.config.NebulaConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Nebula-native catalogue and option storage for the 30 migrated Combat modules. */
public final class PvpModules {
    public record Opt(String key, String label, int def, int min, int max, String suffix, String[] choices, boolean toggle) {
        public Opt(String key, String label, int def, int min, int max, String suffix, String[] choices) {
            this(key, label, def, min, max, suffix, choices, false);
        }
    }
    public record Mod(String id, String name, String detail, List<Opt> opts) {}
    private PvpModules() {}

    private static Opt num(String key, String label, int def, int min, int max, String suffix) {
        return new Opt(key, label, def, min, max, suffix, null);
    }
    private static Opt flag(String key, String label, boolean def) {
        return new Opt(key, label, def ? 1 : 0, 0, 1, "", null, true);
    }
    private static Mod mod(String name, String detail, Opt... opts) {
        // Explicit IDs match the keys consumed by NebulaPvp and NebulaPacketRuntime.
        String id = switch (name) {
            case "AntiAnvil" -> "anti_anvil";
            case "AntiBed" -> "anti_bed";
            case "ArrowDodge" -> "arrowdodge";
            case "AutoAnvil" -> "auto_anvil";
            case "AutoArmor" -> "auto_armor";
            case "AutoCity" -> "auto_city";
            case "AutoEXP" -> "autoexp";
            case "AutoLog" -> "autolog";
            case "AutoTotem" -> "auto_totem";
            case "AutoTrap" -> "auto_trap";
            case "AutoWeapon" -> "auto_weapon";
            case "AutoWeb" -> "auto_web";
            case "BedAura" -> "bed_aura";
            case "BowAimbot" -> "bowaimbot";
            case "AimAssist" -> "aimassist";
            case "BowSpam" -> "bowspam";
            case "Burrow" -> "burrow";
            case "Anti Hunger" -> "anti_hunger";
            case "Server Spoof" -> "server_spoof";
            case "Entity Control" -> "entity_control";
            case "Criticals" -> "criticals";
            case "Hitboxes" -> "hitboxes";
            case "HoleFiller" -> "hole_filler";
            case "KillAura" -> "kill_aura";
            case "Offhand" -> "offhand";
            case "Quiver" -> "quiver";
            case "SelfAnvil" -> "self_anvil";
            case "SelfTrap" -> "self_trap";
            case "SelfWeb" -> "self_web";
            case "Surround" -> "surround";
            default -> name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
        };
        return new Mod(id, name, detail, List.of(opts));
    }

    public static final List<Opt> SHARED = List.of();
    /** Complete inventory, kept in the same order as combat-modules.zip. */
    public static final List<Mod> MODULES = List.of(
        mod("AntiAnvil", "Places obsidian below an anvil positioned above the player.",
            num("antianvil_radius", "Vertical scan range", 6, 2, 12, " blocks")),
        mod("AntiBed", "Places string at selected player-height positions and breaks a bed directly above the player.",
            flag("antibed_top", "Place string above head", false),
            flag("antibed_middle", "Place string in upper hitbox", true),
            flag("antibed_bottom", "Place string at feet", false),
            flag("antibed_only_hole", "Only activate while in a hole", true)),
        mod("ArrowDodge", "Predicts incoming projectiles and dodges with ordinary movement velocity.",
            num("arrowdodge_radius", "Distance check", 2, 1, 5, " blocks"),
            num("arrowdodge_horizon", "Prediction horizon", 12, 2, 30, " ticks"),
            num("arrowdodge_speed", "Dodge speed", 10, 1, 50, " x0.1"),
            flag("arrowdodge_ground_check", "Require solid ground", true),
            flag("arrowdodge_all_projectiles", "Dodge all projectiles", false),
            flag("arrowdodge_ignore_own", "Ignore own projectiles", true)),
        mod("AutoAnvil", "Targets a nearby player and places anvils above them, with optional pressure-plate/button setup.",
            num("autoanvil_radius", "Target range", 4, 1, 8, " blocks"),
            num("autoanvil_priority", "Target priority (0 lowest health, 1 closest)", 0, 0, 1, ""),
            num("autoanvil_height", "Placement height", 2, 2, 5, " blocks"),
            num("autoanvil_delay", "Placement delay", 10, 0, 50, " ticks"),
            flag("autoanvil_place_button", "Place pressure plate/button at feet", true),
            flag("autoanvil_multi", "Place multiple anvils", true),
            flag("autoanvil_toggle_break", "Disable when target has no helmet", false)),
        mod("AutoArmor", "Equips better armor from inventory using vanilla inventory clicks.",
            num("autoarmor_delay", "Equip delay", 1, 0, 20, " ticks"),
            flag("autoarmor_anti_break", "Skip armor near breaking", false),
            flag("autoarmor_ignore_elytra", "Keep equipped elytra", true),
            flag("autoarmor_avoid_bad_enchants", "Avoid Binding Curse and Frost Walker", true),
            num("autoarmor_preferred_protection", "Preferred protection (0 Protection, 1 Blast, 2 Fire, 3 Projectile)", 0, 0, 3, ""),
            flag("autoarmor_blast_leggings", "Prefer Blast Protection on leggings", true)),
        mod("AutoCity", "Finds obsidian, crying obsidian, or ender chests beside a nearby player and mines with a diamond or netherite pickaxe.",
            num("auto_city_target_range", "Target range", 55, 0, 70, " blocks x10"),
            num("auto_city_break_range", "Block break range", 45, 0, 60, " blocks x10"),
            flag("auto_city_support", "Place obsidian support below the city block", true),
            num("auto_city_place_range", "Support placement range", 45, 0, 60, " blocks x10")),
        mod("AutoEXP", "Uses XP bottles to repair equipped Mending armor and hand items, with inventory replenishment and ground checks.",
            num("autoexp_mode", "Repair mode (0 both, 1 armor, 2 hands)", 0, 0, 2, ""),
            flag("autoexp_replenish", "Move XP bottles from inventory to hotbar", true),
            flag("autoexp_only_ground", "Only throw XP bottles while grounded", false),
            num("autoexp_slot", "XP bottle hotbar slot", 6, 1, 9, ""),
            num("autoexp_min_threshold", "Start repairing below durability", 30, 1, 100, " percent"),
            num("autoexp_max_threshold", "Stop repairing above durability", 80, 1, 100, " percent")),
        mod("AutoLog", "Disconnects through the normal client connection when health reaches the configured limit.",
            num("autolog_health", "Low-health disconnect threshold (0 disables)", 6, 0, 19, " health points"),
            flag("autolog_disconnect", "Disconnect automatically instead of warning", true),
            flag("autolog_toggle_off", "Disable AutoLog after disconnect", true),
            flag("autolog_smart_toggle", "Re-enable AutoLog after reconnect and health recovery", false),
            flag("autolog_predict_damage", "Predict imminent projectile and fall damage", true),
            flag("autolog_only_trusted", "Disconnect when a non-friend player appears", false),
            flag("autolog_instant_death", "Disconnect when a nearby player's base attack damage exceeds your health", false),
            num("autolog_entity_range", "Explosive entity detection range", 5, 1, 16, " blocks"),
            new Opt("autolog_entity_type", "Entity types (0 crystals, 1 TNT, 2 both)", 0, 0, 2, "", new String[]{"End crystals", "Primed TNT", "Both"}),
            flag("autolog_use_total_count", "Use combined count threshold", true),
            num("autolog_total_entity_threshold", "Combined entity count trigger", 10, 1, 64, " entities"),
            num("autolog_individual_entity_threshold", "Per-type entity count trigger", 2, 1, 64, " entities"),
            num("autolog_totem_pops", "Totem pops before trigger (0 disables)", 0, 0, 20, " pops")),
        mod("AutoTotem", "Smart mode equips a totem at low health, during elytra flight, or when a fall could be lethal; strict mode always equips one.",
            num("autototem_mode", "Mode (0 smart, 1 strict)", 0, 0, 1, ""),
            num("autototem_health", "Smart health threshold", 10, 0, 36, " health"),
            flag("autototem_elytra", "Equip while flying with elytra", true),
            flag("autototem_fall", "Equip when a fall could be lethal", true),
            flag("autototem_explosion", "Equip when nearby explosives could be lethal", true),
            flag("autototem_replace", "Replace a non-empty offhand", true),
            num("autototem_delay", "Swap cooldown", 0, 0, 40, " ticks")),
        mod("AutoTrap", "Builds the selected enclosure around a target using obsidian or crying obsidian.",
            num("autotrap_radius", "Target range", 3, 1, 10, " blocks"),
            num("autotrap_place_range", "Placement range", 4, 0, 6, " blocks"),
            num("autotrap_walls_range", "Through-walls placement range", 4, 0, 6, " blocks"),
            num("autotrap_priority", "Target priority (0 lowest health, 1 nearest)", 0, 0, 1, ""),
            num("autotrap_delay", "Placement delay", 1, 0, 20, " ticks"),
            num("autotrap_blocks_per_tick", "Blocks per tick", 1, 1, 4, " blocks"),
            num("autotrap_top", "Top pattern (0 full, 1 roof, 2 sides, 3 none)", 0, 0, 3, ""),
            num("autotrap_bottom", "Bottom pattern (0 platform, 1 full, 2 single, 3 none)", 0, 0, 3, ""),
            flag("autotrap_self_toggle", "Disable after the enclosure is complete", true)),
        mod("AutoWeapon", "Selects the preferred hotbar sword or axe immediately before the player attacks a living target.",
            num("autoweapon_preferred", "Preferred weapon (0 sword, 1 axe)", 0, 0, 1, ""),
            num("autoweapon_threshold", "Damage-score preference threshold", 4, 0, 12, " points"),
            flag("autoweapon_anti_break", "Skip weapons near breaking", true)),
        mod("AutoWeb", "Predicts a nearby player's movement and places cobwebs at their predicted position.",
            num("autoweb_radius", "Target range", 10, 2, 30, " blocks"),
            flag("autoweb_predict", "Predict target movement", true),
            num("autoweb_ticks", "Prediction ticks", 10, 1, 30, " ticks"),
            flag("autoweb_double", "Place second web at upper hitbox", false)),
        mod("BedAura", "Bed awareness: scans a configurable radius for bed blocks and warns the player; never mines or interacts with beds.",
            num("bedaura_radius", "Detection radius", 6, 2, 12, " blocks")),
        mod("BowAimbot", "Visible-rotation bow aim assist: leads selected hostile mobs and/or players while the user holds a bow or crossbow and right-clicks; does not fire automatically.",
            num("bowaimbot_radius", "Target range", 24, 4, 64, " blocks"),
            flag("bowaimbot_players", "Target players", true),
            flag("bowaimbot_hostiles", "Target hostile mobs", true)),
        mod("AimAssist", "Smooth visible aim assistance for close-range melee while holding a sword or axe and attacking.",
            num("aimassist_radius", "Target range", 4, 2, 8, " blocks"),
            num("aimassist_strength", "Aim strength", 35, 5, 100, " percent"),
            num("aimassist_fov", "Aim field of view", 100, 10, 180, " degrees"),
            flag("aimassist_players", "Target players", true),
            flag("aimassist_hostiles", "Target hostile mobs", false)),
        mod("BowSpam", "Automatically charges and releases a held bow and fires loaded held crossbows using normal vanilla item interactions.",
            num("bowspam_charge", "Bow charge", 5, 4, 20, " ticks"),
            flag("bowspam_only_right_click", "Only activate while holding right-click", false),
            flag("bowspam_crossbows", "Fire loaded crossbows", true),
            num("bowspam_crossbow_delay", "Crossbow delay", 10, 0, 20, " ticks")),
        mod("Burrow", "Manual burrow preparation: checks for placeable blocks and clear player space; never places blocks."),
        mod("Anti Hunger", "Reduces hunger use by adjusting sprint and grounded movement packets.",
            flag("anti_hunger_sprint", "Suppress sprint start packets", true),
            flag("anti_hunger_on_ground", "Adjust grounded movement flag", true)),
        
        mod("Server Spoof", "Configurable client brand, plugin-channel filtering and server resource-pack handling.",
            flag("server_spoof_brand", "Spoof client brand", true),
            num("server_spoof_brand_preset", "Brand preset (0 vanilla, 1 fabric, 2 lunar, 3 vanilla)", 0, 0, 3, ""),
            flag("server_spoof_block_channels", "Block Fabric registration channels", true),
            flag("server_spoof_resource_pack", "Automatically accept and apply server resource packs", false)),
        mod("Entity Control", "Control supported rideable entities with configurable horizontal speed and flight.",
            flag("entitycontrol_speed", "Enable horizontal speed", false),
            num("entitycontrol_horizontal_speed", "Horizontal speed", 10, 0, 50, " blocks/s x1"),
            flag("entitycontrol_only_ground", "Speed only while grounded", false),
            flag("entitycontrol_in_water", "Allow speed in water", true),
            flag("entitycontrol_flight", "Enable vehicle flight", false),
            num("entitycontrol_vertical_speed", "Vertical speed", 6, 0, 20, " blocks/s"),
            num("entitycontrol_fall_speed", "Fall speed", 0, 0, 20, " blocks/s"),
            flag("entitycontrol_lock_yaw", "Lock vehicle yaw to player", true),
            flag("entitycontrol_anti_kick", "Vehicle anti-kick packet handling", true),
            num("entitycontrol_delay", "Anti-kick delay", 40, 1, 80, " ticks"),
            flag("entitycontrol_cancel_server_packets", "Cancel server vehicle correction packets", false)),
        mod("Criticals", "Critical attack modes with vanilla jump timing and configurable packet patterns.",
            num("criticals_mode", "Mode (0 off, 1 packet, 2 updated NCP, 3 old NCP, 4 vanilla jump)", 4, 0, 4, ""),
            flag("criticals_mace", "Always perform mace smash packet sequence", true),
            num("criticals_extra_height", "Additional mace height", 0, 0, 100, " x0.01 blocks")),
        mod("Hitboxes", "Expands local entity pick radii for selected entity classes; this is client-side targeting only and does not change server hitboxes.",
            num("hitboxes_expand", "Hitbox expansion", 50, 0, 300, " x0.01 blocks"),
            flag("hitboxes_players", "Target players", true),
            flag("hitboxes_hostiles", "Target hostile mobs", false),
            flag("hitboxes_passives", "Target passive / other living mobs", false),
            flag("hitboxes_ignore_friends", "Ignore friends", true),
            flag("hitboxes_only_weapon", "Only while holding a selected weapon", false),
            flag("hitboxes_sword", "Sword", true),
            flag("hitboxes_axe", "Axe", true),
            flag("hitboxes_pickaxe", "Pickaxe", true),
            flag("hitboxes_shovel", "Shovel", true),
            flag("hitboxes_hoe", "Hoe", true),
            flag("hitboxes_mace", "Mace", true),
            flag("hitboxes_spear", "Spear", true),
            flag("hitboxes_trident", "Trident", true)),
        mod("HoleFiller", "Fills valid single and double holes using configured hotbar blocks, with smart target checks.",
            num("holefiller_radius", "Search radius", 5, 0, 6, " blocks"),
            num("holefiller_place_range", "Placement range", 4, 0, 6, " blocks"),
            num("holefiller_walls_range", "Through-walls range", 4, 0, 6, " blocks"),
            flag("holefiller_doubles", "Fill double holes", true),
            num("holefiller_delay", "Placement delay", 1, 0, 20, " ticks"),
            num("holefiller_blocks_per_tick", "Blocks per tick", 3, 1, 8, " blocks"),
            flag("holefiller_smart", "Only fill holes near valid targets", true),
            flag("holefiller_force_fill", "Force-fill regardless of target checks", false),
            flag("holefiller_predict", "Predict target movement", true),
            num("holefiller_ticks", "Movement prediction", 10, 1, 30, " ticks"),
            flag("holefiller_ignore_safe", "Ignore players in safe holes", true),
            flag("holefiller_only_moving", "Only target moving players", true),
            num("holefiller_target_range", "Target range", 7, 1, 12, " blocks"),
            num("holefiller_feet_range", "Target feet range from hole", 2, 0, 4, " blocks")),
        mod("KillAura", "Automatically attacks the manually targeted valid living entity through the normal vanilla melee path while holding a sword or axe.",
            num("killaura_radius", "Target warning range", 4, 2, 6, " blocks")),
        mod("Offhand", "Keeps a selected item in the offhand; AutoTotem takes priority when enabled.",
            num("offhand_item", "Preferred item (0 crystal, 1 totem, 2 shield, 3 enchanted golden apple)", 0, 0, 3, ""),
            num("offhand_delay", "Swap delay", 5, 1, 40, " ticks")),
        mod("Quiver", "Warns when a bow or crossbow is held but no arrows are available; does not select or fire ammunition."),
        mod("SelfAnvil", "Automatically places an anvil two blocks above the player and disables after placement."),
        mod("SelfTrap", "Builds the configured protective blocks around your own position.",
            num("selftrap_top", "Top mode (0 anti-face-place, 1 full, 2 roof, 3 none)", 2, 0, 3, ""),
            num("selftrap_bottom", "Bottom mode (0 single, 1 none)", 1, 0, 1, ""),
            num("selftrap_delay", "Placement delay", 1, 0, 20, " ticks"),
            flag("selftrap_turn_off", "Disable after placement is complete", true)),
        mod("SelfWeb", "Places cobwebs at the player's feet, optionally waiting for a nearby target.",
            num("selfweb_radius", "Smart-mode target range", 3, 1, 7, " blocks"),
            flag("selfweb_smart", "Only activate near a player", false),
            flag("selfweb_double", "Place web in upper hitbox", false),
            flag("selfweb_toggle", "Disable after placement", true)),
        mod("Surround", "Builds a protective block ring around the player using ordinary block placement.",
            num("surround_delay", "Placement delay", 0, 0, 20, " ticks"),
            num("surround_blocks_per_tick", "Blocks per tick", 1, 1, 8, " blocks"),
            flag("surround_double_height", "Build a second layer", false),
            flag("surround_only_ground", "Place only while grounded", true),
            flag("surround_air_place", "Allow unsupported air placement", true),
            flag("surround_toggle_y", "Disable when player Y level changes", true),
            flag("surround_toggle_complete", "Disable when surround is complete", false))
    );

    private static final Map<String, Opt> OPTS = new HashMap<>();
    static {
        for (Opt option : SHARED) OPTS.put(option.key(), option);
        for (Mod module : MODULES) for (Opt option : module.opts()) OPTS.put(option.key(), option);
    }
    public static List<String> ids() {
        List<String> ids = new ArrayList<>();
        for (Mod module : MODULES) ids.add(module.id());
        return ids;
    }
    public static int get(String key) {
        Opt option = OPTS.get(key);
        if (option == null) return 0;
        Integer value = NebulaConfig.get().pvpOptions.get(key);
        return value == null ? option.def() : Math.max(option.min(), Math.min(option.max(), value));
    }
    public static void set(String key, int value) {
        Opt option = OPTS.get(key);
        if (option != null) NebulaConfig.get().pvpOptions.put(key,
                Math.max(option.min(), Math.min(option.max(), value)));
    }
}