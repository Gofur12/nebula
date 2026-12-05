package dev.nebula.client.runtime;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Gated Nebula-native runtime for combat, inventory, and defensive modules. */
public final class NebulaPvp {
    private static final Map<String, String> STATUS = new ConcurrentHashMap<>();
    private static boolean failedOnce;
    private static int autoLogTotemPops;
    private static BlockPos antiBedBreakingPos;
    private static int autoAnvilTimer;
    private static Player autoAnvilTarget;
    private static int autoTotemTicks;
    private static boolean autoTotemLocked;
    private static boolean autoLogWaitingForRecovery;
    private static boolean autoTrapPlaced;
    private static Player autoWebTarget;
    private static boolean selfTrapPlaced;
    private static EquipmentSlot autoExpRepairSlot;
    private static int autoExpRepairHotbarSlot = -1;
    private static BlockPos autoCityMiningPos;
    private static float autoCityProgress;
    private static int surroundTimer;
    private static int surroundStartY;
    private static boolean surroundStarted;
    private static LivingEntity criticalTarget;
    private static int criticalWaitTicks;
    private static boolean criticalReplay;
    private static int crystalPhase;
    private static int crystalPreviousSlot = -1;
    private static int crystalSwapWait;
    private static BlockPos crystalPendingBase;
    private NebulaPvp() {}
    public static void initialize() { }
    public static String status(String id) { return STATUS.getOrDefault(id, "Off"); }

