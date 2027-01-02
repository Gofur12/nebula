package dev.nebula.client.runtime;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.PremiumLicense;
import dev.nebula.client.input.NebulaKeybinds;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.Locale;

/**
 * Trigger Bot, Auto Farm, Auto Mining and hotbar Macros. Everything here is gated by
 * {@link NebulaPolicyGate}. There is deliberately no aim assist, no randomised timing and
 * nothing that tries to look like a human: delays are fixed, user-set tick counts.
 */
public final class NebulaAutomation {
    public static final String TRIGGER_BOT = "trigger_bot";
    public static final String MACRO_CRYSTAL = "macro_end_crystal";
    public static final String MACRO_MACE = "macro_mace";
    public static final String MACRO_ANCHOR = "macro_respawn_anchor";
    public static final String AUTO_FARM = "auto_farm";
    public static final String AUTO_MINING = "auto_mining";
    public static final String CRYSTAL_ASSIST = "crystal_assist";

    private enum Kind { SELECT, USE, ATTACK }

    private record Step(Kind kind, Item item) {
        static Step select(Item i) { return new Step(Kind.SELECT, i); }
        static Step use() { return new Step(Kind.USE, null); }
        static Step attack() { return new Step(Kind.ATTACK, null); }
    }

    // ---- keybinds (unbound by default; they appear in Minecraft's Controls under "Nebula Client") ----
    private static KeyMapping keyPanic, keyTrigger, keyFarm, keyMining;

    /** One rebindable key per module; shown on the Nebula Keybind page. */
    public record KeyEntry(String id, String label, KeyMapping mapping) {}
    private static final List<KeyEntry> KEYS = new ArrayList<>();
    public static List<KeyEntry> keyEntries() { return KEYS; }

    // ---- state ----
    private static List<Step> macro = List.of();
    private static String macroId = "";
    private static int macroIndex;
    private static int macroWait;
    private static int macroAttackWaitTicks;
    private static BlockPos macroCrystalBase;
    private static int targetTicks;
    private static int lastTargetId = Integer.MIN_VALUE;
    private static volatile String triggerStatus = "Off";
    private static volatile String macroStatus = "Idle";
    private static boolean failedOnce;
    private static boolean crystalMacroUseLatch;

    // Auto Farm
    private static final int FARM_DELAY_TICKS = 1;
    private static final float FARM_PLAYER_STOP_DISTANCE = 8.0F;
    private static BlockPos farmCenter;
    private static BlockPos farmReplant;
    private static Item farmSeed;
    private static int farmWait;
    private static volatile String farmStatus = "Off";
    private static long ticks;
    private static final Map<BlockPos, Long> farmBlacklist = new HashMap<>();
    private static boolean farmWalking;
    private static Vec3 farmLastPos;
    private static int farmStuckCalls;

    // Auto Mining
    private static boolean miningStarted;
    private static boolean miningWalking;
    private static BlockPos miningTarget;
    private static BlockPos miningGoal;
    private static final Set<BlockPos> miningUnsafeGoals = new HashSet<>();
    private static int miningScanWait;
    private static volatile String miningStatus = "Off";

    private NebulaAutomation() {}

    public static String triggerStatus() { return triggerStatus; }
    public static String macroStatus() { return macroStatus; }
    public static String farmStatus() { return farmStatus; }
    public static String miningStatus() { return miningStatus; }

    /** Current ore selected by Auto Mining for the selective scanner overlay. */
    public static BlockPos oreScanTarget() {
        return enabled(AUTO_MINING) ? (miningTarget != null ? miningTarget : miningGoal) : null;
    }
    public static String crystalStatus() { return crystalStatus; }

    public static void initialize() {
        keyPanic = key("panic", "Panic (stop all)");
        keyTrigger = key(TRIGGER_BOT, "Trigger Bot");
        keyFarm = key(AUTO_FARM, "Auto Farm");
        keyMining = key(AUTO_MINING, "Auto Mining");
        // Legacy macro modules were removed; clear persisted toggles and do not register their keybinds.
        NebulaConfig cfg = NebulaConfig.get();
        cfg.moduleStates.put(MACRO_CRYSTAL, false);
        cfg.moduleStates.put(MACRO_MACE, false);
        cfg.moduleStates.put(MACRO_ANCHOR, false);
        cfg.moduleStates.put(CRYSTAL_ASSIST, false);
        NebulaConfig.save();
        restoreKeys();
        ClientTickEvents.END_CLIENT_TICK.register(NebulaAutomation::tick);
    }

    private static KeyMapping key(String id, String label) {
        KeyMapping m = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.nebulaclient." + id, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, NebulaKeybinds.CATEGORY));
        KEYS.add(new KeyEntry(id, label, m));
        return m;
    }

    /** Applies the keys stored in the config (also called after a profile is loaded). */
    public static void restoreKeys() {
        Minecraft mc = Minecraft.getInstance();
        boolean changed = false;
        for (KeyEntry e : KEYS) {
            String stored = NebulaConfig.get().moduleKeys.get(e.id());
            if (stored == null) continue;
            try {
                InputConstants.Key k = InputConstants.getKey(stored);
                if (k != null && !k.getName().equals(e.mapping().saveString())) {
                    e.mapping().setKey(k);
                    changed = true;
                }
            } catch (Exception ex) {
                NebulaClient.LOGGER.warn("Ignoring invalid stored key '{}' for {}", stored, e.id());
            }
        }
        if (changed) {
            KeyMapping.resetMapping();
            if (mc.options != null) mc.options.save();
        }
    }

    /** Rebinds a module key and records it in the config. */
    public static void bindKey(String id, InputConstants.Key key) {
        for (KeyEntry e : KEYS) {
            if (!e.id().equals(id)) continue;
            e.mapping().setKey(key);
            KeyMapping.resetMapping();
            NebulaConfig.get().moduleKeys.put(id, key.getName());
            NebulaConfig.save();
            Minecraft mc = Minecraft.getInstance();
            if (mc.options != null) mc.options.save();
            return;
        }
    }

    private static boolean enabled(String id) {
        if (PremiumLicense.requiresPremium(id) && !PremiumLicense.isActive()) return false;
        return NebulaConfig.get().moduleStates.getOrDefault(id, false);
    }

    // ------------------------------------------------------------------ tick

    private static void tick(Minecraft mc) {
        ticks++;
        try {
            if (mc.player == null || mc.level == null || mc.gameMode == null
                    || mc.getConnection() == null || !mc.player.isAlive() || mc.player.isSpectator()
                    || mc.player.level() != mc.level) {
                // Disconnects and world transitions must not leave held keys, macros,
                // cooldowns or combat modules armed for the next multiplayer session.
                stopAllAndDisable(mc);
                triggerStatus = "Waiting: not in a world";
                farmStatus = "Off";
                miningStatus = "Off";
                return;
            }
            handleKeys(mc);
            boolean allowed = NebulaPolicyGate.allowed();
            if (!allowed) {
                // A denied server must not leave modules armed for automatic reactivation later.
                stopAllAndDisable(mc);
                String blocked = NebulaPolicyGate.status().text();
                triggerStatus = blocked;
                farmStatus = blocked;
                miningStatus = blocked;
                return;
            }
            tickTriggerBot(mc);
            tickAutoFarm(mc);
            tickAutoMining(mc);
            NebulaPvp.tick(mc);
        } catch (Throwable t) {
            // One log line, then the automation modules switch themselves off.
            if (!failedOnce) {
                failedOnce = true;
                NebulaClient.LOGGER.error("Nebula automation failed; disabling Auto/Trigger/Macro modules", t);
            }
            for (String id : new String[]{TRIGGER_BOT, MACRO_CRYSTAL, MACRO_MACE, MACRO_ANCHOR,
                    AUTO_FARM, AUTO_MINING, CRYSTAL_ASSIST}) {
                NebulaConfig.get().moduleStates.put(id, false);
            }
            macro = List.of();
            releaseWalk(mc);
            releaseFarmWalk(mc);
            NebulaPvp.stopAll(mc);
            NebulaPvp.disableAll();
            triggerStatus = "Disabled after an internal error (see log)";
        }
    }

