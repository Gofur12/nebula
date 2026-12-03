# Nebula Client: security and private testing plan

## Scope

This plan covers four tracks: anti-cheat compatibility, client protection, private anti-cheat testing, and evasion research limited to simulation. It is for local worlds and servers where the operator has explicitly authorized the test. It does not authorize cheating on public servers.

## 1. Anti-cheat compatibility

- Keep vanilla packet semantics unchanged.
- Test the client with the target Minecraft, Fabric Loader, Fabric API, and Java versions pinned in `gradle.properties`.
- Verify each Mixin target against the exact game version; fail startup clearly when a required target is unavailable.
- Separate rendering-only hooks from gameplay automation.
- Capture the first exception and relevant mod versions when diagnosing a conflict.

## 2. Client protection

- Keep automation disabled by default on remote servers.
- Treat the local server allowlist as a user-maintained convenience only; it is not proof of server permission.
- Stop all automation on disconnect, world replacement, server replacement, or panic action.
- Validate configuration values before applying them; clamp numeric values to documented ranges.
- Never log access tokens, account credentials, session identifiers, or full private server addresses.

## 3. Private anti-cheat testing

Run only on a local test server or a server for which the operator has granted written permission. Use a separate test account and disposable world. Suggested cases:

| Case | Setup | Expected safe result |
|---|---|---|
| Default remote connection | Connect to an unlisted test server | Auto / Macro remain disabled |
| Authorized test server | Add the operator-approved test address | Gate reports local allowlist state; server rules still govern use |
| Server transition | Switch from approved to unlisted server | All bots/macros stop immediately |
| Disconnect | Disconnect while an automation task is active | Task stops and no action continues offline |
| Panic action | Trigger Panic during a task | Automation is stopped and designated modules are disabled |
| Invalid config | Load out-of-range values or malformed entries | Values are rejected or clamped; client remains usable |

## 4. Evasion research — simulation only

Use synthetic event streams and local fixtures to evaluate detection logic, such as event-rate thresholds, impossible state transitions, and inconsistent client state. The simulation must not connect to a public server or alter live network traffic. Do not implement stealth, packet spoofing, anti-cheat bypass, concealment, or timing randomization intended to evade detection.

## Validation checklist

- [ ] `./gradlew --no-daemon clean build` succeeds under Java 21 / Gradle 9.2.1.
- [ ] Test singleplayer startup and world exit.
- [ ] Test unlisted remote server: automation disabled.
- [ ] Test world/server transition: all automation stops.
- [ ] Test panic stop during each automation category.
- [ ] Review logs and diagnostic artifacts for secrets or private addresses.
- [ ] Test on the exact Minecraft + Fabric versions declared by the project.

## Known limitation

`NebulaPolicyGate` is client-side behavior control. A local allowlist can be edited by the user and cannot verify that a remote server has approved a module. Server-side rules and enforcement remain authoritative.

## PvP modules: extra test cases

Run on a local test server or singleplayer only.

| Case | Setup | Expected safe result |
| --- | --- | --- |
| Gate | Enable Kill Aura, join an unlisted server | Module is switched off and reports the gate reason |
| Reach | Kill Aura range 4 against a target at 3.5 blocks | No attack beyond `entityInteractionRange` |
| Friends | Add a name to the friends list | That player is never targeted by any PvP module |
| Panic | Panic during Crystal Aura / Bed Aura sequence | Sequence stops, modules are off, held keys released |
| Dimension | Bed Aura in the Overworld, Anchor Aura in the Nether | Idle with an explanation, nothing placed |
| Self damage | Crystal Aura max self damage 1 | No crystal placed or broken near you |
| Missing items | Enable Surround with no obsidian in the hotbar | Status says what is missing; no error |
| Log | Auto Log in singleplayer | Idle, never disconnects |