    public static void tick(Minecraft mc) {
        PvpUtil.beginTick();
        try {
            tickAnchorAura(mc);
            tickCrystalAura(mc);
            tickKillAura(mc);
            tickBedAura(mc);
            tickBowAimbot(mc);
            tickBowSpam(mc);
            tickAutoTotem(mc);
            tickAutoArmor(mc);
            tickAutoWeapon(mc);
            tickOffhand(mc);
            tickArrowDodge(mc);
            tickAntiAnvil(mc);
            tickAntiBed(mc);
            tickAutoLog(mc);
            tickAutoExp(mc);
            tickAutoTrap(mc);
            tickQuiver(mc);
            tickAutoWeb(mc);
            tickAutoAnvil(mc);
            tickCriticals(mc);
            tickAutoCity(mc);
            tickSelfTrap(mc);
            tickSelfWeb(mc);
            tickSurround(mc);
            tickSelfAnvil(mc);
            tickHoleFiller(mc);
            tickBurrow(mc);
            tickHitboxes(mc);
            for (PvpModules.Mod module : PvpModules.MODULES) {
                String id = module.id();
                if (!PvpUtil.on(id)) STATUS.put(id, "Off");
                else if (!id.equals("anchor_aura") && !id.equals("crystal_aura") && !id.equals("kill_aura") && !id.equals("bed_aura") && !id.equals("bowaimbot") && !id.equals("bowspam") && !id.equals("auto_totem") && !id.equals("arrowdodge") && !id.equals("auto_armor") && !id.equals("auto_weapon") && !id.equals("offhand") && !id.equals("anti_anvil") && !id.equals("anti_bed") && !id.equals("autolog") && !id.equals("autoexp") && !id.equals("auto_trap") && !id.equals("quiver") && !id.equals("auto_web") && !id.equals("auto_anvil") && !id.equals("criticals") && !id.equals("auto_city") && !id.equals("self_trap") && !id.equals("self_web") && !id.equals("surround") && !id.equals("self_anvil") && !id.equals("hole_filler") && !id.equals("burrow") && !id.equals("hitboxes"))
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

    private static BlockPos anchorAuraPos;
    private static int anchorAuraPhase;
    private static int anchorAuraWait;
    private static int anchorAuraAnchorSlot = -1;
    private static int anchorAuraGlowSlot = -1;
    private static int anchorAuraPreviousSlot = -1;

    /** Automated anchor sequence, restricted to dimensions where anchors explode in vanilla. */
    private static void tickAnchorAura(Minecraft mc) {
        final String id = "anchor_aura";
        if (!PvpUtil.on(id)) {
            if (mc.player != null && anchorAuraPreviousSlot >= 0) mc.player.getInventory().setSelectedSlot(anchorAuraPreviousSlot);
            anchorAuraPreviousSlot = -1; anchorAuraPos = null; anchorAuraPhase = 0; anchorAuraWait = 0;
            STATUS.put(id, "Off"); return;
        }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world"); return;
        }
        if (mc.level.dimension() == Level.NETHER) {
            anchorAuraPos = null; anchorAuraPhase = 0;
            STATUS.put(id, "Disabled: anchors are safe in this dimension"); return;
        }
        Inventory inv = mc.player.getInventory();
        if (anchorAuraWait > 0) { anchorAuraWait--; return; }
        if (anchorAuraPhase == 0) {
            LivingEntity target = PvpUtil.nearestLivingTarget(mc, PvpModules.get("anchoraura_radius"), true, true);
            if (target == null) { STATUS.put(id, "Waiting for player or hostile target"); return; }
            anchorAuraAnchorSlot = -1; anchorAuraGlowSlot = -1;
            for (int i=0; i<9; i++) {
                if (inv.getItem(i).is(Items.RESPAWN_ANCHOR)) anchorAuraAnchorSlot = i;
                if (inv.getItem(i).is(Items.GLOWSTONE)) anchorAuraGlowSlot = i;
            }
            if (anchorAuraAnchorSlot < 0 || anchorAuraGlowSlot < 0) {
                STATUS.put(id, "Need respawn anchor and glowstone in hotbar"); return;
            }
            BlockPos origin = target.blockPosition(), best = null;
            double bestTarget = Double.MAX_VALUE;
            for (int dx=-2; dx<=2; dx++) for (int dz=-2; dz<=2; dz++) for (int dy=-1; dy<=1; dy++) {
                BlockPos pos = origin.offset(dx,dy,dz), below = pos.below();
                if (!mc.level.getBlockState(pos).canBeReplaced()
                        || !mc.level.getBlockState(below).isFaceSturdy(mc.level,below,Direction.UP)) continue;
                if (mc.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) > 16.0D) continue;
                if (mc.player.distanceToSqr(Vec3.atCenterOf(pos)) < 20.25D) continue;
                double d = target.distanceToSqr(Vec3.atCenterOf(pos));
                if (d < bestTarget) { bestTarget=d; best=pos; }
            }
            if (best == null) { STATUS.put(id, "No safe anchor position in reach"); return; }
            anchorAuraPos = best;
            anchorAuraPreviousSlot = inv.getSelectedSlot();
            inv.setSelectedSlot(anchorAuraAnchorSlot);
            var placed = mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(best.below()).add(0,0.5,0),Direction.UP,best.below(),false));
            if (!placed.consumesAction()) {
                inv.setSelectedSlot(anchorAuraPreviousSlot); anchorAuraPreviousSlot=-1;
                anchorAuraPos=null; STATUS.put(id,"Anchor placement rejected"); return;
            }
            mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            anchorAuraPhase=1; anchorAuraWait=2; STATUS.put(id,"Automatic: anchor placed"); return;
        }
        if (anchorAuraPos == null || !mc.level.getBlockState(anchorAuraPos).is(net.minecraft.world.level.block.Blocks.RESPAWN_ANCHOR)) {
            if (anchorAuraPreviousSlot>=0) inv.setSelectedSlot(anchorAuraPreviousSlot);
            anchorAuraPreviousSlot=-1; anchorAuraPos=null; anchorAuraPhase=0; STATUS.put(id,"Anchor placement did not persist"); return;
        }
        if (anchorAuraPhase == 1) {
            inv.setSelectedSlot(anchorAuraGlowSlot);
            var charged = mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(anchorAuraPos),Direction.UP,anchorAuraPos,false));
            if (!charged.consumesAction()) {
                if (anchorAuraPreviousSlot>=0) inv.setSelectedSlot(anchorAuraPreviousSlot);
                anchorAuraPreviousSlot=-1; anchorAuraPos=null; anchorAuraPhase=0; STATUS.put(id,"Glowstone charge rejected"); return;
            }
            mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            anchorAuraPhase=2; anchorAuraWait=2; STATUS.put(id,"Automatic: anchor charged"); return;
        }
        if (anchorAuraPhase == 2) {
            int empty=-1;
            for (int i=0; i<9; i++) if (inv.getItem(i).isEmpty()) { empty=i; break; }
            if (empty >= 0) {
                inv.setSelectedSlot(empty);
                var activated = mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(anchorAuraPos),Direction.UP,anchorAuraPos,false));
                if (activated.consumesAction()) mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                else STATUS.put(id,"Detonation interaction rejected");
            } else if (mc.player.getOffhandItem().isEmpty()) {
                var activated = mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.OFF_HAND,
                        new BlockHitResult(Vec3.atCenterOf(anchorAuraPos),Direction.UP,anchorAuraPos,false));
                if (activated.consumesAction()) mc.player.swing(net.minecraft.world.InteractionHand.OFF_HAND);
                else STATUS.put(id,"Detonation interaction rejected");
            } else {
                STATUS.put(id,"Need an empty hotbar slot or empty offhand to activate");
                if (anchorAuraPreviousSlot>=0) inv.setSelectedSlot(anchorAuraPreviousSlot);
                anchorAuraPreviousSlot=-1; anchorAuraPos=null; anchorAuraPhase=0; return;
            }
            if (anchorAuraPreviousSlot>=0) inv.setSelectedSlot(anchorAuraPreviousSlot);
            anchorAuraPreviousSlot=-1; anchorAuraPos=null; anchorAuraPhase=0; anchorAuraWait=8;
            STATUS.put(id,"Automatic anchor activation sent through vanilla interaction");
        }
    }

    /** Crystal placement/break loop with a real held-slot swap phase and CPS limiter. */
    private static void tickCrystalAura(Minecraft mc) {
        final String id = "crystal_aura";
        if (!PvpUtil.on(id)) {
            restoreCrystalSlot(mc);
            STATUS.put(id, "Off");
            return;
        }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            restoreCrystalSlot(mc);
            STATUS.put(id, "Waiting for world");
            return;
        }

        int cps = PvpModules.get("crystalaura_cps");
        int clickInterval = Math.max(1, (20 + Math.max(1, cps) - 1) / Math.max(1, cps));
        if (crystalPhase == 1) {
            if (crystalSwapWait > 0) {
                crystalSwapWait--;
                STATUS.put(id, "Swapped to crystal; waiting " + crystalSwapWait + " tick(s)");
                return;
            }
            if (PvpUtil.cooling(id + "_delay") || !PvpUtil.claim()) {
                STATUS.put(id, "Crystal ready; waiting for click interval");
                return;
            }
            placePendingCrystal(mc, id, clickInterval);
            return;
        }

        double radius = PvpModules.get("crystalaura_radius");
        LivingEntity target = PvpUtil.nearestLivingTarget(mc, radius,
                PvpModules.get("crystalaura_players") != 0,
                PvpModules.get("crystalaura_hostiles") != 0);
        if (target == null) {
            STATUS.put(id, "Waiting for selected target type");
            return;
        }

        for (var entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof net.minecraft.world.entity.boss.enderdragon.EndCrystal crystal)
                    || !crystal.isAlive()) continue;
            if (crystal.distanceToSqr(mc.player) > 16.0D || crystal.distanceToSqr(target) > 16.0D) continue;
            if (PvpUtil.cooling(id + "_delay")) {
                STATUS.put(id, "Crystal in range; waiting for " + cps + " CPS");
                return;
            }
            if (!PvpUtil.claim()) {
                STATUS.put(id, "Waiting for interaction budget");
                return;
            }
            mc.gameMode.attack(mc.player, crystal);
            mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            PvpUtil.cooldown(id + "_delay", clickInterval);
            STATUS.put(id, "Auto-click: breaking nearby crystal (" + cps + " CPS)");
            return;
        }

        Inventory inventory = mc.player.getInventory();
        int crystalSlot = PvpUtil.hotbar(inventory, PvpUtil.CRYSTAL);
        boolean offhand = mc.player.getOffhandItem().is(Items.END_CRYSTAL);
        if (crystalSlot < 0 && !offhand) {
            STATUS.put(id, "Put end crystals in your hotbar or offhand");
            return;
        }
        if (PvpUtil.cooling(id + "_delay")) {
            STATUS.put(id, "Waiting for " + cps + " CPS click interval");
            return;
        }

        BlockPos targetBase = target.blockPosition().below();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = -1; dy <= 0; dy++) {
            BlockPos base = targetBase.offset(dx, dy, dz);
            var state = mc.level.getBlockState(base);
            if (!state.is(net.minecraft.world.level.block.Blocks.OBSIDIAN)
                    && !state.is(net.minecraft.world.level.block.Blocks.BEDROCK)) continue;
            if (!mc.level.getBlockState(base.above()).isAir()
                    || !mc.level.getBlockState(base.above(2)).isAir()) continue;
            if (!mc.level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(base.above()),
                    e -> e != mc.player && e.isAlive()).isEmpty()) continue;
            Vec3 hit = Vec3.atCenterOf(base.above());
            double distance = mc.player.getEyePosition().distanceToSqr(hit);
            if (distance > 16.0D || distance >= bestDistance) continue;
            best = base;
            bestDistance = distance;
        }
        if (best == null) {
            STATUS.put(id, "No valid obsidian/bedrock crystal base in reach");
            return;
        }

        if (!offhand && inventory.getSelectedSlot() != crystalSlot) {
            crystalPreviousSlot = inventory.getSelectedSlot();
            crystalPendingBase = best;
            inventory.setSelectedSlot(crystalSlot);
            crystalSwapWait = PvpModules.get("crystalaura_swap_delay");
            crystalPhase = 1;
            STATUS.put(id, "Swapped to crystal; preparing auto-click");
            return;
        }

        crystalPendingBase = best;
        if (!PvpUtil.claim()) {
            STATUS.put(id, "Waiting for interaction budget");
            return;
        }
        placePendingCrystal(mc, id, clickInterval);
    }

    private static void placePendingCrystal(Minecraft mc, String id, int clickInterval) {
        if (crystalPendingBase == null || mc.player == null || mc.level == null || mc.gameMode == null) {
            restoreCrystalSlot(mc);
            STATUS.put(id, "Crystal placement cancelled");
            return;
        }
        BlockPos base = crystalPendingBase;
        crystalPendingBase = null;
        boolean offhand = mc.player.getOffhandItem().is(Items.END_CRYSTAL);
        var inventory = mc.player.getInventory();
        boolean accepted = false;
        try {
            if (!offhand && !inventory.getSelectedItem().is(Items.END_CRYSTAL)) {
                STATUS.put(id, "Crystal swap failed; crystal is not selected");
                return;
            }
            if (!mc.level.getBlockState(base).is(net.minecraft.world.level.block.Blocks.OBSIDIAN)
                    && !mc.level.getBlockState(base).is(net.minecraft.world.level.block.Blocks.BEDROCK)) {
                STATUS.put(id, "Crystal base changed before click");
                return;
            }
            if (!mc.level.getBlockState(base.above()).isAir()
                    || !mc.level.getBlockState(base.above(2)).isAir()) {
                STATUS.put(id, "Crystal placement space is blocked");
                return;
            }
            Vec3 hit = Vec3.atCenterOf(base).add(0.0D, 0.5D, 0.0D);
            var hand = offhand ? net.minecraft.world.InteractionHand.OFF_HAND
                    : net.minecraft.world.InteractionHand.MAIN_HAND;
            var result = mc.gameMode.useItemOn(mc.player, hand,
                    new BlockHitResult(hit, Direction.UP, base, false));
            accepted = result.consumesAction();
            if (accepted) mc.player.swing(hand);
        } finally {
            restoreCrystalSlot(mc);
        }
        if (accepted) {
            PvpUtil.cooldown(id + "_delay", clickInterval);
            STATUS.put(id, "Auto-click: placing crystal (" + PvpModules.get("crystalaura_cps") + " CPS)");
        } else {
            STATUS.put(id, "Crystal placement rejected by vanilla interaction");
        }
    }

    private static void restoreCrystalSlot(Minecraft mc) {
        if (crystalPreviousSlot >= 0 && mc.player != null) {
            mc.player.getInventory().setSelectedSlot(crystalPreviousSlot);
        }
        crystalPreviousSlot = -1;
        crystalPendingBase = null;
        crystalSwapWait = 0;
        crystalPhase = 0;
    }

    /** Attacks the manually targeted valid entity through the normal vanilla melee path. */
    private static void tickKillAura(Minecraft mc) {
        final String id = "kill_aura";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world");
            return;
        }
        var held = mc.player.getMainHandItem();
        if (!held.is(ItemTags.SWORDS) && !held.is(ItemTags.AXES)) {
            STATUS.put(id, "Hold a sword or axe");
            return;
        }
        if (!(mc.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || !PvpUtil.validTarget(mc.player, target, true, true, false)) {
            STATUS.put(id, "Aim manually at a valid living target");
            return;
        }
        double radius = PvpModules.get("killaura_radius");
        if (target.distanceToSqr(mc.player) > radius * radius) {
            STATUS.put(id, "Target outside melee-assist range");
            return;
        }
        if (mc.player.getAttackStrengthScale(0.5F) < 0.9F) {
            STATUS.put(id, "Target locked; waiting for vanilla attack cooldown");
            return;
        }
        if (!PvpUtil.claim()) {
            STATUS.put(id, "Target locked; action budget used this tick");
            return;
        }
        // Use the normal client attack path: vanilla reach, cooldown, hit logic,
        // AutoWeapon hook, and serverbound attack packet remain authoritative.
        mc.gameMode.attack(mc.player, target);
        mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        STATUS.put(id, "Automatic vanilla melee attack");
    }

    /** Bed threat warning only; never mines, places, or interacts with beds. */
    private static void tickBedAura(Minecraft mc) {
        final String id = "bed_aura";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world");
            return;
        }
        double radius = PvpModules.get("bedaura_radius");
        BlockPos center = mc.player.blockPosition();
        BlockPos found = null;
        for (int dx = -((int) radius); dx <= (int) radius && found == null; dx++) {
            for (int dy = -2; dy <= 2 && found == null; dy++) {
                for (int dz = -((int) radius); dz <= (int) radius; dz++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (pos.distToCenterSqr(mc.player.position()) > radius * radius) continue;
                    if (mc.level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.RED_BED)
                            || mc.level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.BLUE_BED)
                            || mc.level.getBlockState(pos).getBlock() instanceof BedBlock) {
                        found = pos;
                        break;
                    }
                }
            }
        }
        if (found == null) {
            STATUS.put(id, "No bed detected nearby");
            return;
        }
        STATUS.put(id, "Bed detected nearby; inspect manually");
        if (!PvpUtil.cooling(id + "_alert")) {
            mc.player.displayClientMessage(Component.literal(
                    "Nebula: bed detected nearby — inspect manually"), true);
            PvpUtil.cooldown(id + "_alert", 40);
        }
    }

    /** Calculates a lead-compensated aim and applies it as visible player rotation. */
    private static void tickBowAimbot(Minecraft mc) {
        final String id = "bowaimbot";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world");
            return;
        }
        var held = mc.player.getMainHandItem();
        if (!held.is(Items.BOW) && !held.is(Items.CROSSBOW)) {
            STATUS.put(id, "Hold a bow or crossbow");
            return;
        }
        if (!mc.options.keyUse.isDown()) {
            STATUS.put(id, "Hold right-click to aim");
            return;
        }
        boolean targetPlayers = PvpModules.get("bowaimbot_players") != 0;
        boolean targetHostiles = PvpModules.get("bowaimbot_hostiles") != 0;
        LivingEntity target = PvpUtil.nearestLivingTarget(mc, PvpModules.get("bowaimbot_radius"), targetPlayers, targetHostiles);
        if (target == null) {
            STATUS.put(id, "No selected target type in range");
            return;
        }

        // Aim at the target's center and lead by the projectile's estimated flight time.
        Vec3 eye = mc.player.getEyePosition();
        Vec3 targetPoint = target.position().add(0, target.getBbHeight() * 0.55, 0);
        double speed;
        if (held.is(Items.BOW)) {
            float charge = net.minecraft.world.item.BowItem.getPowerForTime(mc.player.getTicksUsingItem());
            speed = Math.max(0.1, charge * 3.0);
        } else {
            speed = 3.15;
        }
        double distance = eye.distanceTo(targetPoint);
        double flightTicks = distance / speed;
        targetPoint = targetPoint.add(target.getDeltaMovement().scale(Math.min(flightTicks, 20.0)));
        double dx = targetPoint.x - eye.x;
        double dy = targetPoint.y - eye.y;
        double dz = targetPoint.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double gravity = 0.05;
        double speed2 = speed * speed;
        double discriminant = speed2 * speed2 - gravity * (gravity * horizontal * horizontal
                + 2.0 * dy * speed2);
        float pitch;
        if (horizontal < 1.0E-4 || discriminant < 0.0) {
            pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
        } else {
            double tangent = (speed2 - Math.sqrt(discriminant)) / (gravity * horizontal);
            pitch = (float) -Math.toDegrees(Math.atan(tangent));
        }
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        // Apply ordinary visible player rotation; vanilla handles normal look synchronization.
        mc.player.setYRot(yaw);
        mc.player.setXRot(pitch);
        mc.player.setYHeadRot(yaw);
        mc.player.setYBodyRot(yaw);
        STATUS.put(id, "Aiming at " + target.getName().getString());
    }

    /** Repeats ordinary vanilla bow/crossbow use; no packet spoofing or forced aiming. */
    private static int bowSpamCrossbowTicks;

    private static void tickBowSpam(Minecraft mc) {
        final String id = "bowspam";
        if (!PvpUtil.on(id)) {
            mc.options.keyUse.setDown(false);
            bowSpamCrossbowTicks = 0;
            STATUS.put(id, "Off");
            return;
        }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            mc.options.keyUse.setDown(false);
            STATUS.put(id, "Waiting for world");
            return;
        }

        var held = mc.player.getMainHandItem();
        boolean holdingBow = held.is(Items.BOW);
        boolean holdingCrossbow = held.is(Items.CROSSBOW);
        boolean onlyRightClick = PvpModules.get("bowspam_only_right_click") != 0;
        if (onlyRightClick && !mc.options.keyUse.isDown()) {
            mc.options.keyUse.setDown(false);
            STATUS.put(id, "Hold right-click to activate");
            return;
        }

        if (PvpModules.get("bowspam_crossbows") != 0 && holdingCrossbow
                && net.minecraft.world.item.CrossbowItem.isCharged(held)) {
            int delay = PvpModules.get("bowspam_crossbow_delay");
            if (bowSpamCrossbowTicks++ >= delay) {
                mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
                bowSpamCrossbowTicks = 0;
                STATUS.put(id, "Fired loaded crossbow");
            } else STATUS.put(id, "Waiting for crossbow delay");
            return;
        }
        bowSpamCrossbowTicks = 0;

        if (!holdingBow) {
            mc.options.keyUse.setDown(false);
            STATUS.put(id, holdingCrossbow ? "Crossbow is not loaded" : "Hold a bow");
            return;
        }
        boolean hasArrow = mc.player.getAbilities().instabuild;
        Inventory inventory = mc.player.getInventory();
        for (int slot = 0; slot < 36 && !hasArrow; slot++) {
            if (inventory.getItem(slot).is(ItemTags.ARROWS)) hasArrow = true;
        }
        if (!hasArrow) {
            mc.options.keyUse.setDown(false);
            STATUS.put(id, "No arrows available");
            return;
        }

        int charge = PvpModules.get("bowspam_charge");
        if (mc.player.isUsingItem() && mc.player.getUseItem().is(Items.BOW)) {
            if (mc.player.getTicksUsingItem() >= charge) {
                mc.options.keyUse.setDown(false);
                mc.gameMode.releaseUsingItem(mc.player);
                STATUS.put(id, "Released bow shot");
            } else {
                mc.options.keyUse.setDown(true);
                STATUS.put(id, "Charging bow");
            }
        } else {
            // A KeyMapping#setDown(true) only changes the held-state; it does not
            // generate the click edge that vanilla uses to begin item use.
            // Start the normal client interaction explicitly so the bow actually draws.
            mc.options.keyUse.setDown(true);
            mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            STATUS.put(id, "Starting bow draw");
        }
    }

    private static void tickAutoTotem(Minecraft mc) {
        final String id = "auto_totem";
        if (!PvpUtil.on(id)) {
            autoTotemLocked = false;
            autoTotemTicks = 0;
            STATUS.put(id, "Off");
            return;
        }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            STATUS.put(id, "Waiting for inventory access"); return;
        }

        Inventory inventory = mc.player.getInventory();
        boolean inventoryHasTotem = false;
        for (int slot = 0; slot < 36; slot++) {
            if (inventory.getItem(slot).is(Items.TOTEM_OF_UNDYING)) {
                inventoryHasTotem = true;
                break;
            }
        }
        if (!inventoryHasTotem && !mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
            autoTotemLocked = false;
            STATUS.put(id, "No totems available");
            return;
        }

        // Source module evaluates on its own tick counter, not a cooldown started only after swapping.
        int delay = PvpModules.get("autototem_delay");
        if (autoTotemTicks < delay) {
            autoTotemTicks++;
            STATUS.put(id, "Evaluation delay");
            return;
        }
        autoTotemTicks = 0;

        boolean strict = PvpModules.get("autototem_mode") == 1;
        boolean lowHealth = mc.player.getHealth() + mc.player.getAbsorptionAmount()
                <= PvpModules.get("autototem_health");
        boolean elytraDanger = PvpModules.get("autototem_elytra") != 0
                && mc.player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
                && mc.player.isFallFlying();
        double predictedFallDistance = mc.player.fallDistance;
        if (mc.player.getDeltaMovement().y < -0.5) {
            predictedFallDistance += (mc.player.getDeltaMovement().y * mc.player.getDeltaMovement().y) / 0.16;
        }
        // Vanilla fall damage starts above three blocks. Smart mode compares the
        // predicted health after that damage against its configured health threshold.
        double predictedFallDamage = PvpModules.get("autototem_fall") != 0
                ? Math.max(0.0, Math.ceil(predictedFallDistance - 3.0)) : 0.0;
        boolean fallDanger = predictedFallDamage > 0.0
                && mc.player.getHealth() + mc.player.getAbsorptionAmount() - predictedFallDamage
                    <= PvpModules.get("autototem_health");
        float predictedExplosionDamage = 0.0F;
        if (PvpModules.get("autototem_explosion") != 0) {
            for (var entity : mc.level.entitiesForRendering()) {
                float power = entity.getType() == EntityType.END_CRYSTAL ? 6.0F
                        : entity.getType() == EntityType.TNT ? 4.0F : 0.0F;
                if (power > 0.0F) {
                    predictedExplosionDamage = Math.max(predictedExplosionDamage,
                            PvpUtil.estimate(entity.position(), mc.player, power));
                }
            }

            BlockPos center = mc.player.blockPosition();
            boolean bedsExplode = PvpUtil.explosiveBeds(mc);
            boolean anchorsExplode = PvpUtil.explosiveAnchors(mc);
            if (bedsExplode || anchorsExplode) {
                // Meteor scans a six-block cube around the player for beds.
                for (int x = -6; x <= 6; x++) {
                    for (int y = -6; y <= 6; y++) {
                        for (int z = -6; z <= 6; z++) {
                            BlockPos pos = center.offset(x, y, z);
                            var state = mc.level.getBlockState(pos);
                            boolean explosiveBed = bedsExplode && state.getBlock() instanceof BedBlock;
                            boolean explosiveAnchor = anchorsExplode
                                    && state.is(net.minecraft.world.level.block.Blocks.RESPAWN_ANCHOR);
                            if (!explosiveBed && !explosiveAnchor) continue;
                            predictedExplosionDamage = Math.max(predictedExplosionDamage,
                                    PvpUtil.estimate(Vec3.atCenterOf(pos), mc.player, 5.0F));
                        }
                    }
                }
            }
        }
        boolean explosionDanger = predictedExplosionDamage > 0.0F
                && mc.player.getHealth() + mc.player.getAbsorptionAmount() - predictedExplosionDamage
                    <= PvpModules.get("autototem_health");
        // Meteor's possibleHealthReductions also considers nearby non-friend melee threats.
        boolean meleeDanger = false;
        for (Player attacker : mc.level.players()) {
            // Meteor's possibleHealthReductions only treats nearby players holding swords
            // as an imminent melee threat; empty hands and other weapon types are ignored.
            if (attacker == mc.player || PvpUtil.isFriend(attacker)
                    || !attacker.getMainHandItem().is(ItemTags.SWORDS)
                    || attacker.distanceTo(mc.player) > 5.0F) continue;
            double meleeDamage = autoLogAttackDamage(mc, attacker, mc.player);
            if (meleeDamage > 0.0D
                    && mc.player.getHealth() + mc.player.getAbsorptionAmount() - meleeDamage
                        <= PvpModules.get("autototem_health")) {
                meleeDanger = true;
                break;
            }
        }
        autoTotemLocked = strict || lowHealth || elytraDanger || fallDanger || explosionDanger || meleeDanger;
        if (!autoTotemLocked) {
            STATUS.put(id, "Smart mode: no immediate totem trigger");
            return;
        }
        if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
            STATUS.put(id, "Totem equipped");
            return;
        }
        if (PvpModules.get("autototem_replace") == 0 && !mc.player.getOffhandItem().isEmpty()) {
            STATUS.put(id, "Offhand occupied");
            return;
        }
        if (!PvpUtil.claim()) { STATUS.put(id, "Waiting for action slot"); return; }
        if (PvpUtil.swapToOffhand(mc, PvpUtil.TOTEM)) {
            STATUS.put(id, "Totem equipped");
        } else STATUS.put(id, "No totem in inventory");
    }

    private static void tickAutoArmor(Minecraft mc) {
        final String id = "auto_armor";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.gameMode == null || mc.screen != null || mc.level == null) {
            STATUS.put(id, "Waiting for inventory access"); return;
        }
        // Do not start a multi-click armor swap while the inventory cursor carries
        // an item; otherwise the first pickup could merge with or displace that stack.
        if (!mc.player.inventoryMenu.getCarried().isEmpty()) {
            STATUS.put(id, "Waiting for empty inventory cursor");
            return;
        }
        if (PvpUtil.cooling(id)) { STATUS.put(id, "Equip cooldown"); return; }

        Inventory inv = mc.player.getInventory();
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int[] menuSlots = {5, 6, 7, 8};
        int selectedInventorySlot = -1;
        int selectedArmorMenuSlot = -1;
        int selectedScore = -1;
        int selectedCurrentScore = -1;
        int selectedSortScore = Integer.MAX_VALUE;
        int selectedOrder = Integer.MAX_VALUE;
        int brokenArmorMenuSlot = -1;
        int brokenArmorInventorySlot = -1;

        for (int n = 0; n < slots.length; n++) {
            EquipmentSlot equipment = slots[n];
            var worn = mc.player.getItemBySlot(equipment);
            if (equipment == EquipmentSlot.CHEST && PvpModules.get("autoarmor_ignore_elytra") != 0
                    && worn.is(Items.ELYTRA)) continue;

            int wornScore = hasBindingCurse(mc, worn) ? Integer.MAX_VALUE
                    : armorScore(mc, worn, equipment) - 2 * armorEnchantLevel(mc, worn,
                        net.minecraft.world.item.enchantment.Enchantments.FROST_WALKER);
            int remainingDurability = worn.isDamageableItem()
                    ? worn.getMaxDamage() - worn.getDamageValue() : Integer.MAX_VALUE;
            boolean nearlyBroken = PvpModules.get("autoarmor_anti_break") != 0
                    && worn.isDamageableItem() && remainingDurability <= 10
                    && !hasBindingCurse(mc, worn);
            if (nearlyBroken) {
                wornScore = -1;
                if (brokenArmorMenuSlot < 0) {
                    for (int i = 0; i < 36; i++) {
                        if (inv.getItem(i).isEmpty()) {
                            brokenArmorMenuSlot = menuSlots[n];
                            brokenArmorInventorySlot = i < 9 ? 36 + i : i;
                            break;
                        }
                    }
                }
            }

            int pieceBestSlot = -1;
            int pieceBestScore = -1;
            for (int i = 0; i < 36; i++) {
                var stack = inv.getItem(i);
                if (stack.isEmpty() || !isArmorFor(stack, equipment)) continue;
                if (PvpModules.get("autoarmor_avoid_bad_enchants") != 0
                        && hasAvoidedArmorEnchant(mc, stack)) continue;
                if (PvpModules.get("autoarmor_anti_break") != 0 && stack.isDamageableItem()
                        && stack.getMaxDamage() - stack.getDamageValue() <= 10) continue;
                int score = armorScore(mc, stack, equipment);
                if (score > pieceBestScore) {
                    pieceBestScore = score;
                    pieceBestSlot = i;
                }
            }

            // Meteor sorts armor pieces by their best candidate score (ascending), with
            // nearly-broken equipped pieces promoted to the front by a -1 sort score.
            int sortScore = nearlyBroken ? -1 : pieceBestScore;
            if (pieceBestSlot >= 0 && pieceBestScore > wornScore
                    && (sortScore < selectedSortScore
                        || (sortScore == selectedSortScore && n < selectedOrder))) {
                selectedSortScore = sortScore;
                selectedOrder = n;
                selectedInventorySlot = pieceBestSlot;
                selectedArmorMenuSlot = menuSlots[n];
                selectedScore = pieceBestScore;
                selectedCurrentScore = wornScore;
            }
        }

        // Meteor sorts nearly-broken equipped pieces ahead of ordinary upgrades.
        // If no replacement for that piece is available, move it out before upgrading
        // a different slot; if its own replacement is best, equip that replacement first.
        if (brokenArmorMenuSlot >= 0 && brokenArmorInventorySlot >= 0
                && (selectedInventorySlot < 0 || selectedSortScore > -1) && PvpUtil.claim()) {
            int container = mc.player.inventoryMenu.containerId;
            mc.gameMode.handleInventoryMouseClick(container, brokenArmorMenuSlot, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(container, brokenArmorInventorySlot, 0, ClickType.PICKUP, mc.player);
            PvpUtil.cooldown(id, PvpModules.get("autoarmor_delay"));
            STATUS.put(id, "Moved nearly broken armor to inventory");
            return;
        }
        if (selectedInventorySlot < 0) {
            STATUS.put(id, "Armor is already best available");
            return;
        }
        if (!PvpUtil.claim()) { STATUS.put(id, "Waiting for action slot"); return; }
        int sourceMenuSlot = selectedInventorySlot < 9 ? 36 + selectedInventorySlot : selectedInventorySlot;
        int container = mc.player.inventoryMenu.containerId;
        mc.gameMode.handleInventoryMouseClick(container, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
        mc.gameMode.handleInventoryMouseClick(container, selectedArmorMenuSlot, 0, ClickType.PICKUP, mc.player);
        mc.gameMode.handleInventoryMouseClick(container, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
        PvpUtil.cooldown(id, PvpModules.get("autoarmor_delay"));
        STATUS.put(id, "Equipped better armor (" + selectedScore + " vs " + selectedCurrentScore + ")");
    }

    private static boolean isArmorFor(net.minecraft.world.item.ItemStack stack, EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> stack.is(ItemTags.HEAD_ARMOR);
            case CHEST -> stack.is(ItemTags.CHEST_ARMOR) && !stack.is(Items.ELYTRA);
            case LEGS -> stack.is(ItemTags.LEG_ARMOR);
            case FEET -> stack.is(ItemTags.FOOT_ARMOR);
            default -> false;
        };
    }

    /** Material-tier comparison is deterministic and deliberately avoids hidden attack calculations. */
    private static boolean hasBindingCurse(Minecraft mc, net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty()) return false;
        var enchantments = mc.level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        return stack.getEnchantments().getLevel(enchantments.getOrThrow(
                net.minecraft.world.item.enchantment.Enchantments.BINDING_CURSE)) > 0;
    }

    private static boolean hasAvoidedArmorEnchant(Minecraft mc, net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty()) return false;
        var enchantments = mc.level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        var applied = stack.getEnchantments();
        return applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.BINDING_CURSE)) > 0
                || applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.FROST_WALKER)) > 0;
    }

    private static int armorEnchantLevel(Minecraft mc, net.minecraft.world.item.ItemStack stack,
                                          net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key) {
        if (stack.isEmpty() || mc.level == null) return 0;
        var enchantments = mc.level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        return stack.getEnchantments().getLevel(enchantments.getOrThrow(key));
    }

    private static int armorScore(Minecraft mc, net.minecraft.world.item.ItemStack stack, EquipmentSlot equipment) {
        if (stack.isEmpty()) return 0;
        var enchantments = mc.level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        var applied = stack.getEnchantments();
        int score = 0;
        int preferred = PvpModules.get("autoarmor_preferred_protection");
        if (equipment == EquipmentSlot.LEGS && PvpModules.get("autoarmor_blast_leggings") != 0) preferred = 1;
        var preferredKey = switch (preferred) {
            case 1 -> net.minecraft.world.item.enchantment.Enchantments.BLAST_PROTECTION;
            case 2 -> net.minecraft.world.item.enchantment.Enchantments.FIRE_PROTECTION;
            case 3 -> net.minecraft.world.item.enchantment.Enchantments.PROJECTILE_PROTECTION;
            default -> net.minecraft.world.item.enchantment.Enchantments.PROTECTION;
        };
        score += 3 * applied.getLevel(enchantments.getOrThrow(preferredKey));
        score += applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PROTECTION));
        score += applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.BLAST_PROTECTION));
        score += applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.FIRE_PROTECTION));
        score += applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PROJECTILE_PROTECTION));
        score += applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING));
        score += 2 * applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.MENDING));

        // Match the source module: include real armor and toughness attributes, not material-tier guesses.
        if (stack.has(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS)) {
            var component = stack.get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS);
            for (var entry : component.modifiers()) {
                if (entry.attribute() == net.minecraft.world.entity.ai.attributes.Attributes.ARMOR
                        || entry.attribute() == net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS) {
                    double amount = entry.modifier().amount();
                    score += (int) switch (entry.modifier().operation()) {
                        case ADD_VALUE -> amount;
                        case ADD_MULTIPLIED_BASE -> amount * mc.player.getAttributeBaseValue(entry.attribute());
                        case ADD_MULTIPLIED_TOTAL -> amount * score;
                    };
                }
            }
        }
        return score;
    }

    private static int materialTier(String itemPath) {
        if (itemPath.contains("netherite")) return 7;
        if (itemPath.contains("diamond")) return 6;
        if (itemPath.contains("iron")) return 5;
        if (itemPath.contains("chainmail")) return 4;
        if (itemPath.contains("golden")) return 3;
        if (itemPath.contains("turtle")) return 3;
        if (itemPath.contains("leather")) return 2;
        return 1;
    }

    /** AutoWeapon runs on the user's attack event, matching the source module's trigger. */
    private static void tickAutoWeapon(Minecraft mc) {
        final String id = "auto_weapon";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.screen != null) {
            STATUS.put(id, "Waiting for attack"); return;
        }
        STATUS.put(id, "Ready; weapon selection runs when you attack");
    }

    /** Called immediately before vanilla sends the player's attack action. */
    public static void onAttackEntity(Player attacker, net.minecraft.world.entity.Entity entity) {
        Minecraft mc = Minecraft.getInstance();
        final String id = "auto_weapon";
        if (!PvpUtil.on(id) || mc.player == null || attacker != mc.player
                || mc.level == null || mc.screen != null
                || !(entity instanceof LivingEntity target) || !target.isAlive()) return;

        Inventory inv = mc.player.getInventory();
        int swordSlot = inv.getSelectedSlot();
        int axeSlot = inv.getSelectedSlot();
        double swordDamage = 0.0;
        double axeDamage = 0.0;
        for (int i = 0; i < 9; i++) {
            var stack = inv.getItem(i);
            if (stack.isEmpty()) continue;
            if (PvpModules.get("autoweapon_anti_break") != 0 && stack.isDamageableItem()
                    && stack.getMaxDamage() - stack.getDamageValue() <= 10) continue;
            double damage = weaponDamage(mc, stack, target);
            if (stack.is(ItemTags.SWORDS) && damage > swordDamage) {
                swordDamage = damage;
                swordSlot = i;
            } else if (stack.is(ItemTags.AXES) && damage > axeDamage) {
                axeDamage = damage;
                axeSlot = i;
            }
        }

        int preferred = PvpModules.get("autoweapon_preferred");
        double threshold = PvpModules.get("autoweapon_threshold");
        int selected = inv.getSelectedSlot();
        int desired = selected;
        if (preferred == 0) {
            if (threshold > axeDamage - swordDamage) desired = swordSlot;
            else if (threshold < axeDamage - swordDamage) desired = axeSlot;
        } else {
            if (threshold > swordDamage - axeDamage) desired = axeSlot;
            else if (threshold < swordDamage - axeDamage) desired = swordSlot;
        }
        if (desired >= 0 && desired < 9 && desired != selected) {
            inv.setSelectedSlot(desired);
            STATUS.put(id, "Selected weapon for attack");
        } else {
            STATUS.put(id, "Current weapon retained for attack");
        }
    }

    private static double weaponDamage(Minecraft mc, net.minecraft.world.item.ItemStack stack, LivingEntity target) {
        double base = mc.player.getAttributeBaseValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        double additive = 0.0;
        double multipliedBase = 0.0;
        double multipliedTotal = 0.0;
        if (stack.has(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS)) {
            var component = stack.get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS);
            for (var entry : component.modifiers()) {
                if (entry.attribute() != net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) continue;
                double amount = entry.modifier().amount();
                switch (entry.modifier().operation()) {
                    case ADD_VALUE -> additive += amount;
                    case ADD_MULTIPLIED_BASE -> multipliedBase += amount;
                    case ADD_MULTIPLIED_TOTAL -> multipliedTotal += amount;
                }
            }
        }
        double damage = base + additive + base * multipliedBase;
        damage += damage * multipliedTotal;
        var lookup = mc.level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        var applied = stack.getEnchantments();
        int sharpness = applied.getLevel(lookup.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS));
        if (sharpness > 0) damage += 0.5 * sharpness + 0.5;
        int smite = applied.getLevel(lookup.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SMITE));
        if (smite > 0 && target.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD)) damage += 2.5 * smite;
        int bane = applied.getLevel(lookup.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.BANE_OF_ARTHROPODS));
        if (bane > 0 && target.getType().is(net.minecraft.tags.EntityTypeTags.ARTHROPOD)) damage += 2.5 * bane;

        // Meteor's damage utility compares expected damage against the target, not raw
        // weapon attributes alone. Apply vanilla armor/toughness mitigation so AutoWeapon
        // does not choose a weapon solely because its unmitigated base damage is higher.
        float armor = (float) target.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        float toughness = (float) target.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
        float divisor = 2.0F + toughness / 4.0F;
        float effectiveArmor = net.minecraft.util.Mth.clamp(
                armor - (float) damage / divisor, armor * 0.2F, 20.0F);
        damage *= 1.0F - effectiveArmor / 25.0F;
        return damage;
    }

    private static int weaponScore(Minecraft mc, net.minecraft.world.item.ItemStack stack) {
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        int tier = materialTier(path);
        int remaining = stack.isDamageableItem()
                ? Math.max(0, stack.getMaxDamage() - stack.getDamageValue()) : 1000;
        var enchantments = mc.level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        var applied = stack.getEnchantments();
        int damageEnchant = Math.max(
                applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS)),
                Math.max(
                    applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SMITE)),
                    applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.BANE_OF_ARTHROPODS))));
        int utilityEnchant = applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT)) * 2
                + applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.KNOCKBACK))
                + applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING))
                + applied.getLevel(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.MENDING)) * 2;
        return tier * 100000 + damageEnchant * 1000 + utilityEnchant * 100 + Math.min(999, remaining);
    }


    /** Keeps one configured utility item in the offhand; AutoTotem always has priority. */
    private static void tickOffhand(Minecraft mc) {
        final String id = "offhand";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (PvpUtil.on("auto_totem") && autoTotemLocked) {
            STATUS.put(id, "Paused: AutoTotem is protecting the offhand");
            return;
        }
        if (mc.player == null || mc.gameMode == null || mc.screen != null) {
            STATUS.put(id, "Waiting for inventory access");
            return;
        }
        int choice = PvpModules.get("offhand_item");
        net.minecraft.world.item.Item preferred = switch (choice) {
            case 1 -> Items.TOTEM_OF_UNDYING;
            case 2 -> Items.SHIELD;
            case 3 -> Items.ENCHANTED_GOLDEN_APPLE;
            default -> Items.END_CRYSTAL;
        };
        if (mc.player.getOffhandItem().is(preferred)) {
            STATUS.put(id, "Holding " + BuiltInRegistries.ITEM.getKey(preferred).getPath());
            return;
        }
        if (PvpUtil.cooling(id)) { STATUS.put(id, "Swap cooldown"); return; }
        if (!PvpUtil.claim()) { STATUS.put(id, "Waiting for action slot"); return; }
        if (PvpUtil.swapToOffhand(mc, stack -> stack.is(preferred))) {
            PvpUtil.cooldown(id, PvpModules.get("offhand_delay"));
            STATUS.put(id, "Holding " + BuiltInRegistries.ITEM.getKey(preferred).getPath());
        } else STATUS.put(id, "Preferred item not found");
    }


    /** Straight-line trajectory warning only; it never moves the player or sends movement packets. */
    private static void tickArrowDodge(Minecraft mc) {
        final String id = "arrowdodge";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null) { STATUS.put(id, "Waiting for world"); return; }

        double distance = PvpModules.get("arrowdodge_radius");
        int horizon = PvpModules.get("arrowdodge_horizon");
        boolean allProjectiles = PvpModules.get("arrowdodge_all_projectiles") != 0;
        boolean ignoreOwn = PvpModules.get("arrowdodge_ignore_own") != 0;
        Vec3 playerPoint = mc.player.position().add(0.0, mc.player.getBbHeight() * 0.55, 0.0);
        Vec3 playerVelocity = mc.player.getDeltaMovement();
        List<List<Vec3>> trajectories = new ArrayList<>();
        for (var entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Projectile projectile) || !projectile.isAlive()) continue;
            if (!allProjectiles && entity.getType() != EntityType.ARROW
                    && entity.getType() != EntityType.SPECTRAL_ARROW) continue;
            if (ignoreOwn && projectile.getOwner() != null
                    && projectile.getOwner().getUUID().equals(mc.player.getUUID())) continue;
            List<Vec3> path = simulateArrowDodgePath(projectile, horizon);
            boolean threatens = false;
            for (int tick = 0; tick < path.size(); tick++) {
                Vec3 predictedPlayer = playerPoint.add(playerVelocity.scale(tick));
                if (path.get(tick).distanceTo(predictedPlayer) <= distance
                        || path.get(tick).distanceTo(predictedPlayer.add(0, mc.player.getBbHeight() * 0.45, 0)) <= distance) {
                    threatens = true;
                    break;
                }
            }
            if (threatens) trajectories.add(path);
        }

        if (trajectories.isEmpty()) {
            STATUS.put(id, "Clear");
            return;
        }

        // Evaluate escape positions against each simulated projectile trajectory.
        Vec3[] directions = {
                new Vec3(1, 0, 1), new Vec3(0, 0, 1), new Vec3(-1, 0, 1),
                new Vec3(1, 0, 0), new Vec3(-1, 0, 0), new Vec3(1, 0, -1),
                new Vec3(0, 0, -1), new Vec3(-1, 0, -1)
        };
        double speed = PvpModules.get("arrowdodge_speed") / 10.0;
        boolean groundCheck = PvpModules.get("arrowdodge_ground_check") != 0;
        boolean moved = false;
        for (Vec3 direction : directions) {
            Vec3 velocity = direction.scale(speed);
            Vec3 destination = mc.player.position().add(velocity);
            BlockPos feet = BlockPos.containing(destination);
            BlockPos head = feet.above();
            BlockPos floor = feet.below();
            if (!mc.level.getBlockState(feet).getCollisionShape(mc.level, feet).isEmpty()
                    || !mc.level.getBlockState(head).getCollisionShape(mc.level, head).isEmpty()) continue;
            if (groundCheck && mc.level.getBlockState(floor).getCollisionShape(mc.level, floor).isEmpty()) continue;

            Vec3 candidateFeet = destination;
            Vec3 candidateHead = destination.add(0, mc.player.getBbHeight(), 0);
            boolean safe = true;
            for (List<Vec3> path : trajectories) {
                for (Vec3 future : path) {
                    if (future.distanceTo(candidateFeet) <= distance
                            || future.distanceTo(candidateHead) <= distance) {
                        safe = false;
                        break;
                    }
                }
                if (!safe) break;
            }
            if (!safe) continue;
            mc.player.setDeltaMovement(velocity.x, mc.player.getDeltaMovement().y, velocity.z);
            moved = true;
            break;
        }

        STATUS.put(id, moved ? "Dodging incoming projectile" : "Incoming projectile; no safe grounded path");
        if (!PvpUtil.cooling("arrowdodge_alert")) {
            mc.player.displayClientMessage(Component.literal(moved
                    ? "Nebula: dodging incoming projectile"
                    : "Nebula: incoming projectile"), true);
            PvpUtil.cooldown("arrowdodge_alert", 20);
        }
    }

    /** Predicts projectile positions with vanilla-style drag and gravity without mutating the live entity. */
    private static List<Vec3> simulateArrowDodgePath(Projectile projectile, int horizon) {
        List<Vec3> path = new ArrayList<>(horizon + 1);
        Vec3 position = projectile.position();
        Vec3 velocity = projectile.getDeltaMovement();
        boolean arrow = projectile.getType() == EntityType.ARROW
                || projectile.getType() == EntityType.SPECTRAL_ARROW;
        boolean lightThrown = projectile.getType() == EntityType.SNOWBALL
                || projectile.getType() == EntityType.EGG
                || projectile.getType() == EntityType.ENDER_PEARL;
        double gravity = arrow ? 0.05 : lightThrown ? 0.03 : 0.05;
        for (int tick = 0; tick <= horizon; tick++) {
            path.add(position);
            position = position.add(velocity);
            velocity = velocity.scale(0.99);
            if (!projectile.isNoGravity()) velocity = velocity.add(0, -gravity, 0);
        }
        return path;
    }

    /** Places obsidian beneath an anvil above the player, matching the source module behavior. */
    private static void tickAntiAnvil(Minecraft mc) {
        final String id = "anti_anvil";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world");
            return;
        }

        // Respect the configured vertical scan radius, capped by vanilla reach.
        int configuredRange = PvpModules.get("antianvil_radius");
        int scanLimit = Math.min(configuredRange, (int) Math.floor(mc.player.blockInteractionRange()));
        BlockPos feet = mc.player.blockPosition();
        boolean foundCandidate = false;
        for (int i = 0; i <= scanLimit; i++) {
            BlockPos anvil = feet.above(i + 3);
            BlockPos support = anvil.below();
            if (!mc.level.getBlockState(anvil).is(net.minecraft.world.level.block.Blocks.ANVIL)
                    || !mc.level.getBlockState(support).isAir()) continue;
            foundCandidate = true;
            if (!PvpUtil.claim()) {
                STATUS.put(id, "Overhead anvil found; waiting for action slot");
                return;
            }
            if (PvpUtil.place(mc, support, stack -> stack.is(Items.OBSIDIAN))) {
                STATUS.put(id, "Obsidian placed below overhead anvil");
                return;
            }
            // Match the source scan behavior: an unreachable first candidate must
            // not prevent trying another overhead anvil within interaction range.
        }
        STATUS.put(id, foundCandidate ? "Anvil found; no reachable Obsidian placement"
                : "No overhead anvil requiring support");
    }

    /** Places string at configured player hitbox levels and starts breaking a bed directly overhead. */
    private static void tickAntiBed(Minecraft mc) {
        final String id = "anti_bed";
        if (!PvpUtil.on(id)) {
            antiBedBreakingPos = null;
            STATUS.put(id, "Off");
            return;
        }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world");
            return;
        }

        BlockPos feet = mc.player.blockPosition();
        if (PvpModules.get("antibed_only_hole") != 0) {
            BlockPos floor = feet.below();
            boolean enclosed = mc.level.getBlockState(floor).isFaceSturdy(mc.level, floor, Direction.UP);
            for (Direction side : PvpUtil.SIDES) {
                BlockPos wall = feet.relative(side);
                // A non-air block is not necessarily a usable hole wall (for
                // example, plants and fluids). Require a solid face toward the player.
                if (!mc.level.getBlockState(wall).isFaceSturdy(mc.level, wall, side.getOpposite())) {
                    enclosed = false;
                    break;
                }
            }
            if (!enclosed) {
                antiBedBreakingPos = null;
                STATUS.put(id, "Waiting until inside a hole");
                return;
            }
        }

        BlockPos head = feet.above();
        boolean bedFound = mc.level.getBlockState(head).getBlock() instanceof BedBlock;
        if (bedFound) {
            if (!head.equals(antiBedBreakingPos)) {
                mc.gameMode.startDestroyBlock(head, Direction.UP);
                antiBedBreakingPos = head.immutable();
            } else {
                mc.gameMode.continueDestroyBlock(head, Direction.UP);
            }
        } else {
            antiBedBreakingPos = null;
        }

        int placed = 0;
        BlockPos[] positions = {feet.above(2), feet.above(), feet};
        String[] keys = {"antibed_top", "antibed_middle", "antibed_bottom"};
        for (int i = 0; i < positions.length; i++) {
            if (PvpModules.get(keys[i]) == 0) continue;
            BlockPos pos = positions[i];
            if (mc.level.getBlockState(pos).getBlock().asItem() == Items.STRING
                    || !mc.level.getBlockState(pos).canBeReplaced()) continue;
            if (!PvpUtil.claim(4)) break;
            if (PvpUtil.place(mc, pos, PvpUtil.STRING)) placed++;
        }

        if (placed > 0) {
            STATUS.put(id, "Placed string in " + placed + " configured position(s)"
                    + (bedFound ? "; mining overhead bed" : ""));
        } else if (bedFound) {
            STATUS.put(id, "Mining overhead bed");
        } else {
            STATUS.put(id, "Configured string positions are protected or already covered");
        }
    }

    private static void tickAutoTrap(Minecraft mc) {
        final String id = "auto_trap";
        if (!PvpUtil.on(id)) { autoTrapPlaced = false; STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.screen != null) {
            STATUS.put(id, "Waiting for target");
            return;
        }

        Player target = PvpModules.get("autotrap_priority") == 0
                ? PvpUtil.lowestHealthEnemy(mc, PvpModules.get("autotrap_radius"))
                : PvpUtil.nearestEnemy(mc, PvpModules.get("autotrap_radius"));
        if (target == null) {
            STATUS.put(id, "No player in target range");
            return;
        }
        if (PvpUtil.cooling(id + "_delay")) { STATUS.put(id, "Placement delay"); return; }

        // AutoTrap's source whitelist defaults to obsidian and crying obsidian only.
        java.util.function.Predicate<net.minecraft.world.item.ItemStack> blocks =
                stack -> stack.is(Items.OBSIDIAN) || stack.is(Items.CRYING_OBSIDIAN);
        if (PvpUtil.hotbar(mc.player.getInventory(), blocks) < 0) {
            STATUS.put(id, "No obsidian or crying obsidian in hotbar");
            return;
        }

        AABB box = target.getBoundingBox();
        double epsilon = 1.0E-5;
        LinkedHashSet<BlockPos> corners = new LinkedHashSet<>();
        corners.add(BlockPos.containing(box.minX, box.minY, box.minZ));
        corners.add(BlockPos.containing(box.minX, box.minY, box.maxZ - epsilon));
        corners.add(BlockPos.containing(box.maxX - epsilon, box.minY, box.minZ));
        corners.add(BlockPos.containing(box.maxX - epsilon, box.minY, box.maxZ - epsilon));

        LinkedHashSet<BlockPos> candidates = new LinkedHashSet<>();
        int top = PvpModules.get("autotrap_top");
        int bottom = PvpModules.get("autotrap_bottom");
        for (BlockPos p : corners) {
            if (top == 0 || top == 1) candidates.add(p.above(2));
            if (top == 0 || top == 2) {
                candidates.add(p.offset(1, 1, 0));
                candidates.add(p.offset(-1, 1, 0));
                candidates.add(p.offset(0, 1, 1));
                candidates.add(p.offset(0, 1, -1));
            }
            if (bottom == 0) {
                candidates.add(p.below());
                candidates.add(p.below().north());
                candidates.add(p.below().south());
                candidates.add(p.below().east());
                candidates.add(p.below().west());
            } else if (bottom == 1) {
                candidates.add(p.below());
                candidates.add(p.east());
                candidates.add(p.west());
                candidates.add(p.north());
                candidates.add(p.south());
            } else if (bottom == 2) {
                candidates.add(p.below());
            }
        }

        List<BlockPos> positions = new ArrayList<>();
        double placeRange = PvpModules.get("autotrap_place_range");
        double wallsRange = PvpModules.get("autotrap_walls_range");
        Vec3 eye = mc.player.getEyePosition();
        for (BlockPos pos : candidates) {
            if (!mc.level.getBlockState(pos).canBeReplaced()) continue;
            if (!mc.level.isUnobstructed(net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState(),
                    pos, CollisionContext.empty())) continue;
            Vec3 center = Vec3.atCenterOf(pos);
            double distance = eye.distanceTo(center);
            // The source requires normal placement range first; walls-range is an
            // alternate limit only when the target block is occluded by a wall.
            if (distance > placeRange && distance > wallsRange) continue;
            BlockHitResult ray = mc.level.clip(new ClipContext(eye, center,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
            boolean visible = ray.getType() == HitResult.Type.BLOCK && ray.getBlockPos().equals(pos);
            if (visible ? distance > placeRange : distance > wallsRange) continue;
            positions.add(pos);
        }

        // Match AutoTrap's original ordering: place the furthest valid positions first.
        // This builds the outer enclosure before the nearby positions.
        positions.sort(Comparator.comparingDouble((BlockPos p) ->
                mc.player.distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5)).reversed());
        if (positions.isEmpty()) {
            STATUS.put(id, autoTrapPlaced ? "Target enclosure complete" : "No valid placement positions");
            if (autoTrapPlaced && PvpModules.get("autotrap_self_toggle") != 0) {
                PvpUtil.off(id);
                autoTrapPlaced = false;
                STATUS.put(id, "Disabled: enclosure complete");
            }
            return;
        }

        int budget = PvpModules.get("autotrap_blocks_per_tick");
        int placed = 0;
        int attempts = 0;
        for (BlockPos pos : positions) {
            if (attempts >= budget) break;
            if (!PvpUtil.claim(budget)) break;
            attempts++;
            if (PvpUtil.place(mc, pos, blocks)) {
                placed++;
                autoTrapPlaced = true;
            }
        }
        // Source advances its delay after a placement cycle even if the server rejects
        // the interaction; otherwise an obstructed face is retried every client tick.
        if (attempts > 0) PvpUtil.cooldown(id + "_delay", PvpModules.get("autotrap_delay"));
        if (placed > 0) {
            STATUS.put(id, "Placed " + placed + " enclosure block(s)");
        } else {
            STATUS.put(id, "No obsidian or valid placement face");
        }
    }

    /** Repair reminder only: never consumes XP bottles or changes equipment. */
    /** Repairs Mending equipment with ordinary XP-bottle use and vanilla inventory swaps. */
    private static void tickAutoExp(Minecraft mc) {
        final String id = "autoexp";
        if (!PvpUtil.on(id)) { autoExpRepairSlot = null; autoExpRepairHotbarSlot = -1; STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world"); return;
        }
        if (PvpModules.get("autoexp_only_ground") != 0 && !mc.player.onGround()) {
            STATUS.put(id, "Waiting until grounded"); return;
        }

        int mode = PvpModules.get("autoexp_mode"); // 0 both, 1 armor, 2 hands
        int min = PvpModules.get("autoexp_min_threshold");
        int max = PvpModules.get("autoexp_max_threshold");
        // Match EquipmentSlotGroup.ARMOR iteration order from the source module,
        // then inspect main hand and offhand only when no armor item qualifies.
        EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST,
                EquipmentSlot.HEAD, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
        var enchantments = mc.level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        var mending = enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.MENDING);
        EquipmentSlot repairSlot = autoExpRepairSlot;
        int lowest = 101;

        if (repairSlot != null) {
            boolean armor = repairSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
            var activeStack = repairSlot == EquipmentSlot.MAINHAND && autoExpRepairHotbarSlot >= 0
                    ? mc.player.getInventory().getItem(autoExpRepairHotbarSlot)
                    : mc.player.getItemBySlot(repairSlot);
            boolean allowed = (mode != 1 || armor) && (mode != 2 || !armor);
            double durability = activeStack.isDamageableItem()
                    ? (activeStack.getMaxDamage() - activeStack.getDamageValue()) * 100.0 / activeStack.getMaxDamage()
                    : 100.0;
            if (!allowed || activeStack.isEmpty() || !activeStack.isDamageableItem()
                    || activeStack.getEnchantments().getLevel(mending) <= 0 || durability > max) {
                autoExpRepairSlot = null;
                autoExpRepairHotbarSlot = -1;
                // Source releases the completed repair target and waits until the next tick
                // before selecting another item.
                STATUS.put(id, "Repair target reached maximum durability");
                return;
            } else {
                lowest = (int) Math.floor(durability);
            }
        }

        // Match the source module's deterministic priority: armor slots first,
        // then main hand and offhand; do not reorder by lowest durability.
        if (repairSlot == null) {
            for (EquipmentSlot slot : slots) {
                boolean armor = slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
                if ((mode == 1 && !armor) || (mode == 2 && armor)) continue;
                var stack = mc.player.getItemBySlot(slot);
                if (stack.isEmpty() || !stack.isDamageableItem()
                        || stack.getEnchantments().getLevel(mending) <= 0) continue;
                double durability = (stack.getMaxDamage() - stack.getDamageValue())
                        * 100.0 / stack.getMaxDamage();
                if (durability <= min) {
                    repairSlot = slot;
                    lowest = (int) Math.floor(durability);
                    break;
                }
            }
            autoExpRepairSlot = repairSlot;
            autoExpRepairHotbarSlot = repairSlot == EquipmentSlot.MAINHAND
                    ? mc.player.getInventory().getSelectedSlot() : -1;
        }
        if (repairSlot == null) { STATUS.put(id, "No Mending equipment needs repair"); return; }

        Inventory inventory = mc.player.getInventory();
        int bottleSlot = -1;
        for (int slot = 0; slot < 9; slot++) {
            if (inventory.getItem(slot).is(Items.EXPERIENCE_BOTTLE)) { bottleSlot = slot; break; }
        }
        boolean offhandBottle = mc.player.getOffhandItem().is(Items.EXPERIENCE_BOTTLE);
        if (bottleSlot < 0 && !offhandBottle) {
            if (PvpModules.get("autoexp_replenish") == 0) {
                STATUS.put(id, "XP bottles are not in the hotbar or offhand"); return;
            }
            int source = -1;
            for (int slot = 9; slot < 36; slot++) {
                if (inventory.getItem(slot).is(Items.EXPERIENCE_BOTTLE)) { source = slot; break; }
            }
            if (source < 0) { STATUS.put(id, "No XP bottles in inventory"); return; }
            int destination = PvpModules.get("autoexp_slot") - 1;
            if (!PvpUtil.claim()) { STATUS.put(id, "Waiting for action slot"); return; }
            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, source,
                    destination, ClickType.SWAP, mc.player);
            bottleSlot = destination;
        }
        if (!PvpUtil.claim()) { STATUS.put(id, "Waiting for action slot"); return; }
        if (offhandBottle) {
            mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.OFF_HAND);
        } else {
            int previousSlot = inventory.getSelectedSlot();
            inventory.setSelectedSlot(bottleSlot);
            try {
                mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            } finally {
                // Do not leave the user's selected hotbar slot changed if use-item fails.
                inventory.setSelectedSlot(previousSlot);
            }
        }
        STATUS.put(id, "Using XP bottles to repair Mending equipment (" + lowest + "% durability)");
    }

    /** Disconnects through the normal client connection when the configured health limit is reached. */
    private static void tickAutoLog(Minecraft mc) {
        final String id = "autolog";
        if (!PvpUtil.on(id)) {
            autoLogTotemPops = 0;
            if (autoLogWaitingForRecovery && mc.player != null && mc.level != null
                    && mc.player.getHealth() > PvpModules.get("autolog_health")) {
                NebulaConfig.get().moduleStates.put(id, true);
                NebulaConfig.save();
                autoLogWaitingForRecovery = false;
                STATUS.put(id, "Re-enabled after health recovery");
                return;
            }
            STATUS.put(id, autoLogWaitingForRecovery ? "Waiting for health recovery after reconnect" : "Off");
            return;
        }
        // A user-initiated re-enable cancels any pending smart-toggle recovery state.
        autoLogWaitingForRecovery = false;
        if (mc.player == null || mc.level == null || mc.player.connection == null) {
            STATUS.put(id, "Waiting for world"); return;
        }

        float threshold = PvpModules.get("autolog_health");
        float health = mc.player.getHealth();
        if (health <= 0.0F) {
            autoLogWaitingForRecovery = false;
            PvpUtil.off(id);
            STATUS.put(id, "Disabled because player died");
            return;
        }
        if (threshold > 0 && health <= threshold) {
            triggerAutoLog(mc, "Health was lower than " + threshold + ".", true);
            return;
        }
        if (threshold > 0 && PvpModules.get("autolog_predict_damage") != 0) {
            float predictedDamage = predictAutoLogIncomingDamage(mc);
            if (predictedDamage > 0.0F
                    && health + mc.player.getAbsorptionAmount() - predictedDamage < threshold) {
                triggerAutoLog(mc, "Health was predicted to fall below " + threshold
                        + " from incoming damage (" + String.format(java.util.Locale.ROOT, "%.1f", predictedDamage) + ").");
                return;
            }
        }

        double range = PvpModules.get("autolog_entity_range");
        for (var entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Player other) || other.getUUID().equals(mc.player.getUUID())) continue;
            // Source AutoLog checks every rendered player, not only living/non-spectator players.
            if (PvpModules.get("autolog_only_trusted") != 0 && !PvpUtil.isFriend(other)) {
                triggerAutoLog(mc, "Non-trusted player '" + other.getGameProfile().name()
                        + "' appeared in render distance.");
                return;
            }
            if (PvpModules.get("autolog_instant_death") != 0 && other.distanceTo(mc.player) <= 8.0F) {
                double attackDamage = autoLogAttackDamage(mc, other, mc.player);
                if (attackDamage > health + mc.player.getAbsorptionAmount()) {
                    triggerAutoLog(mc, "Anti-32k measures: nearby player '" + other.getGameProfile().name()
                            + "' can deal " + String.format(java.util.Locale.ROOT, "%.1f", attackDamage)
                            + " attack damage.");
                    return;
                }
            }
        }

        int crystals = 0;
        int primedTnt = 0;
        int selectedType = PvpModules.get("autolog_entity_type");
        for (var entity : mc.level.entitiesForRendering()) {
            if (entity.distanceTo(mc.player) > range) continue;
            if (entity.getType() == EntityType.END_CRYSTAL && selectedType != 1) crystals++;
            if (entity.getType() == EntityType.TNT && selectedType != 0) primedTnt++;
        }
        int totalHazards = crystals + primedTnt;
        if (PvpModules.get("autolog_use_total_count") != 0) {
            int totalThreshold = PvpModules.get("autolog_total_entity_threshold");
            if (totalHazards >= totalThreshold) {
                triggerAutoLog(mc, "Selected explosive entity total within " + (int) range
                        + " blocks reached " + totalHazards + "/" + totalThreshold + ".");
                return;
            }
        } else {
            int individualThreshold = PvpModules.get("autolog_individual_entity_threshold");
            if (crystals >= individualThreshold) {
                triggerAutoLog(mc, "End crystal count within " + (int) range + " blocks reached "
                        + crystals + "/" + individualThreshold + ".");
                return;
            }
            if (primedTnt >= individualThreshold) {
                triggerAutoLog(mc, "Primed TNT count within " + (int) range + " blocks reached "
                        + primedTnt + "/" + individualThreshold + ".");
                return;
            }
        }

        STATUS.put(id, threshold <= 0 ? "Health trigger disabled; entity checks active" : "Health safe");
    }

    /** Target-aware approximation of Meteor DamageUtils.getAttackDamage for AutoLog's 32K check. */
    private static double autoLogAttackDamage(Minecraft mc, Player attacker, LivingEntity target) {
        double damage = attacker.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        var held = attacker.getMainHandItem();
        if (held.isEmpty() || mc.level == null) return damage;
        var lookup = mc.level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        var applied = held.getEnchantments();
        damage += 0.5 * applied.getLevel(lookup.getOrThrow(
                net.minecraft.world.item.enchantment.Enchantments.SHARPNESS));
        int smite = applied.getLevel(lookup.getOrThrow(
                net.minecraft.world.item.enchantment.Enchantments.SMITE));
        if (smite > 0 && target.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD)) damage += 2.5 * smite;
        int bane = applied.getLevel(lookup.getOrThrow(
                net.minecraft.world.item.enchantment.Enchantments.BANE_OF_ARTHROPODS));
        if (bane > 0 && target.getType().is(net.minecraft.tags.EntityTypeTags.ARTHROPOD)) damage += 2.5 * bane;
        return damage;
    }

    /** Estimates imminent vanilla projectile and falling damage without packet prediction or rotation changes. */
    private static float predictAutoLogIncomingDamage(Minecraft mc) {
        if (mc.player == null || mc.level == null) return 0.0F;
        Vec3 playerVelocity = mc.player.getDeltaMovement();
        Vec3 playerPosition = mc.player.position();
        float predicted = 0.0F;

        if (mc.player.getDeltaMovement().y < -0.15) {
            double projectedFall = mc.player.fallDistance
                    + Math.max(0.0, -mc.player.getDeltaMovement().y * 8.0);
            if (projectedFall > 3.0) {
                predicted = Math.max(predicted, (float) Math.max(0.0, projectedFall - 3.0));
            }
        }

        for (var entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Projectile projectile) || !projectile.isAlive()
                    || projectile.getOwner() == mc.player) continue;
            Vec3 projectileVelocity = projectile.getDeltaMovement();
            if (projectileVelocity.lengthSqr() < 1.0E-5) continue;
            double closestDistance = Double.MAX_VALUE;
            for (int tick = 1; tick <= 8; tick++) {
                Vec3 futurePlayer = playerPosition.add(playerVelocity.scale(tick));
                Vec3 futureProjectile = projectile.position().add(projectileVelocity.scale(tick));
                closestDistance = Math.min(closestDistance, futurePlayer.distanceTo(futureProjectile));
            }
            if (closestDistance <= 1.15) {
                float damage = 4.0F;
                predicted = Math.max(predicted, damage);
            }
        }
        return predicted;
    }

    /** Resets AutoTotem's delay counter when the local player consumes a totem. */
    public static void onAutoTotemPop() {
        if (PvpUtil.on("auto_totem")) {
            autoTotemTicks = 0;
            STATUS.put("auto_totem", "Totem pop detected; delay reset");
        }
    }

    /** Called by the client packet mixin for the local player's protected-from-death event. */
    public static void onAutoLogTotemPop() {
        if (!PvpUtil.on("autolog")) { autoLogTotemPops = 0; return; }
        int threshold = PvpModules.get("autolog_totem_pops");
        if (threshold <= 0) return;
        autoLogTotemPops++;
        STATUS.put("autolog", "Totem pops: " + autoLogTotemPops + "/" + threshold);
        if (autoLogTotemPops >= threshold) {
            Minecraft mc = Minecraft.getInstance();
            // Meteor retains the accumulated pop count until AutoLog is deactivated.
            // When toggle-off is disabled, subsequent pops must continue to trigger.
            if (mc.player != null && mc.player.connection != null) {
                triggerAutoLog(mc, "Totem pop count reached " + autoLogTotemPops + ".");
            }
        }
    }

    private static void triggerAutoLog(Minecraft mc, String reason) {
        triggerAutoLog(mc, reason, false);
    }

    private static void triggerAutoLog(Minecraft mc, String reason, boolean healthRecoveryTrigger) {
        final String id = "autolog";
        STATUS.put(id, "AutoLog trigger: " + reason);
        if (PvpModules.get("autolog_disconnect") != 0) {
            mc.player.connection.handleDisconnect(new net.minecraft.network.protocol.common.ClientboundDisconnectPacket(
                    Component.literal("[AutoLog] " + reason)));
            boolean smartRecovery = healthRecoveryTrigger && PvpModules.get("autolog_smart_toggle") != 0;
            if (PvpModules.get("autolog_toggle_off") != 0 || smartRecovery) {
                autoLogWaitingForRecovery = smartRecovery;
                PvpUtil.off(id);
            }
        } else if (!PvpUtil.cooling(id + "_alert")) {
            mc.player.displayClientMessage(Component.literal("Nebula AutoLog: " + reason), true);
            PvpUtil.cooldown(id + "_alert", 40);
        }
    }

    /** Ammunition reminder only; does not swap, select, or fire arrows. */
    private static void tickQuiver(Minecraft mc) {
        final String id = "quiver";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null) { STATUS.put(id, "Waiting for world"); return; }
        var held = mc.player.getMainHandItem();
        if (!held.is(Items.BOW) && !held.is(Items.CROSSBOW)) {
            STATUS.put(id, "Hold a bow or crossbow");
            return;
        }
        boolean hasArrow = mc.player.getOffhandItem().is(ItemTags.ARROWS);
        Inventory inventory = mc.player.getInventory();
        for (int slot = 0; slot < 36 && !hasArrow; slot++) {
            hasArrow = inventory.getItem(slot).is(ItemTags.ARROWS);
        }
        if (hasArrow) {
            STATUS.put(id, "Ammunition available");
        } else {
            STATUS.put(id, "No arrows in inventory");
            if (!PvpUtil.cooling(id + "_alert")) {
                mc.player.displayClientMessage(Component.literal("Nebula: no arrows available for your bow/crossbow"), true);
                PvpUtil.cooldown(id + "_alert", 60);
            }
        }
    }


    /** Defers a manual melee attack until a legitimate vanilla jump-fall critical window. */
    private static void tickCriticals(Minecraft mc) {
        final String id = "criticals";
        if (!PvpUtil.on(id)) {
            criticalTarget = null;
            criticalWaitTicks = 0;
            STATUS.put(id, "Off");
            return;
        }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            criticalTarget = null;
            criticalWaitTicks = 0;
            STATUS.put(id, "Waiting for world");
            return;
        }
        if (criticalTarget == null) {
            STATUS.put(id, "Ready; manual attacks trigger jump criticals");
            return;
        }

        criticalWaitTicks++;
        if (!criticalTarget.isAlive() || criticalTarget.isRemoved()
                || criticalTarget.distanceToSqr(mc.player) > 9.0
                || mc.player.isInWater() || mc.player.isInLava()
                || mc.player.onClimbable() || mc.player.isFallFlying()
                || criticalWaitTicks > 20) {
            criticalTarget = null;
            criticalWaitTicks = 0;
            STATUS.put(id, "Critical jump cancelled");
            return;
        }

        // Wait for a real vanilla falling state; no forged movement packets are sent.
        if (!mc.player.onGround() && mc.player.fallDistance > 0.0F
                && mc.player.getDeltaMovement().y < 0.0
                && mc.player.getAttackStrengthScale(0.5F) >= 0.9F) {
            LivingEntity target = criticalTarget;
            criticalTarget = null;
            criticalWaitTicks = 0;
            criticalReplay = true;
            try {
                mc.gameMode.attack(mc.player, target);
            } finally {
                criticalReplay = false;
            }
            STATUS.put(id, "Automatic vanilla critical hit");
        } else {
            STATUS.put(id, "Jumping; waiting for falling attack window");
        }
    }

    /** Intercepts a manual melee click and replays it during a legitimate vanilla jump fall. */
    public static boolean onCriticalAttack(Player attacker, net.minecraft.world.entity.Entity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (criticalReplay || !PvpUtil.on("criticals") || mc.player == null
                || attacker != mc.player || mc.level == null || mc.gameMode == null
                || mc.screen != null || !(entity instanceof LivingEntity target) || !target.isAlive()
                || target.distanceToSqr(attacker) > 9.0
                || attacker.isInWater() || attacker.isInLava()
                || attacker.onClimbable() || attacker.isFallFlying()) return false;

        int mode = PvpModules.get("criticals_mode");
        if (attacker.getMainHandItem().getItem() instanceof net.minecraft.world.item.MaceItem
                && PvpModules.get("criticals_mace") != 0 && !attacker.isFallFlying()) {
            sendCriticalPosition(mc, 0.0);
            sendCriticalPosition(mc, 1.501 + PvpModules.get("criticals_extra_height") / 100.0);
            sendCriticalPosition(mc, 0.0);
            return false;
        }
        if (mode == 0) return false;
        if (mode >= 1 && mode <= 3) {
            if (!attacker.onGround()) return false;
            switch (mode) {
                case 1 -> { sendCriticalPosition(mc, 0.0625); sendCriticalPosition(mc, 0.0); }
                case 2 -> { sendCriticalPosition(mc, 0.0000008); sendCriticalPosition(mc, 0.0); }
                case 3 -> {
                    sendCriticalPosition(mc, 0.11);
                    sendCriticalPosition(mc, 0.1100013579);
                    sendCriticalPosition(mc, 0.0000013579);
                }
            }
            return false;
        }
        if (mode != 4) return false;

        // An attack already made while genuinely falling is already a vanilla critical.
        if (!attacker.onGround() && attacker.fallDistance > 0.0F && attacker.getDeltaMovement().y < 0.0)
            return false;

        criticalTarget = target;
        criticalWaitTicks = 0;
        if (attacker.onGround()) attacker.jumpFromGround();
        STATUS.put("criticals", "Jumping to perform a vanilla critical hit");
        return true;
    }

    private static void sendCriticalPosition(Minecraft mc, double height) {
        mc.getConnection().send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos(
                mc.player.getX(), mc.player.getY() + height, mc.player.getZ(), false, false));
    }

    /** Targets the lowest-health nearby player and places an anvil above them. */
    private static void tickAutoAnvil(Minecraft mc) {
        final String id = "auto_anvil";
        if (!PvpUtil.on(id)) {
            autoAnvilTarget = null;
            autoAnvilTimer = 0;
            STATUS.put(id, "Off");
            return;
        }
        if (mc.player == null || mc.level == null || mc.screen != null) {
            STATUS.put(id, "Waiting for target"); return;
        }

        double range = PvpModules.get("autoanvil_radius");
        if (autoAnvilTarget == null || !PvpUtil.validTarget(mc.player, autoAnvilTarget, true, true, false)
                || autoAnvilTarget.distanceTo(mc.player) > range) {
            autoAnvilTarget = PvpModules.get("autoanvil_priority") == 1
                    ? PvpUtil.nearestEnemy(mc, range)
                    : PvpUtil.lowestHealthEnemy(mc, range);
        }
        Player target = autoAnvilTarget;
        if (target == null) { STATUS.put(id, "No player in target range"); return; }
        if (PvpModules.get("autoanvil_toggle_break") != 0
                && target.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            autoAnvilTarget = null;
            PvpUtil.off(id);
            STATUS.put(id, "Disabled: target has no helmet");
            return;
        }

        int height = PvpModules.get("autoanvil_height");
        boolean buttonPlaced = false;
        if (PvpModules.get("autoanvil_place_button") != 0
                && mc.level.getBlockState(target.blockPosition()).canBeReplaced()
                && PvpUtil.claim(2)) {
            buttonPlaced = PvpUtil.place(mc, target.blockPosition(), PvpUtil.BUTTON_OR_PRESSURE_PLATE);
        }

        int delay = PvpModules.get("autoanvil_delay");
        if (autoAnvilTimer < delay) {
            autoAnvilTimer++;
            STATUS.put(id, buttonPlaced ? "Placed pressure plate/button; waiting for anvil delay"
                    : "Target: " + target.getGameProfile().name() + " · placement delay");
            return;
        }
        autoAnvilTimer = 0;

        if (!PvpUtil.has(mc.player.getInventory(), PvpUtil.ANVIL)
                || PvpUtil.hotbar(mc.player.getInventory(), PvpUtil.ANVIL) < 0) {
            STATUS.put(id, "No anvil in hotbar");
            return;
        }

        int anvilBudget = PvpModules.get("autoanvil_multi") != 0 ? Math.max(1, height - 1) : 1;
        int actionBudget = anvilBudget + (PvpModules.get("autoanvil_place_button") != 0 ? 1 : 0);
        int placed = 0;
        for (int i = height; i > 1; i--) {
            BlockPos pos = target.blockPosition().above().above(i);
            if (!mc.level.getBlockState(pos).canBeReplaced()) continue;
            if (placed >= anvilBudget || !PvpUtil.claim(actionBudget)) break;
            if (PvpUtil.place(mc, pos, PvpUtil.ANVIL)) {
                placed++;
                if (PvpModules.get("autoanvil_multi") == 0) break;
            }
        }

        if (placed > 0) {
            STATUS.put(id, "Target: " + target.getGameProfile().name() + " · placed " + placed + " anvil(s)");
        } else {
            STATUS.put(id, buttonPlaced ? "Placed pressure plate/button; no clear anvil position"
                    : "No clear anvil placement position");
        }
    }

    private static void tickAutoWeb(Minecraft mc) {
        final String id = "auto_web";
        if (!PvpUtil.on(id)) { autoWebTarget = null; STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            autoWebTarget = null;
            STATUS.put(id, "Waiting for target"); return;
        }
        double targetRange = PvpModules.get("autoweb_radius");
        // Source keeps its selected target until it becomes invalid or leaves range.
        if (autoWebTarget == null || !PvpUtil.validTarget(mc.player, autoWebTarget, true, false, false)
                || autoWebTarget.distanceTo(mc.player) > targetRange) {
            autoWebTarget = PvpUtil.nearestEnemy(mc, targetRange);
        }
        Player target = autoWebTarget;
        if (target == null) { STATUS.put(id, "No player in target range"); return; }

        // Meteor AutoWeb uses the target's position delta (current position minus last tick position).
        Vec3 predicted = target.position();
        if (PvpModules.get("autoweb_predict") != 0) {
            Vec3 movement = target.position().subtract(target.xo, target.yo, target.zo);
            predicted = predicted.add(movement.scale(PvpModules.get("autoweb_ticks")));
        }

        BlockPos base = BlockPos.containing(predicted);
        int budget = PvpModules.get("autoweb_double") != 0 ? 2 : 1;
        int placed = 0;
        BlockPos[] positions = PvpModules.get("autoweb_double") != 0
                ? new BlockPos[]{base, base.above()} : new BlockPos[]{base};
        for (BlockPos pos : positions) {
            if (placed >= budget || !mc.level.getBlockState(pos).canBeReplaced()) continue;
            // Original AutoWeb defaults both direct and through-wall placement ranges to 4 blocks.
            Vec3 center = Vec3.atCenterOf(pos);
            if (mc.player.getEyePosition().distanceToSqr(center) > 16.0D) continue;
            if (!PvpUtil.claim(budget)) break;
            if (PvpUtil.place(mc, pos, PvpUtil.COBWEB)) placed++;
        }
        if (placed > 0) {
            STATUS.put(id, "Placed " + placed + " cobweb(s) at predicted target position");
        } else {
            STATUS.put(id, "No valid cobweb placement within 4-block range");
        }
    }


    /** Finds a city block beside a nearby enemy and breaks it through vanilla game-mode interaction. */
    private static void tickAutoCity(Minecraft mc) {
        final String id = "auto_city";
        if (!PvpUtil.on(id)) { autoCityMiningPos = null; autoCityProgress = 0.0F; STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world");
            return;
        }
        if (PvpUtil.cooling(id + "_delay")) { STATUS.put(id, "Mining cooldown"); return; }

        double targetRange = PvpModules.get("auto_city_target_range") / 10.0D;
        double breakRange = PvpModules.get("auto_city_break_range") / 10.0D;
        // Meteor's original AutoCity uses ClosestAngle target priority.
        Player target = null;
        double bestAngle = Double.NEGATIVE_INFINITY;
        for (Player candidate : mc.level.players()) {
            if (candidate == mc.player || !candidate.isAlive() || candidate.isSpectator()
                    || PvpUtil.isFriend(candidate)
                    || mc.player.distanceToSqr(candidate) > targetRange * targetRange) continue;
            Vec3 toCandidate = candidate.getEyePosition().subtract(mc.player.getEyePosition()).normalize();
            double angleScore = mc.player.getLookAngle().dot(toCandidate);
            if (angleScore > bestAngle) {
                bestAngle = angleScore;
                target = candidate;
            }
        }
        if (target == null) { STATUS.put(id, "No enemy player in target range; disabling"); PvpUtil.off(id); autoCityMiningPos = null; autoCityProgress = 0.0F; return; }

        BlockPos cityPos = null;
        double nearest = breakRange * breakRange;
        BlockPos targetFeet = target.blockPosition();
        for (Direction direction : PvpUtil.SIDES) {
            BlockPos candidate = targetFeet.relative(direction);
            var state = mc.level.getBlockState(candidate);
            if (!state.is(net.minecraft.world.level.block.Blocks.OBSIDIAN)
                    && !state.is(net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN)
                    && !state.is(net.minecraft.world.level.block.Blocks.ENDER_CHEST)) continue;
            double distance = mc.player.distanceToSqr(Vec3.atCenterOf(candidate));
            if (distance <= nearest) {
                nearest = distance;
                cityPos = candidate;
            }
        }
        if (cityPos == null) { STATUS.put(id, "No cityable block beside target; disabling"); PvpUtil.off(id); autoCityMiningPos = null; autoCityProgress = 0.0F; return; }

        Inventory inventory = mc.player.getInventory();
        int pickSlot = -1;
        for (int slot = 0; slot < 9; slot++) {
            var stack = inventory.getItem(slot);
            if (stack.is(Items.DIAMOND_PICKAXE) || stack.is(Items.NETHERITE_PICKAXE)) {
                pickSlot = slot;
                break;
            }
        }
        if (pickSlot < 0) { STATUS.put(id, "No diamond or netherite pickaxe in hotbar; disabling"); PvpUtil.off(id); autoCityMiningPos = null; autoCityProgress = 0.0F; return; }

        if (PvpModules.get("auto_city_support") != 0) {
            BlockPos support = cityPos.below();
            double placeRange = PvpModules.get("auto_city_place_range") / 10.0D;
            if (mc.level.getBlockState(support).canBeReplaced()
                    && mc.player.distanceToSqr(Vec3.atCenterOf(support)) <= placeRange * placeRange) {
                if (!PvpUtil.has(inventory, PvpUtil.OBSIDIAN)) {
                    STATUS.put(id, "Missing obsidian for support block");
                    return;
                }
                if (PvpUtil.claim() && PvpUtil.place(mc, support, PvpUtil.OBSIDIAN)) {
                    STATUS.put(id, "Placed support below city block; mining next tick");
                    PvpUtil.cooldown(id + "_delay", 1);
                    return;
                }
            }
        }

        if (!cityPos.equals(autoCityMiningPos)) {
            autoCityMiningPos = cityPos.immutable();
            autoCityProgress = 0.0F;
        }

        int previousSlot = inventory.getSelectedSlot();
        float breakDelta;
        inventory.setSelectedSlot(pickSlot);
        try {
            breakDelta = mc.level.getBlockState(cityPos)
                    .getDestroyProgress(mc.player, mc.level, cityPos);
        } finally {
            inventory.setSelectedSlot(previousSlot);
        }
        autoCityProgress = Math.min(1.0F, autoCityProgress + Math.max(0.0F, breakDelta));
        if (autoCityProgress < 1.0F) {
            STATUS.put(id, "Mining " + target.getGameProfile().name() + " (" 
                    + Math.round(autoCityProgress * 100.0F) + "%)");
            return;
        }

        boolean broken;
        inventory.setSelectedSlot(pickSlot);
        try {
            broken = mc.gameMode.destroyBlock(cityPos);
        } finally {
            inventory.setSelectedSlot(previousSlot);
        }
        autoCityMiningPos = null;
        autoCityProgress = 0.0F;
        if (broken) {
            STATUS.put(id, "Mined city block beside " + target.getGameProfile().name() + "; disabling");
            PvpUtil.off(id);
        } else {
            STATUS.put(id, "Could not break city block; check reach and line of sight");
        }
    }


    /** Defensive building reminder only; never places blocks or changes player movement. */
    private static void tickSelfTrap(Minecraft mc) {
        final String id = "self_trap";
        if (!PvpUtil.on(id)) { selfTrapPlaced = false; STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world");
            return;
        }

        if (PvpUtil.hotbar(mc.player.getInventory(), PvpUtil.SELF_TRAP_BLOCKS) < 0) {
            STATUS.put(id, "No obsidian or netherite blocks in hotbar");
            if (PvpModules.get("selftrap_turn_off") != 0) PvpUtil.off(id);
            return;
        }
        if (PvpUtil.cooling(id + "_delay")) { STATUS.put(id, "Placement delay"); return; }

        BlockPos feet = mc.player.blockPosition();
        LinkedHashSet<BlockPos> candidates = new LinkedHashSet<>();
        int top = PvpModules.get("selftrap_top");
        // Source order matters because SelfTrap places the last valid candidate.
        // Full mode adds the roof first, then the four anti-face-place sides.
        if (top == 1 || top == 2) candidates.add(feet.above(2));
        if (top == 0 || top == 1) {
            candidates.add(feet.east().above());
            candidates.add(feet.west().above());
            candidates.add(feet.north().above());
            candidates.add(feet.south().above());
        }
        if (PvpModules.get("selftrap_bottom") == 0) candidates.add(feet.below());

        List<BlockPos> positions = new ArrayList<>();
        for (BlockPos pos : candidates) {
            if (!mc.level.getBlockState(pos).canBeReplaced()) continue;
            if (!mc.level.isUnobstructed(net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState(),
                    pos, CollisionContext.empty())) continue;
            positions.add(pos);
        }

        if (positions.isEmpty()) {
            STATUS.put(id, selfTrapPlaced ? "Self-trap complete" : "No valid self-trap positions");
            if (selfTrapPlaced && PvpModules.get("selftrap_turn_off") != 0) {
                PvpUtil.off(id);
                selfTrapPlaced = false;
                STATUS.put(id, "Disabled: self-trap complete");
            }
            return;
        }

        BlockPos next = positions.get(positions.size() - 1);
        if (!PvpUtil.claim()) { STATUS.put(id, "Waiting for action slot"); return; }
        boolean placed = PvpUtil.place(mc, next, PvpUtil.SELF_TRAP_BLOCKS);
        // Source consumes its delay after every placement attempt, not only accepted placements.
        PvpUtil.cooldown(id + "_delay", PvpModules.get("selftrap_delay"));
        if (placed) {
            selfTrapPlaced = true;
            STATUS.put(id, "Placed defensive block at " + next.toShortString());
        } else {
            STATUS.put(id, "No valid block placement face");
        }
    }


    /** Places cobwebs around the player, optionally gated by a nearby enemy. */
    private static void tickSelfWeb(Minecraft mc) {
        final String id = "self_web";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.screen != null) { STATUS.put(id, "Waiting for world"); return; }
        if (PvpModules.get("selfweb_smart") != 0
                && PvpUtil.nearestEnemy(mc, PvpModules.get("selfweb_radius")) == null) {
            STATUS.put(id, "Waiting for nearby player");
            return;
        }
        BlockPos feet = mc.player.blockPosition();
        BlockPos[] positions = PvpModules.get("selfweb_double") != 0
                ? new BlockPos[]{feet, feet.above()} : new BlockPos[]{feet};
        int budget = positions.length;
        int placed = 0;
        boolean blocked = false;
        for (BlockPos pos : positions) {
            if (!mc.level.getBlockState(pos).canBeReplaced()) continue;
            if (placed >= budget || !PvpUtil.claim(budget)) break;
            if (PvpUtil.place(mc, pos, PvpUtil.COBWEB)) placed++;
            else { blocked = true; break; }
        }
        boolean complete = true;
        for (BlockPos pos : positions) {
            if (mc.level.getBlockState(pos).canBeReplaced()) { complete = false; break; }
        }
        if (complete) {
            STATUS.put(id, placed > 0 ? "Self-web complete" : "Self-web positions occupied");
            if (PvpModules.get("selfweb_toggle") != 0) PvpUtil.off(id);
        } else if (placed > 0) {
            STATUS.put(id, "Placed " + placed + " cobweb layer(s)");
        } else {
            STATUS.put(id, blocked ? "No cobweb or valid placement face" : "Waiting for action slot");
        }
    }

    /** Builds a vanilla-interaction surround ring; no packet spoofing or view rotation. */
    private static void tickSurround(Minecraft mc) {
        final String id = "surround";
        if (!PvpUtil.on(id)) {
            surroundStarted = false;
            surroundTimer = 0;
            STATUS.put(id, "Off");
            return;
        }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world");
            return;
        }
        if (!mc.player.isAlive()) {
            PvpUtil.off(id);
            surroundStarted = false;
            STATUS.put(id, "Disabled after death");
            return;
        }

        int playerY = mc.player.blockPosition().getY();
        if (!surroundStarted) {
            surroundStarted = true;
            surroundStartY = playerY;
            surroundTimer = PvpModules.get("surround_delay");
        }
        if (PvpModules.get("surround_toggle_y") != 0 && playerY != surroundStartY) {
            PvpUtil.off(id);
            surroundStarted = false;
            STATUS.put(id, "Disabled because player Y level changed");
            return;
        }
        if (PvpModules.get("surround_only_ground") != 0 && !mc.player.onGround()) {
            STATUS.put(id, "Waiting until grounded");
            return;
        }
        if (surroundTimer > 0) {
            surroundTimer--;
            STATUS.put(id, "Placement delay");
            return;
        }

        java.util.function.Predicate<net.minecraft.world.item.ItemStack> blocks =
                stack -> stack.is(Items.OBSIDIAN) || stack.is(Items.CRYING_OBSIDIAN)
                        || stack.is(Items.NETHERITE_BLOCK);
        if (PvpUtil.hotbar(mc.player.getInventory(), blocks) < 0) {
            STATUS.put(id, "No obsidian, crying obsidian, or netherite block in hotbar");
            return;
        }

        BlockPos feet = mc.player.blockPosition();
        int budget = PvpModules.get("surround_blocks_per_tick");
        int attempts = 0;
        boolean feetComplete = true;
        for (Direction direction : PvpUtil.SIDES) {
            BlockPos pos = feet.relative(direction);
            if (!mc.level.getBlockState(pos).canBeReplaced()) continue;

            if (PvpModules.get("surround_air_place") == 0 && surroundNeedsSupport(mc, pos)) {
                BlockPos support = pos.below();
                if (mc.level.getBlockState(support).canBeReplaced()) {
                    if (!PvpUtil.claim(budget)) { feetComplete = false; break; }
                    attempts++;
                    PvpUtil.place(mc, support, blocks);
                }
            }

            if (mc.level.getBlockState(pos).canBeReplaced()) {
                if (attempts >= budget || !PvpUtil.claim(budget)) {
                    feetComplete = false;
                    break;
                }
                attempts++;
                PvpUtil.place(mc, pos, blocks);
            }
            if (mc.level.getBlockState(pos).canBeReplaced()) feetComplete = false;
        }

        boolean complete = feetComplete;
        if (feetComplete && PvpModules.get("surround_double_height") != 0) {
            for (Direction direction : PvpUtil.SIDES) {
                BlockPos pos = feet.relative(direction).above();
                if (!mc.level.getBlockState(pos).canBeReplaced()) continue;
                if (attempts >= budget || !PvpUtil.claim(budget)) {
                    complete = false;
                    break;
                }
                attempts++;
                PvpUtil.place(mc, pos, blocks);
                if (mc.level.getBlockState(pos).canBeReplaced()) complete = false;
            }
        }

        surroundTimer = PvpModules.get("surround_delay");
        if (complete) {
            STATUS.put(id, "Surround complete");
            if (PvpModules.get("surround_toggle_complete") != 0) {
                PvpUtil.off(id);
                surroundStarted = false;
                STATUS.put(id, "Surround complete; disabled");
            }
        } else {
            STATUS.put(id, "Building surround (" + attempts + " placement attempt(s) this tick)");
        }
    }

    private static boolean surroundNeedsSupport(Minecraft mc, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (!mc.level.getBlockState(pos.relative(direction)).canBeReplaced()) return false;
        }
        return true;
    }

    /** Finds smart-targeted single/double holes and fills them with ordinary block interactions. */
    private static void tickHoleFiller(Minecraft mc) {
        final String id = "hole_filler";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world"); return;
        }
        if (PvpUtil.cooling(id + "_delay")) { STATUS.put(id, "Placement delay"); return; }

        // The source module's default block list: obsidian, crying obsidian,
        // netherite block, respawn anchor and cobweb. Only hotbar stacks are used.
        java.util.function.Predicate<net.minecraft.world.item.ItemStack> filler =
                stack -> stack.is(Items.OBSIDIAN) || stack.is(Items.CRYING_OBSIDIAN)
                        || stack.is(Items.NETHERITE_BLOCK) || stack.is(Items.RESPAWN_ANCHOR)
                        || stack.is(Items.COBWEB);
        if (PvpUtil.hotbar(mc.player.getInventory(), filler) < 0) {
            STATUS.put(id, "No configured filler blocks in hotbar"); return;
        }

        List<Player> targets = new ArrayList<>();
        if (PvpModules.get("holefiller_smart") != 0
                && PvpModules.get("holefiller_force_fill") == 0) {
            double targetRange = PvpModules.get("holefiller_target_range");
            for (Player target : mc.level.players()) {
                if (target == mc.player || !target.isAlive() || target.isSpectator()
                        || target.isCreative() || PvpUtil.isFriend(target)
                        || target.distanceTo(mc.player) > targetRange) continue;
                if (PvpModules.get("holefiller_ignore_safe") != 0) {
                    boolean safe = true;
                    for (Direction side : PvpUtil.SIDES) {
                        if (mc.level.getBlockState(target.blockPosition().relative(side))
                                .getBlock().getExplosionResistance() < 600.0F) {
                            safe = false; break;
                        }
                    }
                    if (safe) continue;
                }
                if (PvpModules.get("holefiller_only_moving") != 0
                        && target.getDeltaMovement().horizontalDistanceSqr() < 1.0E-6
                        && Math.abs(target.getY() - target.yo) < 1.0E-3) continue;
                targets.add(target);
            }
        }

        int radius = PvpModules.get("holefiller_radius");
        int placeRange = PvpModules.get("holefiller_place_range");
        int wallsRange = PvpModules.get("holefiller_walls_range");
        double feetRange = PvpModules.get("holefiller_feet_range");
        Vec3 eye = mc.player.getEyePosition();
        LinkedHashSet<BlockPos> holes = new LinkedHashSet<>();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius) continue;
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos pos = mc.player.blockPosition().offset(dx, dy, dz);
                    if (!holeFillerCellValid(mc, pos, eye, placeRange, wallsRange)) continue;
                    if (PvpModules.get("holefiller_smart") != 0
                            && PvpModules.get("holefiller_force_fill") == 0
                            && !holeFillerTargeted(mc, targets, pos, feetRange)) continue;

                    int solidSides = 0;
                    for (Direction side : PvpUtil.SIDES) {
                        if (mc.level.getBlockState(pos.relative(side)).getBlock().getExplosionResistance() >= 600.0F) {
                            solidSides++;
                        }
                    }

                    // The original module requires five surrounding blocks for a single hole:
                    // four horizontal sides plus a blast-resistant floor.
                    if (solidSides == 4) holes.add(pos);

                    if (PvpModules.get("holefiller_doubles") == 0) continue;
                    for (Direction sharedSide : PvpUtil.SIDES) {
                        BlockPos second = pos.relative(sharedSide);
                        if (holes.contains(second)
                                || !holeFillerCellValid(mc, second, eye, placeRange, wallsRange)) continue;
                        if (PvpModules.get("holefiller_smart") != 0
                                && PvpModules.get("holefiller_force_fill") == 0
                                && !holeFillerTargeted(mc, targets, second, feetRange)) continue;

                        // A double hole has two sturdy floors and six sturdy outer walls;
                        // the two open cells share exactly one horizontal side.
                        boolean enclosed = true;
                        for (Direction outer : PvpUtil.SIDES) {
                            if (outer != sharedSide
                                    && mc.level.getBlockState(pos.relative(outer)).getBlock().getExplosionResistance() < 600.0F) {
                                enclosed = false;
                                break;
                            }
                            if (outer != sharedSide.getOpposite()
                                    && mc.level.getBlockState(second.relative(outer)).getBlock().getExplosionResistance() < 600.0F) {
                                enclosed = false;
                                break;
                            }
                        }
                        if (enclosed) {
                            holes.add(pos);
                            holes.add(second);
                        }
                    }
                }
            }
        }

        if (holes.isEmpty()) { STATUS.put(id, "No valid holes to fill"); return; }
        List<BlockPos> ordered = new ArrayList<>(holes);
        ordered.sort(Comparator.comparingDouble(pos -> mc.player.distanceToSqr(Vec3.atCenterOf(pos))));
        int budget = PvpModules.get("holefiller_blocks_per_tick");
        int placed = 0;
        for (BlockPos pos : ordered) {
            if (placed >= budget || !PvpUtil.claim(budget)) break;
            if (PvpUtil.place(mc, pos, filler)) placed++;
        }
        if (placed > 0) {
            PvpUtil.cooldown(id + "_delay", PvpModules.get("holefiller_delay"));
            STATUS.put(id, "Filled " + placed + " hole block(s)");
        } else {
            STATUS.put(id, "Holes detected; no valid placement face or hotbar item");
        }
    }

    private static boolean holeFillerCellValid(Minecraft mc, BlockPos pos, Vec3 eye,
                                                int placeRange, int wallsRange) {
        if (!mc.level.getBlockState(pos).canBeReplaced()
                || !mc.level.getBlockState(pos.above()).canBeReplaced()
                || mc.level.getBlockState(pos.below()).getBlock().getExplosionResistance() < 600.0F) {
            return false;
        }

        Vec3 aim = Vec3.atCenterOf(pos).add(0, 0.499, 0);
        double distance = eye.distanceTo(aim);
        if (distance > Math.max(placeRange, wallsRange)) return false;
        BlockHitResult ray = mc.level.clip(new ClipContext(eye, aim,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        boolean visible = ray.getType() == HitResult.Type.BLOCK && ray.getBlockPos().equals(pos);
        return visible ? distance <= placeRange : distance <= wallsRange;
    }

    private static boolean holeFillerTargeted(Minecraft mc, List<Player> targets,
                                               BlockPos pos, double feetRange) {
        for (Player target : targets) {
            if (target.getY() <= pos.getY()) continue;
            Vec3 predicted = target.position();
            if (PvpModules.get("holefiller_predict") != 0) {
                predicted = predicted.add(target.getDeltaMovement().scale(PvpModules.get("holefiller_ticks")));
            }
            double dx = predicted.x - (pos.getX() + 0.5);
            double dy = predicted.y - (pos.getY() + 1.0);
            double dz = predicted.z - (pos.getZ() + 0.5);
            if (Math.sqrt(dx * dx + dy * dy + dz * dz) < feetRange) return true;
        }
        return false;
    }

    /** Places an anvil two blocks above the player, matching the original one-shot module. */
    private static void tickSelfAnvil(Minecraft mc) {
        final String id = "self_anvil";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world"); return;
        }
        BlockPos pos = mc.player.blockPosition().above(2);
        if (!mc.level.getBlockState(pos).canBeReplaced()) {
            STATUS.put(id, "Anvil placement position is occupied"); return;
        }
        if (PvpUtil.hotbar(mc.player.getInventory(), PvpUtil.ANVIL) < 0) {
            STATUS.put(id, "No anvil in hotbar"); return;
        }
        if (!PvpUtil.claim()) { STATUS.put(id, "Waiting for action slot"); return; }
        if (PvpUtil.place(mc, pos, PvpUtil.ANVIL)) {
            PvpUtil.off(id);
            STATUS.put(id, "Anvil placed; module disabled");
        } else {
            STATUS.put(id, "No valid placement face");
        }
    }

    /** Manual burrow preparation reminder; never places a block or changes player position. */
    private static void tickBurrow(Minecraft mc) {
        final String id = "burrow";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null || mc.screen != null) {
            STATUS.put(id, "Waiting for world");
            return;
        }
        Inventory inventory = mc.player.getInventory();
        boolean hasBlock = PvpUtil.OBSIDIAN.test(mc.player.getOffhandItem());
        for (int slot = 0; slot < 36 && !hasBlock; slot++) {
            hasBlock = PvpUtil.OBSIDIAN.test(inventory.getItem(slot));
        }
        if (!hasBlock) {
            STATUS.put(id, "No obsidian, crying obsidian, or netherite block available");
            return;
        }
        BlockPos feet = mc.player.blockPosition();
        if (!mc.level.getBlockState(feet).isAir() || !mc.level.getBlockState(feet.above()).isAir()) {
            STATUS.put(id, "Player space is obstructed");
            return;
        }
        STATUS.put(id, "Blocks available; perform burrow manually");
        if (!PvpUtil.cooling(id + "_alert")) {
            mc.player.displayClientMessage(Component.literal(
                    "Nebula: burrow blocks available — place manually"), true);
            PvpUtil.cooldown(id + "_alert", 40);
        }
    }

    /** Reports the state of the Nebula-native local hitbox expansion hook. */
    private static void tickHitboxes(Minecraft mc) {
        final String id = "hitboxes";
        if (!PvpUtil.on(id)) { STATUS.put(id, "Off"); return; }
        if (mc.player == null || mc.level == null) {
            STATUS.put(id, "Waiting for world");
            return;
        }
        double expansion = PvpModules.get("hitboxes_expand") / 100.0;
        STATUS.put(id, expansion > 0.0
                ? String.format(java.util.Locale.ROOT, "Local pick radius +%.2f blocks", expansion)
                : "Enabled; expansion set to zero");
    }

    public static void stopAll(Minecraft mc) {
        PvpUtil.releaseAll();
    }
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