    private static void handleKeys(Minecraft mc) {
        while (keyPanic.consumeClick()) stopAll(mc, true);
        while (keyTrigger.consumeClick()) toggle(mc, TRIGGER_BOT, "Trigger Bot");
        while (keyFarm.consumeClick()) toggle(mc, AUTO_FARM, "Auto Farm");
        while (keyMining.consumeClick()) toggle(mc, AUTO_MINING, "Auto Mining");
    }

    /** Set Auto Farm explicitly (rather than invert it) for voice commands. Client thread only. */
    public static String setAutoFarm(boolean on) {
        Minecraft mc = Minecraft.getInstance();
        if (on && (mc.player == null || mc.level == null)) return "Pemain belum masuk dunia.";
        if (on && PremiumLicense.requiresPremium(AUTO_FARM) && !PremiumLicense.isActive())
            return "Auto Farm memerlukan lisensi premium.";
        if (on && !NebulaPolicyGate.allowed()) return "Auto Farm: " + NebulaPolicyGate.status().text();
        NebulaConfig.get().moduleStates.put(AUTO_FARM, on);
        NebulaConfig.save();
        if (!on) {
            farmCenter = null;
            farmReplant = null;
            farmBreaking = null;
            farmWait = 0;
            releaseFarmWalk(mc);
        }
        return "Auto Farm " + (on ? "ON" : "OFF");
    }

    private static void toggle(Minecraft mc, String id, String label) {
        boolean next = !enabled(id);
        if (next && mc.player != null && !NebulaPolicyGate.allowed()) {
            say(mc, label + ": " + NebulaPolicyGate.status().text());
            return;
        }
        NebulaConfig.get().moduleStates.put(id, next);
        NebulaConfig.save();
        say(mc, label + (next ? " ON" : " OFF"));
    }

    // ------------------------------------------------------------------ emergency stop

    /** Stops macros and turns the bots off. {@code announce} shows a short message. */
    public static void stopAll(Minecraft mc, boolean announce) {
        macro = List.of();
        macroId = "";
        macroCrystalBase = null;
        macroIndex = 0;
        macroWait = 0;
        targetTicks = 0;
        lastTargetId = Integer.MIN_VALUE;
        macroStatus = "Idle";
        farmCenter = null;
        farmReplant = null;
        farmBreaking = null;
        farmWait = 0;
        releaseFarmWalk(mc);
        resetMining(mc);
        resetCrystal(mc);
        NebulaPvp.stopAll(mc);
        if (announce) {
            // The emergency key also switches the automation modules off, not just the running macro.
            NebulaConfig cfg = NebulaConfig.get();
            cfg.moduleStates.put(TRIGGER_BOT, false);
            cfg.moduleStates.put(AUTO_FARM, false);
            cfg.moduleStates.put(AUTO_MINING, false);
            cfg.moduleStates.put(CRYSTAL_ASSIST, false);
            NebulaPvp.disableAll();
            NebulaConfig.save();
            say(mc, "Nebula: all bots and macros stopped");
        }
    }

    /**
     * Stops every automation action and disarms every automation module.
     * Used when the world/server changes or the policy gate denies this server, so
     * previously enabled modules cannot silently resume in a different session.
     */
    public static void stopAllAndDisable(Minecraft mc) {
        stopAll(mc, false);
        NebulaConfig cfg = NebulaConfig.get();
        boolean changed = false;
        for (String id : new String[]{TRIGGER_BOT, MACRO_CRYSTAL, MACRO_MACE,
                MACRO_ANCHOR, AUTO_FARM, AUTO_MINING, CRYSTAL_ASSIST}) {
            if (cfg.moduleStates.getOrDefault(id, false)) {
                cfg.moduleStates.put(id, false);
                changed = true;
            }
        }
        if (NebulaPvp.disableAll()) changed = true;
        if (changed) NebulaConfig.save();
        triggerStatus = "Off";
        macroStatus = "Idle";
        farmStatus = "Off";
        miningStatus = "Off";
    }

    // ------------------------------------------------------------------ macros

