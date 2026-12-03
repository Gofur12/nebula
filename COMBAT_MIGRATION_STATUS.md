# Combat migration status

## Target
- Repository: Gofur12/nebula
- Work branch: combat-migration-next
- Minecraft: 1.21.11
- Fabric Loader: 0.18.1
- Fabric API: 0.141.5+1.21.11
- Java: 21

## Source inventory
All 28 filenames from combat-modules.zip are represented in the Nebula-native catalogue in PvpModules.java:
AnchorAura, AntiAnvil, AntiBed, ArrowDodge, AutoAnvil, AutoArmor, AutoCity, AutoEXP, AutoLog, AutoTotem, AutoTrap, AutoWeapon, AutoWeb, BedAura, BowAimbot, BowSpam, Burrow, Criticals, CrystalAura, Hitboxes, HoleFiller, KillAura, Offhand, Quiver, SelfAnvil, SelfTrap, SelfWeb, Surround.

## Implemented runtime
- CrystalAura: checks for an End Crystal in inventory and a valid nearby living target within a configurable range, then reminds the player to verify placement rules and act manually. It never places or detonates crystals.
- KillAura: manual melee readiness assist that requires a sword or axe held and a valid living target already under the vanilla crosshair within a configurable range. It only displays status/reminders; it never swings, attacks, or rotates the view.\n- BowSpam: checks that a bow or crossbow, arrows, and a valid target under the crosshair are available within a configurable range; firing remains manual.
- BowAimbot: confirms a valid living target already under the crosshair while a bow or crossbow is held, within a configurable range; it never rotates the view or fires.
- Hitboxes: gives a reminder to use Minecraft's vanilla F3+B toggle; it does not call unsupported renderer APIs.
- BedAura: scans a configurable radius around the player for bed blocks and displays a warning; it does not mine, place, or interact with beds.
- AnchorAura: checks for a valid nearby living target and both a Respawn Anchor and Glowstone in inventory, then reminds the player to verify dimension rules and use them manually. It never places, charges, or detonates an anchor.
- AutoTotem: moves a totem into the offhand with a replace-offhand option, cooldown, inventory-screen guard, and one-action-per-tick arbitration.
- ArrowDodge: predicts straight-line arrow paths and displays a warning. It never moves the player, changes velocity, rotates the view, or sends movement packets.
- AutoArmor: compares material tiers and remaining durability, then equips one better armor piece at a time using ordinary inventory clicks. It supports a cooldown, anti-break filter, and keep-elytra option. This is a material-tier heuristic, not a full enchantment/attribute optimizer.
- AutoWeapon: while the vanilla crosshair is on a valid living target, selects a sword or axe from the hotbar based on material tier, durability, preferred weapon, and threshold. It does not aim or attack.
- Offhand: keeps a selected End Crystal, Totem, Shield, or Enchanted Golden Apple in the offhand. AutoTotem takes priority when enabled; item selection and swap delay are configurable.
- AntiAnvil: detects nearby falling-anvil entities and displays a throttled warning. It does not move the player or alter the falling block.
- AntiBed: scans a configurable radius for bed blocks and displays a throttled warning. It does not mine or interact with beds.
- AutoLog: monitors health against a configurable threshold and displays a throttled low-health warning. It does not disconnect automatically.
- AutoEXP: checks equipped damageable gear and inventory for XP bottles, then warns when equipment durability falls below a configurable percentage. It does not consume XP bottles or modify equipment.
- AutoTrap: manual assist that warns when a valid living entity under the vanilla crosshair is within a configurable range. It never places blocks or interacts with the target.
- Quiver: checks whether a bow or crossbow is held and whether any arrow item (including tipped and spectral arrows) is present in the inventory. It warns if ammunition is missing; it does not select, swap, or fire arrows.
- AutoWeb: manual assist that checks for cobwebs and warns when a valid living entity under the crosshair is within a configurable range. It never places blocks or interacts with the target.
- AutoAnvil: manual assist that checks for anvil variants and warns when a valid living entity under the crosshair is within a configurable range. It never places blocks or interacts with the target.
- AutoCity: manual mining assist that recognizes obsidian, crying obsidian, or ender chest under the crosshair when a hotbar pickaxe is available. It never mines or changes block state.
- SelfTrap: defensive reminder that checks for a nearby valid threat and building blocks, then asks the player to build manually. It never places blocks or changes movement.
- SelfWeb: defensive reminder that checks for a nearby valid threat and cobwebs, then asks the player to place cobwebs manually. It never places blocks or changes movement.
- SelfAnvil: checks for a nearby valid threat, an anvil variant in inventory, and clear space above the player, then asks the player to place the anvil manually. It never places blocks or changes movement.
- Surround: checks for a nearby valid threat, exposed horizontal sides around the player's feet, and building blocks in inventory; it reports exposed sides and asks the player to build manually. It never places blocks or changes movement.
- HoleFiller: scans a configurable horizontal radius for air cells with a solid floor and at least three non-air horizontal neighbors, then warns when placeable blocks are available. This is a conservative hole-like opening heuristic; it never places blocks.
- Burrow: checks whether placeable blocks are available and the player's feet/head cells are clear, then reminds the player to perform the action manually. It never places blocks or changes player position.
- Criticals: manual timing reminder that warns when the player is falling with a valid living target under the crosshair. It never attacks or changes player movement.
- Nebula UI: module toggles, settings, and runtime status are integrated into the Combat page.

## Not yet implemented
All 28 source entries now have a Nebula-native runtime or explicitly scoped manual/warning-only implementation. KillAura is a manual melee readiness reminder, not automatic combat. These reduced implementations should not be described as feature-equivalent to the original modules.

## Safety and compatibility
- All modules are off by default.
- Runtime is called from NebulaAutomation only after NebulaPolicyGate allows the current world/server.
- No Meteor runtime, settings, event bus, or dependency was added.
- No anti-cheat bypass, packet spoofing, concealment, randomization, automated aiming, or automatic attacks are included in this safe implementation scope.
- The local allowlist is a user-controlled convenience, not proof of server permission; server rules remain authoritative.

## Validation
- GitHub Actions Build Nebula Client workflow runs on push and pull request.
- Do not call the migration build-verified until the current CI job completes successfully.