# Combat migration status

## Target
- Repository: Gofur12/nebula
- Work branch: combat-migration
- Minecraft: 1.21.11
- Fabric Loader: 0.18.1
- Fabric API: 0.141.5+1.21.11
- Java: 21

## Source inventory
All 28 filenames from combat-modules.zip are represented in the Nebula-native catalogue in PvpModules.java:
AnchorAura, AntiAnvil, AntiBed, ArrowDodge, AutoAnvil, AutoArmor, AutoCity, AutoEXP, AutoLog, AutoTotem, AutoTrap, AutoWeapon, AutoWeb, BedAura, BowAimbot, BowSpam, Burrow, Criticals, CrystalAura, Hitboxes, HoleFiller, KillAura, Offhand, Quiver, SelfAnvil, SelfTrap, SelfWeb, Surround.

## Implemented in this pass
- AutoTotem: uses Nebula config-backed options and inventory helper to move a totem into the offhand. It respects the offhand replacement toggle, cooldown, open-screen guard, one-action-per-tick arbitration, and existing policy gate.
- ArrowDodge: predicts a straight-line arrow trajectory and displays an incoming-arrow warning. It does not move the player, change velocity, rotate the view, or send movement packets.
- Nebula UI: Combat page exposes module toggles, option controls for implemented modules, server-policy status, and runtime status.

## Not yet implemented
The remaining 26 entries are visible in the catalogue but intentionally do not execute. They report Not implemented yet while enabled. This avoids presenting placeholder behavior as a working feature. Each remaining module needs an individual Nebula-native design, bounded settings, runtime implementation, and test.

## Safety and compatibility
- All modules are off by default.
- Runtime is called from NebulaAutomation only after NebulaPolicyGate allows the current world/server.
- No Meteor runtime, settings, event bus, or dependency was added.
- Combat automation that attacks other entities or attempts anti-cheat evasion is not part of this safe implementation scope.
- The local allowlist is a user-controlled convenience, not proof of server permission; server rules remain authoritative.

## Validation
- GitHub Actions build workflow is configured to run on push and pull request.
- Latest build result must be checked in Actions before calling the branch build-verified.