    private static void startMacro(Minecraft mc, String id) {
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.getConnection() == null
                || !mc.player.isAlive() || mc.player.isSpectator() || mc.player.level() != mc.level) return;
        if (!enabled(id)) { say(mc, "Macro is OFF. Enable it first."); return; }
        if (!NebulaPolicyGate.allowed()) { say(mc, NebulaPolicyGate.status().text()); return; }
        if (!macro.isEmpty()) { say(mc, "A macro is already running"); return; }
        List<Step> steps = new ArrayList<>();
        switch (id) {
            case MACRO_CRYSTAL -> {
                // Aim at the block you want to build on. The macro never moves the camera.
                steps.add(Step.select(Items.OBSIDIAN)); steps.add(Step.use());
                steps.add(Step.select(Items.END_CRYSTAL)); steps.add(Step.use());
                steps.add(Step.attack());
            }
            case MACRO_MACE -> {
                steps.add(Step.select(Items.MACE)); steps.add(Step.attack());
            }
            case MACRO_ANCHOR -> {
                steps.add(Step.select(Items.RESPAWN_ANCHOR)); steps.add(Step.use());
                steps.add(Step.select(Items.GLOWSTONE)); steps.add(Step.use());
                steps.add(Step.select(Items.RESPAWN_ANCHOR)); steps.add(Step.use());
            }
            default -> { return; }
        }
        macro = steps;
        macroId = id;
        macroIndex = 0;
        macroWait = 0;
        macroAttackWaitTicks = 0;
        macroCrystalBase = null;
        macroStatus = "Running";
        say(mc, "Macro started: " + (id.equals(MACRO_CRYSTAL) ? "End Crystal" : id));
    }

    public static void runMacro(String id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.getConnection() == null
                || !mc.player.isAlive() || mc.player.isSpectator() || mc.player.level() != mc.level) return;
        if (!enabled(id)) { say(mc, "Macro is OFF. Enable it first."); return; }
        if (!NebulaPolicyGate.allowed()) { say(mc, NebulaPolicyGate.status().text()); return; }
        // The Macro page itself is a screen; close it before the first macro tick.
        mc.setScreen(null);
        startMacro(mc, id);
    }

    /** Repeats the player's normal right-click interaction while Macro End Crystal is enabled and right-click is held. */
    private static int crystalMacroClickWait;

    private static void tickAutoCrystalMacro(Minecraft mc) {
        boolean active = enabled(MACRO_CRYSTAL) && mc.player != null && mc.level != null
                && mc.gameMode != null && mc.getConnection() != null && mc.options != null
                && mc.player.isAlive() && !mc.player.isSpectator() && mc.player.level() == mc.level
                && mc.screen == null && mc.options.keyUse.isDown();
        if (!active) {
            crystalMacroClickWait = 0;
            crystalMacroUseLatch = false;
            return;
        }

        if (!NebulaPolicyGate.allowed()) {
            crystalMacroClickWait = 0;
            return;
        }

        if (crystalMacroClickWait > 0) {
            crystalMacroClickWait--;
            return;
        }

        // Macro Crystal deliberately follows the crosshair. It never searches for a base,
        // rotates the player, swaps slots, or attacks an existing crystal.
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            macroStatus = "Macro Crystal: aim at obsidian or bedrock";
            return;
        }

        BlockPos base = hit.getBlockPos();
        var state = mc.level.getBlockState(base);
        if (!state.is(net.minecraft.world.level.block.Blocks.OBSIDIAN)
                && !state.is(net.minecraft.world.level.block.Blocks.BEDROCK)) {
            macroStatus = "Macro Crystal: target must be obsidian or bedrock";
            return;
        }

        InteractionHand hand;
        if (mc.player.getMainHandItem().is(Items.END_CRYSTAL)) {
            hand = InteractionHand.MAIN_HAND;
        } else if (mc.player.getOffhandItem().is(Items.END_CRYSTAL)) {
            hand = InteractionHand.OFF_HAND;
        } else {
            macroStatus = "Macro Crystal: hold an End Crystal";
            return;
        }

        if (!mc.level.getBlockState(base.above()).isAir()
                || !mc.level.getBlockState(base.above(2)).isAir()) {
            macroStatus = "Macro Crystal: placement space is blocked";
            return;
        }

        var result = mc.gameMode.useItemOn(mc.player, hand, hit);
        if (result.consumesAction()) {
            mc.player.swing(hand);
            // 3 client ticks is approximately 6.7 clicks per second at 20 TPS.
            crystalMacroClickWait = 2;
            macroStatus = "Macro Crystal: repeating right-click";
        } else {
            crystalMacroClickWait = 1;
            macroStatus = "Macro Crystal: waiting for placement to become possible";
        }
        crystalMacroUseLatch = true;
    }

    private static void tickMacro(Minecraft mc) {
        if (macro.isEmpty()) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.getConnection() == null
                || !mc.player.isAlive() || mc.player.isSpectator() || mc.player.level() != mc.level) {
            abortMacro(mc, "Multiplayer session ended");
            return;
        }
        if (mc.screen != null) { abortMacro(mc, "A screen opened"); return; }
        if (macroWait > 0) { macroWait--; return; }
        Step step = macro.get(macroIndex);
        var player = mc.player;
        switch (step.kind()) {
            case SELECT -> {
                int slot = hotbarSlot(player.getInventory(), step.item());
                if (slot < 0) { abortMacro(mc, "Missing in hotbar: " + step.item().getDescriptionId()); return; }
                player.getInventory().setSelectedSlot(slot);
            }
            case USE -> {
                if (MACRO_CRYSTAL.equals(macroId) && macroIndex == 1) {
                    if (!placeMacroObsidian(mc)) return;
                } else if (MACRO_CRYSTAL.equals(macroId) && macroIndex == 3) {
                    if (!placeMacroCrystal(mc)) return;
                } else if (mc.hitResult instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
                    var result = mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, bhr);
                    if (!result.consumesAction()) { abortMacro(mc, "Item use was rejected"); return; }
                    player.swing(InteractionHand.MAIN_HAND);
                } else {
                    var result = mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
                    if (!result.consumesAction()) { abortMacro(mc, "Item use was rejected"); return; }
                    player.swing(InteractionHand.MAIN_HAND);
                }
            }
            case ATTACK -> {
                if (MACRO_CRYSTAL.equals(macroId)) {
                    if (!attackMacroCrystal(mc)) return;
                } else {
                    if (player.getAttackStrengthScale(0.0F) < 1.0F) {
                        if (++macroAttackWaitTicks > 40) abortMacro(mc, "Attack cooldown did not recover");
                        return;
                    }
                    if (mc.hitResult instanceof EntityHitResult ehr
                            && ehr.getEntity() != null && ehr.getEntity().isAlive()
                            && ehr.getEntity().level() == mc.level
                            && player.distanceTo(ehr.getEntity()) <= player.entityInteractionRange()) {
                        mc.gameMode.attack(player, ehr.getEntity());
                        player.swing(InteractionHand.MAIN_HAND);
                    } else {
                        abortMacro(mc, "No target under the crosshair");
                        return;
                    }
                }
            }
        }
        macroIndex++;
        macroAttackWaitTicks = 0;
        if (macroIndex >= macro.size()) {
            macro = List.of();
            macroCrystalBase = null;
            macroStatus = "Done";
            say(mc, "End Crystal macro complete");
        } else {
            macroWait = Math.max(1, NebulaConfig.get().macroStepDelay);
        }
    }

    private static boolean placeMacroObsidian(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.getConnection() == null
                || !mc.player.isAlive() || mc.player.isSpectator() || mc.player.level() != mc.level) {
            abortMacro(mc, "Multiplayer session ended");
            return false;
        }
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            abortMacro(mc, "Aim at the block face where obsidian should be placed");
            return false;
        }
        BlockPos base = hit.getBlockPos().relative(hit.getDirection());
        if (!mc.level.getBlockState(base).canBeReplaced()) {
            abortMacro(mc, "Obsidian placement space is occupied");
            return false;
        }
        if (!mc.level.getBlockState(base.above()).isAir() || !mc.level.getBlockState(base.above(2)).isAir()) {
            abortMacro(mc, "Two clear blocks are required above the obsidian");
            return false;
        }
        var result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        if (!result.consumesAction()) {
            abortMacro(mc, "Obsidian placement was rejected");
            return false;
        }
        macroCrystalBase = base.immutable();
        mc.player.swing(InteractionHand.MAIN_HAND);
        return true;
    }

    private static boolean placeMacroCrystal(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.getConnection() == null
                || !mc.player.isAlive() || mc.player.isSpectator() || mc.player.level() != mc.level) {
            abortMacro(mc, "Multiplayer session ended");
            return false;
        }
        if (macroCrystalBase == null) {
            abortMacro(mc, "Obsidian base position was not recorded");
            return false;
        }
        if (!mc.level.getBlockState(macroCrystalBase).is(Blocks.OBSIDIAN)) {
            if (++macroAttackWaitTicks > 40) abortMacro(mc, "Obsidian placement was not confirmed by the world");
            return false;
        }
        if (!mc.level.getBlockState(macroCrystalBase.above()).isAir() || !mc.level.getBlockState(macroCrystalBase.above(2)).isAir()) {
            abortMacro(mc, "Crystal needs two clear blocks above obsidian");
            return false;
        }
        Vec3 hitLocation = Vec3.atCenterOf(macroCrystalBase).add(0.0D, 0.5D, 0.0D);
        if (mc.player.getEyePosition().distanceTo(hitLocation) > mc.player.blockInteractionRange()) {
            abortMacro(mc, "Obsidian is outside block reach");
            return false;
        }
        BlockHitResult hit = new BlockHitResult(hitLocation, Direction.UP, macroCrystalBase, false);
        var result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        if (!result.consumesAction()) {
            abortMacro(mc, "Crystal placement was rejected");
            return false;
        }
        mc.player.swing(InteractionHand.MAIN_HAND);
        return true;
    }

    private static boolean attackMacroCrystal(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.getConnection() == null
                || !mc.player.isAlive() || mc.player.isSpectator() || mc.player.level() != mc.level) {
            abortMacro(mc, "Multiplayer session ended");
            return false;
        }
        if (macroCrystalBase == null) {
            abortMacro(mc, "Obsidian base position was lost");
            return false;
        }
        EndCrystal crystal = mc.level.getEntitiesOfClass(EndCrystal.class, new AABB(macroCrystalBase).inflate(1.25D),
                        entity -> entity.isAlive()).stream()
                .min(java.util.Comparator.comparingDouble(entity -> mc.player.distanceToSqr(entity))).orElse(null);
        if (crystal == null) {
            if (++macroAttackWaitTicks > 40) abortMacro(mc, "Placed crystal did not appear near the obsidian");
            return false;
        }
        if (mc.player.getAttackStrengthScale(0.0F) < 1.0F) {
            if (++macroAttackWaitTicks > 40) abortMacro(mc, "Attack cooldown did not recover");
            return false;
        }
        if (mc.player.distanceTo(crystal) > mc.player.entityInteractionRange()) {
            abortMacro(mc, "Crystal is outside entity reach");
            return false;
        }
        mc.gameMode.attack(mc.player, crystal);
        mc.player.swing(InteractionHand.MAIN_HAND);
        return true;
    }
    private static void abortMacro(Minecraft mc, String reason) {
        macro = List.of();
        macroCrystalBase = null;
        macroStatus = "Stopped: " + reason;
        say(mc, "Macro stopped: " + reason);
    }

    private static int hotbarSlot(Inventory inv, Item item) {
        for (int i = 0; i < 9; i++) if (inv.getItem(i).is(item)) return i;
        return -1;
    }

    // ------------------------------------------------------------------ trigger bot

    private static void tickTriggerBot(Minecraft mc) {
        if (!enabled(TRIGGER_BOT)) { triggerStatus = "Off"; targetTicks = 0; return; }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.getConnection() == null
                || !mc.player.isAlive() || mc.player.isSpectator() || mc.player.level() != mc.level) {
            triggerStatus = "Waiting for multiplayer session";
            targetTicks = 0;
            lastTargetId = Integer.MIN_VALUE;
            return;
        }
        if (mc.screen != null) { triggerStatus = "Paused: screen open"; return; }
        NebulaConfig cfg = NebulaConfig.get();
        var player = mc.player;
        if (!(mc.hitResult instanceof EntityHitResult ehr)) {
            triggerStatus = "Active: waiting for target";
            targetTicks = 0;
            lastTargetId = Integer.MIN_VALUE;
            return;
        }
        Entity e = ehr.getEntity();
        if (!validTarget(player, e, cfg)) {
            triggerStatus = "Active: waiting for target";
            targetTicks = 0;
            return;
        }
        if (cfg.triggerOnlyWeapon && !holdingWeapon(player.getMainHandItem())) {
            triggerStatus = "Active: not holding a weapon";
            return;
        }
        if (e.level() != mc.level || player.distanceTo(e) > Math.min(
                cfg.triggerMaxDistance, player.entityInteractionRange())) {
            triggerStatus = "Active: target too far";
            return;
        }
        if (e.getId() != lastTargetId) { lastTargetId = e.getId(); targetTicks = 0; }
        targetTicks++;
        if (targetTicks <= cfg.triggerDelay) { triggerStatus = "Active: delay"; return; }
        if (player.getAttackStrengthScale(0.0F) < 1.0F) { triggerStatus = "Active: cooldown"; return; }
        mc.gameMode.attack(player, e);
        player.swing(InteractionHand.MAIN_HAND);
        targetTicks = 0;
        triggerStatus = "Active: attacked";
    }

    private static boolean validTarget(Player self, Entity e, NebulaConfig cfg) {
        if (!(e instanceof LivingEntity le) || !le.isAlive() || e == self
                || self == null || e.level() != self.level()) return false;
        if (e instanceof Player other) {
            if (!cfg.triggerPlayers) return false;
            String name = other.getGameProfile().name().toLowerCase(Locale.ROOT);
            for (String f : cfg.triggerFriends) if (f.trim().toLowerCase(Locale.ROOT).equals(name)) return false;
            return true;   // the gate already limited us to singleplayer / own LAN / allowlisted servers
        }
        return e instanceof Enemy;
    }

    private static boolean holdingWeapon(ItemStack s) {
        return s.is(ItemTags.SWORDS) || s.is(ItemTags.AXES) || s.is(Items.MACE) || s.is(Items.TRIDENT);
    }

    // ------------------------------------------------------------------ shared bot helpers

    private static void stopModule(Minecraft mc, String id, String label, String reason) {
        NebulaConfig.get().moduleStates.put(id, false);
        NebulaConfig.save();
        // Auto Mining can stop internally for safety; keep that quiet instead of spamming chat/toasts.
        if (!AUTO_MINING.equals(id)) say(mc, label + " stopped: " + reason);
        if (AUTO_FARM.equals(id)) { releaseFarmWalk(mc); farmCenter = null; farmReplant = null; farmBreaking = null; farmStatus = "Stopped: " + reason; }
        if (AUTO_MINING.equals(id)) { resetMining(mc); miningStatus = ""; }
    }

    private static double reach(Minecraft mc) {
        return mc.player.blockInteractionRange();
    }

    // ------------------------------------------------------------------ auto farm

    private static Item seedFor(BlockState state) {
        if (state.is(Blocks.WHEAT)) return Items.WHEAT_SEEDS;
        if (state.is(Blocks.CARROTS)) return Items.CARROT;
        if (state.is(Blocks.POTATOES)) return Items.POTATO;
        if (state.is(Blocks.BEETROOTS)) return Items.BEETROOT_SEEDS;
        return null;
    }

    private static int farmCropBit(BlockState state) {
        if (state.is(Blocks.WHEAT)) return 1;
        if (state.is(Blocks.CARROTS)) return 1 << 1;
        if (state.is(Blocks.POTATOES)) return 1 << 2;
        if (state.is(Blocks.BEETROOTS)) return 1 << 3;
        return 0;
    }

    private static BlockPos farmBreaking;
    private static long farmBreakStarted;

    private static boolean farmVisible(Minecraft mc, BlockPos pos) {
        Vec3 eye=mc.player.getEyePosition();
        BlockHitResult hit=mc.level.clip(new ClipContext(eye, Vec3.atCenterOf(pos),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
        return hit.getType()==HitResult.Type.BLOCK && hit.getBlockPos().equals(pos);
    }

    /** Persistent harvest loop: navigate, break fully, replant, then search again. */
    private static void tickAutoFarm(Minecraft mc) {
        if (!enabled(AUTO_FARM)) {
            if (farmWalking) releaseFarmWalk(mc);
            if (farmBreaking != null && mc.gameMode != null) mc.gameMode.stopDestroyBlock();
            farmBreaking=null; farmCenter=null; farmReplant=null; farmWait=0; farmBlacklist.clear(); farmStatus="Off";
            return;
        }
        if (mc.player==null || mc.level==null || mc.gameMode==null || mc.getConnection()==null
                || !mc.player.isAlive() || mc.player.isSpectator() || mc.player.level()!=mc.level) {
            releaseFarmWalk(mc);
            if (farmBreaking != null && mc.gameMode != null) mc.gameMode.stopDestroyBlock();
            farmBreaking = null;
            farmStatus="Waiting for multiplayer session";
            return;
        }
        if (mc.screen!=null) {
            releaseFarmWalk(mc);
            if (farmBreaking != null) mc.gameMode.stopDestroyBlock();
            farmBreaking = null;
            farmStatus="Paused: screen open";
            return;
        }
        if (!mc.player.inventoryMenu.getCarried().isEmpty()) {
            releaseFarmWalk(mc);
            if (farmBreaking != null) mc.gameMode.stopDestroyBlock();
            farmBreaking = null;
            farmStatus="Paused: inventory cursor is holding an item";
            return;
        }
        var p=mc.player; var level=mc.level; NebulaConfig cfg=NebulaConfig.get();
        if (farmCenter==null) farmCenter=p.blockPosition();
        for (Player other:level.players()) if (other!=p && other.distanceTo(p)<FARM_PLAYER_STOP_DISTANCE) {
            stopModule(mc,AUTO_FARM,"Auto Farm","another player is nearby"); return;
        }
        if (p.getInventory().getFreeSlot()<0) { stopModule(mc,AUTO_FARM,"Auto Farm","inventory is full"); return; }
        if (farmBreaking!=null) {
            if (level.getBlockState(farmBreaking).isAir()) {
                // Small, local harvest feedback; no explosion or screen overlay.
                farmEffect(mc, farmBreaking, true);
                farmReplant=farmBreaking; farmBreaking=null;
            } else if (ticks - farmBreakStarted > 60) {
                mc.gameMode.stopDestroyBlock();
                farmBlacklist.put(farmBreaking.immutable(), ticks + 200L);
                farmBreaking=null;
                farmStatus="Skipping crop: harvest did not complete";
            } else if (p.getEyePosition().distanceTo(Vec3.atCenterOf(farmBreaking))<=reach(mc) && farmVisible(mc,farmBreaking)) {
                mc.gameMode.continueDestroyBlock(farmBreaking,Direction.UP);
                p.swing(InteractionHand.MAIN_HAND);
                farmStatus="Active: harvesting crop";
                return;
            } else {
                mc.gameMode.stopDestroyBlock(); farmBreaking=null;
            }
        }
        if (farmReplant!=null) {
            BlockPos at=farmReplant;
            if (!level.getBlockState(at).isAir()) { farmStatus="Active: waiting for crop to break"; return; }
            if (p.getEyePosition().distanceTo(Vec3.atCenterOf(at))>reach(mc) || !farmVisible(mc,at.below())) {
                farmReplant=null; farmStatus="Paused: farmland out of reach or obstructed"; return;
            }
            if (!level.getBlockState(at.below()).is(Blocks.FARMLAND)) {
                farmReplant=null; farmStatus="Active: harvested; no farmland to replant"; return;
            }
            if (p.containerMenu != p.inventoryMenu || mc.getConnection() == null
                    || !p.inventoryMenu.getCarried().isEmpty()) {
                farmStatus="Waiting: close container and empty cursor before inventory swap";
                return;
            }
            Inventory inventory=p.getInventory();
            int hotbar=hotbarSlot(inventory,farmSeed);
            int swappedMenuSlot=-1;
            int selected=inventory.getSelectedSlot();
            if (hotbar<0) {
                // Also accept matching seeds/items in the main inventory: temporarily swap
                // that stack into the selected hotbar slot, plant, then restore the layout.
                for (int invSlot=9; invSlot<36; invSlot++) {
                    if (inventory.getItem(invSlot).is(farmSeed)) {
                        swappedMenuSlot=invSlot;
                        mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId,
                                invSlot, selected, ClickType.SWAP, p);
                        hotbar=selected;
                        break;
                    }
                }
            }
            if (hotbar<0) { farmStatus="Waiting: matching seed/item missing from inventory"; return; }
            int previous=inventory.getSelectedSlot();
            inventory.setSelectedSlot(hotbar);
            try {
                BlockPos soil=at.below();
                var result=mc.gameMode.useItemOn(p,InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(soil).add(0,0.5,0),Direction.UP,soil,false));
                if (result.consumesAction()) {
                    p.swing(InteractionHand.MAIN_HAND);
                    farmEffect(mc, at, false);
                    farmStatus="Active: replanted crop";
                    farmReplant=null;
                } else farmStatus="Waiting: replant interaction rejected";
            } finally {
                inventory.setSelectedSlot(previous);
                if (swappedMenuSlot>=0 && mc.getConnection() != null
                        && mc.player == p && p.containerMenu == p.inventoryMenu) {
                    mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId,
                            swappedMenuSlot, selected, ClickType.SWAP, p);
                }
            }
            return;
        }

        if (farmWait>0) { farmWait--; return; }
        farmWait=9;
        farmBlacklist.entrySet().removeIf(entry -> entry.getValue() <= ticks);
        int r=Math.max(5,Math.min(50,cfg.farmRadius));
        double blockReach=reach(mc); Vec3 eye=p.getEyePosition();
        BlockPos best=null; double bestDist=Double.MAX_VALUE;
        BlockPos empty=null; double emptyDist=Double.MAX_VALUE;
        int markers=0;
        // A sparse, three-dimensional pulse around the player, not a flat HUD circle.
        if (cfg.farmEffects) farmScanPulse(mc);
        boolean matureOutsideReach=false;
        for(int dx=-r;dx<=r;dx++) for(int dy=-1;dy<=1;dy++) for(int dz=-r;dz<=r;dz++) {
            if (dx*dx+dz*dz>r*r) continue;
            BlockPos pos=p.blockPosition().offset(dx,dy,dz);
            if (!level.hasChunkAt(pos)) continue;
            BlockState st=level.getBlockState(pos);
            if (st.isAir() && level.getBlockState(pos.below()).is(Blocks.FARMLAND)) {
                double d=eye.distanceToSqr(Vec3.atCenterOf(pos));
                if (d <= blockReach*blockReach && d < emptyDist && farmVisible(mc,pos.below())) { empty=pos; emptyDist=d; }
                continue;
            }
            if(!(st.getBlock() instanceof CropBlock crop)||seedFor(st)==null
                    || (cfg.farmCrops & farmCropBit(st)) == 0) continue;
            // Only a few visible crops receive a small marker per scan.
            if (cfg.farmEffects && markers < 12 && farmVisible(mc, pos) && ((pos.asLong() + ticks/10) & 7L) == 0) {
                Vec3 v=Vec3.atCenterOf(pos);
                var particle = crop.isMaxAge(st) ? net.minecraft.core.particles.ParticleTypes.END_ROD
                        : net.minecraft.core.particles.ParticleTypes.WAX_ON;
                level.addParticle(particle, v.x, v.y+0.35, v.z, 0, 0.005, 0);
                markers++;
            }
            if (!crop.isMaxAge(st)) continue;
            Long until=farmBlacklist.get(pos); if(until!=null&&until>ticks) continue;
            double d=eye.distanceToSqr(Vec3.atCenterOf(pos));
            if(d>blockReach*blockReach) {
                matureOutsideReach=true;
                continue;
            }
            if(d<bestDist && farmVisible(mc,pos)) { best=pos; bestDist=d; }
        }
        releaseFarmWalk(mc);
        if(best==null && empty!=null) {
            Item[] seeds={Items.WHEAT_SEEDS,Items.CARROT,Items.POTATO,Items.BEETROOT_SEEDS};
            for(int i=0;i<seeds.length;i++) {
                if ((cfg.farmCrops & (1<<i))==0) continue;
                boolean available=false;
                for(int slot=0;slot<36;slot++) if(p.getInventory().getItem(slot).is(seeds[i])) { available=true; break; }
                if (available) { farmSeed=seeds[i]; farmReplant=empty; farmStatus="Active: planting empty farmland"; return; }
            }
        }
        if(best==null) {
            farmStatus=matureOutsideReach
                    ? "Scanning: mature crops outside interaction range"
                    : "Active: scanning for mature crops";
            return;
        }
        releaseFarmWalk(mc);
        farmSeed=seedFor(level.getBlockState(best));
        farmBreaking=best;
        farmBreakStarted=ticks;
        mc.gameMode.startDestroyBlock(best,Direction.UP);
        p.swing(InteractionHand.MAIN_HAND);
        farmStatus="Active: started harvesting";
    }

    /** Layered, bounded scan pulse: a rising inner ring and an expanding outer wave. */
    private static void farmScanPulse(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        double phase = (ticks % 80) / 80.0;
        Vec3 center = mc.player.position();
        double radius = 0.8 + phase * 2.2;
        double fade = Math.sin(phase * Math.PI);
        for (int i = 0; i < 16; i++) {
            double angle = i * Math.PI / 8.0 + phase * 0.35;
            double y = center.y + 0.18 + 0.22 * Math.sin(angle * 2.0 + phase * Math.PI);
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD,
                    center.x + Math.cos(angle) * radius, y, center.z + Math.sin(angle) * radius,
                    0, 0.002, 0);
        }
        // Sparse inner helix gives the scanner depth without filling the screen.
        for (int i = 0; i < 6; i++) {
            double angle = i * Math.PI / 3.0 + phase * Math.PI * 2.0;
            double r = 0.55 + phase * 0.65;
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.WAX_ON,
                    center.x + Math.cos(angle) * r, center.y + 0.15 + i * 0.13 * fade,
                    center.z + Math.sin(angle) * r, 0, 0.003, 0);
        }
    }

    /** Brief feedback only after a successful harvest or planting interaction. */
    private static void farmEffect(Minecraft mc, BlockPos pos, boolean harvest) {
        if (mc.level == null || !NebulaConfig.get().farmEffects) return;
        Vec3 center = Vec3.atCenterOf(pos);
        for (int i = 0; i < 6; i++) {
            double angle = i * Math.PI / 3.0;
            double dx = Math.cos(angle), dz = Math.sin(angle);
            mc.level.addParticle(harvest ? net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER
                            : net.minecraft.core.particles.ParticleTypes.END_ROD,
                    center.x + dx * 0.22, center.y + 0.05 + (i % 3) * 0.09, center.z + dz * 0.22,
                    dx * 0.015, 0.025, dz * 0.015);
        }
    }

    private static void releaseFarmWalk(Minecraft mc) {
        if (farmWalking && mc.options != null) {
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(false);
        }
        farmWalking = false;
        farmLastPos = null;
        farmStuckCalls = 0;
    }

    /**
     * Walks toward a block: turns the player to face it and holds forward. Stops the module at lava
     * or a ledge, and when stuck. @return true when already within {@code arrive} blocks (0 = never arrives,
     * the caller stops walking itself once the target is in reach).
     */
    private static boolean walkToward(Minecraft mc, BlockPos target, double arrive) {
        var p = mc.player;
        var level = mc.level;
        double dx = target.getX() + 0.5D - p.getX();
        double dz = target.getZ() + 0.5D - p.getZ();
        double horiz = Math.sqrt(dx * dx + dz * dz);
        if (arrive > 0.0D && horiz <= arrive) { releaseFarmWalk(mc); return true; }
        if (horiz < 0.05D) { releaseFarmWalk(mc); return true; }

        p.setYRot((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D));

        BlockPos ahead = BlockPos.containing(p.getX() + dx / horiz * 0.9D, p.getY(), p.getZ() + dz / horiz * 0.9D);
        BlockPos floor = ahead.below();
        if (level.getFluidState(ahead).is(FluidTags.LAVA) || level.getFluidState(floor).is(FluidTags.LAVA)) {
            stopModule(mc, AUTO_FARM, "Auto Farm", "lava ahead");
            return false;
        }
        if (level.getFluidState(ahead).is(FluidTags.WATER) || level.getFluidState(floor).is(FluidTags.WATER)) {
            // Do not wade into irrigation channels: skip this crop for a while and try another.
            farmBlacklist.put(target, ticks + 400L);
            releaseFarmWalk(mc);
            return false;
        }
        if (level.getBlockState(floor).isAir() && level.getBlockState(floor.below()).isAir()) {
            stopModule(mc, AUTO_FARM, "Auto Farm", "ledge ahead");
            return false;
        }

        // Stuck detection: about 100 ticks without real movement.
        Vec3 now = p.position();
        if (farmLastPos != null && now.distanceTo(farmLastPos) < 0.05D) farmStuckCalls++;
        else farmStuckCalls = 0;
        farmLastPos = now;
        if (farmStuckCalls > 30) {
            farmBlacklist.put(target, ticks + 600L);   // give up on this crop, try another one
            farmStuckCalls = 0;
            releaseFarmWalk(mc);
            return false;
        }

        mc.options.keyUp.setDown(true);
        mc.options.keyJump.setDown(p.horizontalCollision && p.onGround());
        farmWalking = true;
        return false;
    }

    // ------------------------------------------------------------------ auto mining

    public static final String[] ORE_NAMES = {"Coal", "Iron", "Copper", "Gold", "Redstone", "Lapis", "Diamond", "Emerald"};

    private static boolean wantedOre(BlockState s, int mask) {
        return ((mask & 1) != 0 && s.is(BlockTags.COAL_ORES))
                || ((mask & 2) != 0 && s.is(BlockTags.IRON_ORES))
                || ((mask & 4) != 0 && s.is(BlockTags.COPPER_ORES))
                || ((mask & 8) != 0 && s.is(BlockTags.GOLD_ORES))
                || ((mask & 16) != 0 && s.is(BlockTags.REDSTONE_ORES))
                || ((mask & 32) != 0 && s.is(BlockTags.LAPIS_ORES))
                || ((mask & 64) != 0 && s.is(BlockTags.DIAMOND_ORES))
                || ((mask & 128) != 0 && s.is(BlockTags.EMERALD_ORES));
    }

    /** True when a straight line from the eyes reaches this exact block: what the player could actually see. */
    private static boolean visible(Minecraft mc, BlockPos pos) {
        Vec3 eye = mc.player.getEyePosition();
        Vec3 to = Vec3.atCenterOf(pos);
        BlockHitResult hit = mc.level.clip(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        return hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos);
    }

    private static boolean fluidAt(Minecraft mc, BlockPos pos) {
        var f = mc.level.getFluidState(pos);
        return f.is(FluidTags.LAVA) || f.is(FluidTags.WATER);
    }

    private static boolean lavaHazardNear(Minecraft mc, BlockPos pos) {
        if (mc.level == null) return false;
        for (Direction side : Direction.values()) {
            if (mc.level.getFluidState(pos.relative(side)).is(FluidTags.LAVA)) return true;
        }
        return false;
    }

    private static void releaseWalk(Minecraft mc) {
        if (miningWalking && mc.options != null) {
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(false);
        }
        miningWalking = false;
    }

    private static void resetMining(Minecraft mc) {
        releaseWalk(mc);
        if (miningTarget != null && mc.gameMode != null) mc.gameMode.stopDestroyBlock();
        miningTarget = null;
        miningGoal = null;
        miningUnsafeGoals.clear();
        miningScanWait = 0;
        miningStarted = false;
    }

    /** Prefers selected ores with an unobstructed line of sight, then falls back to the nearest loaded ore. */
    private static BlockPos scanForOre(Minecraft mc, int mask, int radius) {
        var level = mc.level;
        Vec3 eye = mc.player.getEyePosition();
        BlockPos base = BlockPos.containing(eye);
        BlockPos nearestVisible = null;
        BlockPos nearestAny = null;
        double visibleDistance = Double.MAX_VALUE;
        double nearestDistance = Double.MAX_VALUE;
        int radiusSq = radius * radius;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz > radiusSq) continue;
                    BlockPos pos = base.offset(dx, dy, dz);
                    // Only inspect chunks already present on the client. Auto Mining must
                    // never force-load terrain while searching for a selected ore.
                    if (!level.hasChunkAt(pos)) continue;
                    if (!wantedOre(level.getBlockState(pos), mask) || miningUnsafeGoals.contains(pos)) continue;
                    double distance = eye.distanceToSqr(Vec3.atCenterOf(pos));
                    if (distance < nearestDistance) {
                        nearestAny = pos.immutable();
                        nearestDistance = distance;
                    }
                    if (distance < visibleDistance && visible(mc, pos)) {
                        nearestVisible = pos.immutable();
                        visibleDistance = distance;
                    }
                }
            }
        }
        return nearestVisible != null ? nearestVisible : nearestAny;
    }

    private static void tickAutoMining(Minecraft mc) {
        if (!enabled(AUTO_MINING)) {
            if (miningStarted || miningTarget != null || miningWalking) resetMining(mc);
            miningStatus = "Off";
            return;
        }
        if (mc.screen != null) {
            releaseWalk(mc);
            if (mc.gameMode != null && miningTarget != null) mc.gameMode.stopDestroyBlock();
            miningTarget = null;
            miningScanWait = 0;
            miningStatus = "Paused: screen open";
            return;
        }
        var p = mc.player;
        var level = mc.level;
        if (p == null || level == null || mc.gameMode == null || mc.getConnection() == null
                || !p.isAlive() || p.isSpectator() || p.level() != level) {
            releaseWalk(mc);
            if (mc.gameMode != null && miningTarget != null) mc.gameMode.stopDestroyBlock();
            miningTarget = null;
            miningGoal = null;
            miningScanWait = 0;
            miningStatus = "Waiting for multiplayer session";
            return;
        }
        NebulaConfig cfg = NebulaConfig.get();
        miningStarted = true;

        if (cfg.miningOres == 0) { releaseWalk(mc); miningStatus = "Pick at least one ore in the list"; return; }
        if (p.getHealth() <= cfg.miningMinHealth) { stopModule(mc, AUTO_MINING, "Auto Mining", "health is low"); return; }
        ItemStack tool = p.getMainHandItem();
        if (tool.isDamageableItem() && tool.getMaxDamage() - tool.getDamageValue() <= cfg.miningMinDurability) {
            stopModule(mc, AUTO_MINING, "Auto Mining", "tool is almost broken");
            return;
        }

        double reach = reach(mc);
        Vec3 eye = p.getEyePosition();

        // Keep working on the block being broken until it is gone or out of reach.
        if (miningTarget != null) {
            if (level.getBlockState(miningTarget).isAir()) {
                miningTarget = null;
                miningScanWait = 0;
            } else if (eye.distanceTo(Vec3.atCenterOf(miningTarget)) > reach) {
                mc.gameMode.stopDestroyBlock();
                miningTarget = null;
                miningScanWait = 0;
            } else {
                mc.gameMode.continueDestroyBlock(miningTarget, Direction.UP);
                p.swing(InteractionHand.MAIN_HAND);
                miningStatus = "Active: mining";
                return;
            }
        }

        // Re-scan periodically even while travelling. A newly visible ore takes priority
        // over an older hidden goal, preventing the miner from walking past exposed ore.
        if (miningGoal != null && !wantedOre(level.getBlockState(miningGoal), cfg.miningOres)) miningGoal = null;
        if (miningScanWait > 0) {
            miningScanWait--;
        } else {
            BlockPos candidate = scanForOre(mc, cfg.miningOres, cfg.miningSearchRadius);
            if (candidate != null) {
                boolean candidateVisible = visible(mc, candidate);
                boolean goalVisible = miningGoal != null && visible(mc, miningGoal);
                double candidateDistance = eye.distanceToSqr(Vec3.atCenterOf(candidate));
                double goalDistance = miningGoal == null ? Double.MAX_VALUE
                        : eye.distanceToSqr(Vec3.atCenterOf(miningGoal));
                // A newly exposed ore takes priority; among visible ores, keep the nearest target.
                if (miningGoal == null || (candidateVisible && (!goalVisible
                        || candidateDistance < goalDistance))) {
                    miningGoal = candidate;
                }
            }
            miningScanWait = miningGoal == null ? 6 : 3;
        }

        // Ore in reach: mine it.
        if (miningGoal != null && eye.distanceTo(Vec3.atCenterOf(miningGoal)) <= reach) {
            if (level.getBlockState(miningGoal).getDestroySpeed(level, miningGoal) < 0) {
                miningGoal = null;
                return;
            }
            releaseWalk(mc);
            miningTarget = miningGoal;
            mc.gameMode.startDestroyBlock(miningTarget, Direction.UP);
            p.swing(InteractionHand.MAIN_HAND);
            miningStatus = "Active: mining " + oreName(level.getBlockState(miningTarget));
            return;
        }

        // Never tunnel blindly. Movement is only allowed while a selected ore has
        // been found by the scanner; otherwise remain still and keep searching loaded blocks.
        if (miningGoal == null) {
            releaseWalk(mc);
            miningStatus = "Scanning for selected ores...";
            return;
        }

        BlockPos feet = p.blockPosition();
        int dy = miningGoal.getY() - feet.getY();
        Direction dir = chooseMiningRoute(mc, feet, miningGoal, dy);
        if (dir == null) {
            releaseWalk(mc);
            miningStatus = "No safe route to " + oreName(level.getBlockState(miningGoal)) + "; rescanning";
            miningUnsafeGoals.add(miningGoal.immutable());
            miningGoal = null;
            miningScanWait = 0;
            return;
        }
        miningStatus = "Navigating toward " + oreName(level.getBlockState(miningGoal));

        // Clear only the next step on the selected safe route.
        BlockPos a = feet.relative(dir);
        List<BlockPos> clear = new ArrayList<>(3);
        boolean up = dy > 0;
        if (dy < 0) {
            clear.add(a); clear.add(a.above()); clear.add(a.below());
        } else if (up) {
            clear.add(feet.above(2)); clear.add(a.above()); clear.add(a.above(2));
        } else {
            clear.add(a); clear.add(a.above());
        }

        // Never dig toward fluid or approach exposed lava beside/below the route.
        for (BlockPos c : clear) {
            if (fluidAt(mc, c) || fluidAt(mc, c.relative(dir)) || fluidAt(mc, c.above())
                    || lavaHazardNear(mc, c)) {
                releaseWalk(mc);
                if (miningGoal != null) miningUnsafeGoals.add(miningGoal.immutable());
                miningGoal = null;
                p.setYRot((dir.getClockWise()).toYRot());
                miningScanWait = 0;
                miningStatus = "Active: finding a safe route";
                return;
            }
        }
        BlockPos floor = dy < 0 ? a.below(2) : (up ? a : a.below());
        if (fluidAt(mc, floor) || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) {
            // Do not walk into a drop. Keep Auto Mining enabled and skip this unreachable ore,
            // then continue scanning for another selected ore with a safe route.
            releaseWalk(mc);
            if (miningGoal != null) miningUnsafeGoals.add(miningGoal.immutable());
            miningGoal = null;
            p.setYRot(dir.getClockWise().toYRot());
            miningScanWait = 0;
            miningStatus = "Active: finding a safe route";
            return;
        }

        for (BlockPos c : clear) {
            BlockState st = level.getBlockState(c);
            if (st.isAir()) continue;
            if (st.getDestroySpeed(level, c) < 0) {
                releaseWalk(mc);
                if (miningGoal != null) miningUnsafeGoals.add(miningGoal.immutable());
                miningGoal = null;
                p.setYRot(dir.getClockWise().toYRot());
                miningScanWait = 0;
                miningStatus = "Active: finding another route";
                return;
            }
            releaseWalk(mc);
            p.setYRot(dir.toYRot());
            miningTarget = c;
            mc.gameMode.startDestroyBlock(c, dir.getOpposite());
            p.swing(InteractionHand.MAIN_HAND);
            return;
        }

        // Path is clear: step forward (and jump for a staircase up).
        p.setYRot(dir.toYRot());
        mc.options.keyUp.setDown(true);
        mc.options.keyJump.setDown(up && p.onGround());
        miningWalking = true;
    }

    /**
     * Scores all four horizontal next-steps instead of committing to the dominant
     * X/Z axis. It prefers progress toward the selected ore while rejecting lava,
     * water, drops and unbreakable obstructions. A breakable obstruction is allowed
     * with a small penalty so the existing step miner can clear it safely.
     */
    private static Direction chooseMiningRoute(Minecraft mc, BlockPos feet, BlockPos goal, int dy) {
        Direction best = null;
        double bestScore = Double.MAX_VALUE;
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            BlockPos next = feet.relative(dir);
            List<BlockPos> clear = new ArrayList<>(3);
            boolean up = dy > 0;
            if (dy < 0) {
                clear.add(next); clear.add(next.above()); clear.add(next.below());
            } else if (up) {
                clear.add(feet.above(2)); clear.add(next.above()); clear.add(next.above(2));
            } else {
                clear.add(next); clear.add(next.above());
            }

            boolean unsafe = false;
            double obstructionPenalty = 0;
            for (BlockPos pos : clear) {
                // Route candidates must remain inside client-loaded terrain too.
                if (!mc.level.hasChunkAt(pos) || !mc.level.hasChunkAt(pos.relative(dir))
                        || !mc.level.hasChunkAt(pos.above())) {
                    unsafe = true;
                    break;
                }
                if (fluidAt(mc, pos) || fluidAt(mc, pos.relative(dir)) || fluidAt(mc, pos.above())
                        || lavaHazardNear(mc, pos)) {
                    unsafe = true;
                    break;
                }
                BlockState state = mc.level.getBlockState(pos);
                if (!state.isAir()) {
                    float hardness = state.getDestroySpeed(mc.level, pos);
                    if (hardness < 0) {
                        unsafe = true;
                        break;
                    }
                    obstructionPenalty += 2.5;
                }
            }
            BlockPos floor = dy < 0 ? next.below(2) : (up ? next : next.below());
            if (!mc.level.hasChunkAt(floor) || fluidAt(mc, floor)
                    || !mc.level.getBlockState(floor).isFaceSturdy(mc.level, floor, Direction.UP)) unsafe = true;
            if (unsafe) continue;

            int remainingX = Math.abs(goal.getX() - next.getX());
            int remainingZ = Math.abs(goal.getZ() - next.getZ());
            int remainingY = Math.abs(goal.getY() - next.getY());
            double score = remainingX + remainingZ + remainingY * 1.35 + obstructionPenalty;
            // Small preference for maintaining the current heading to avoid jitter.
            if (dir == Direction.fromYRot(mc.player.getYRot())) score -= 0.15;
            if (score < bestScore) {
                bestScore = score;
                best = dir;
            }
        }
        return best;
    }

    private static String oreName(BlockState s) {
        for (int i = 0; i < ORE_NAMES.length; i++) if (wantedOre(s, 1 << i)) return ORE_NAMES[i];
        return "ore";
    }

    // ------------------------------------------------------------------ crystal assist

    private static int crystalPhase;
    private static int crystalWait;
    private static int crystalSlot;
    private static BlockHitResult crystalHit;
    private static BlockPos crystalPending;
    private static volatile String crystalStatus = "Off";

    private static boolean isCrystalBase(BlockState s) {
        return s.is(Blocks.OBSIDIAN) || s.is(Blocks.BEDROCK);
    }

    private static void resetCrystal(Minecraft mc) {
        // If we are still holding the obsidian we swapped to, go back to the crystal slot.
        if (crystalPhase == 1 || crystalPhase == 2) {
            if (mc.player != null && crystalSlot >= 0 && crystalSlot < 9) mc.player.getInventory().setSelectedSlot(crystalSlot);
        }
        crystalPhase = 0;
        crystalWait = 0;
        crystalHit = null;
        crystalPending = null;
    }

    /**
     * Crystal Assist: hold use (right click) with an end crystal selected and aim at a block that is not
     * obsidian/bedrock. Nebula swaps to the obsidian in your hotbar, places it on that face, swaps back to the
     * crystal and places the crystal on the new obsidian, then repeats while you hold the button. Fixed tick
     * delays, no camera movement, and it never attacks the crystal. Blocks and crystals stay within normal reach.
     */
    private static void tickCrystalAssist(Minecraft mc) {
        if (!enabled(CRYSTAL_ASSIST)) { if (crystalPhase != 0) resetCrystal(mc); crystalStatus = "Off"; return; }
        var p = mc.player;
        var level = mc.level;
        if (p == null || level == null || mc.gameMode == null || mc.getConnection() == null
                || mc.options == null || !p.isAlive() || p.isSpectator() || p.level() != level) {
            if (crystalPhase != 0) resetCrystal(mc);
            crystalStatus = "Waiting for multiplayer session";
            return;
        }
        if (mc.screen != null || !mc.options.keyUse.isDown()) {
            if (crystalPhase != 0) resetCrystal(mc);
            crystalStatus = "Active: hold right click with a crystal";
            return;
        }
        if (crystalWait > 0) { crystalWait--; return; }
        int delay = Math.max(1, NebulaConfig.get().macroStepDelay);
        Inventory inv = p.getInventory();
        switch (crystalPhase) {
            case 0 -> {
                if (!p.getMainHandItem().is(Items.END_CRYSTAL)) { crystalStatus = "Active: hold an end crystal"; return; }
                if (!(mc.hitResult instanceof BlockHitResult bhr) || bhr.getType() != HitResult.Type.BLOCK) return;
                if (isCrystalBase(level.getBlockState(bhr.getBlockPos()))) {
                    crystalStatus = "Active: valid base, normal placing";   // vanilla right click places the crystal
                    return;
                }
                int obsidian = hotbarSlot(inv, Items.OBSIDIAN);
                if (obsidian < 0) { crystalStatus = "No obsidian in the hotbar"; return; }
                BlockPos pending = bhr.getBlockPos().relative(bhr.getDirection());
                if (!level.getBlockState(pending).canBeReplaced()) return;
                if (p.getEyePosition().distanceTo(Vec3.atCenterOf(pending)) > reach(mc)) return;
                crystalHit = bhr;
                crystalPending = pending;
                crystalSlot = inv.getSelectedSlot();
                inv.setSelectedSlot(obsidian);
                crystalPhase = 1;
                crystalWait = delay;
                crystalStatus = "Active: placing obsidian";
            }
            case 1 -> {
                if (!p.getMainHandItem().is(Items.OBSIDIAN) || crystalHit == null) { resetCrystal(mc); return; }
                var placeResult = mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, crystalHit);
                if (!placeResult.consumesAction()) {
                    resetCrystal(mc);
                    crystalStatus = "Waiting: server rejected obsidian placement";
                    return;
                }
                p.swing(InteractionHand.MAIN_HAND);
                crystalPhase = 2;
                crystalWait = delay;
            }
            case 2 -> {
                inv.setSelectedSlot(crystalSlot);
                crystalPhase = 3;
                crystalWait = delay;
            }
            case 3 -> {
                if (crystalPending != null && level.getBlockState(crystalPending).is(Blocks.OBSIDIAN)
                        && p.getMainHandItem().is(Items.END_CRYSTAL)) {
                    Vec3 hit = Vec3.atCenterOf(crystalPending).add(0.0D, 0.5D, 0.0D);
                    var crystalResult = mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND,
                            new BlockHitResult(hit, Direction.UP, crystalPending, false));
                    if (crystalResult.consumesAction()) {
                        p.swing(InteractionHand.MAIN_HAND);
                        crystalStatus = "Active: placed crystal";
                    } else {
                        crystalStatus = "Waiting: server rejected crystal placement";
                    }
                }
                crystalPhase = 0;
                crystalWait = delay;
                crystalHit = null;
                crystalPending = null;
            }
            default -> crystalPhase = 0;
        }
    }


    private static void say(Minecraft mc, String msg) {
        if (mc.player != null) mc.player.displayClientMessage(Component.literal(msg), true);
    }
}
