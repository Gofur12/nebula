package dev.nebula.client.runtime;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.PremiumLicense;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

/** Shared helpers for the PvP modules. Nothing here hides, randomises or disguises an action. */
final class PvpUtil {
    private PvpUtil() {}

    static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    /** Placement reach, kept below the vanilla block interaction range. */

    static final Predicate<ItemStack> OBSIDIAN =
            s -> s.is(Items.OBSIDIAN) || s.is(Items.CRYING_OBSIDIAN) || s.is(Items.NETHERITE_BLOCK);
    static final Predicate<ItemStack> SELF_TRAP_BLOCKS =
            s -> s.is(Items.OBSIDIAN) || s.is(Items.NETHERITE_BLOCK);
    static final Predicate<ItemStack> COBWEB = s -> s.is(Items.COBWEB);
    static final Predicate<ItemStack> STRING = s -> s.is(Items.STRING);
    static final Predicate<ItemStack> BUTTON_OR_PRESSURE_PLATE = s -> {
        Block block = Block.byItem(s.getItem());
        return block instanceof BasePressurePlateBlock || block instanceof ButtonBlock;
    };
    static final Predicate<ItemStack> ANVIL =
            s -> s.is(Items.ANVIL) || s.is(Items.CHIPPED_ANVIL) || s.is(Items.DAMAGED_ANVIL);
    static final Predicate<ItemStack> PICKAXE = s -> s.is(ItemTags.PICKAXES);
    static final Predicate<ItemStack> TOTEM = s -> s.is(Items.TOTEM_OF_UNDYING);
    static final Predicate<ItemStack> CRYSTAL = s -> s.is(Items.END_CRYSTAL);

    static long ticks;
    private static int claimedActions;
    private static final Map<String, Integer> WAIT = new HashMap<>();
    private static final Map<KeyMapping, Integer> HELD = new HashMap<>();

    // ------------------------------------------------------------------ per-tick bookkeeping

    static void beginTick() {
        ticks++;
        claimedActions = 0;
        WAIT.replaceAll((k, v) -> Math.max(0, v - 1));
        var it = HELD.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            int left = e.getValue() - 1;
            if (left <= 0) { e.getKey().setDown(false); it.remove(); } else e.setValue(left);
        }
    }

    /** Claims a bounded number of ordinary game interactions for this tick. */
    static boolean claim() {
        return claim(1);
    }

    static boolean claim(int budget) {
        return claimBatch(1, budget);
    }

    /** Reserves every interaction in a multi-click inventory transaction at once. */
    static boolean claimBatch(int actions, int budget) {
        int requested = Math.max(1, actions);
        int limit = Math.max(1, budget);
        if (claimedActions + requested > limit) return false;
        claimedActions += requested;
        return true;
    }

    static boolean cooling(String key) {
        return WAIT.getOrDefault(key, 0) > 0;
    }

    static void cooldown(String key, int ticks) {
        WAIT.put(key, Math.max(1, ticks));
    }

    static void resetCooldown(String key) {
        WAIT.remove(key);
    }

    static void hold(KeyMapping key, int forTicks) {
        key.setDown(true);
        HELD.put(key, forTicks);
    }

    static void releaseAll() {
        for (KeyMapping k : HELD.keySet()) k.setDown(false);
        HELD.clear();
        WAIT.clear();
    }

    static boolean on(String id) {
        if (PremiumLicense.requiresPremium(id) && !PremiumLicense.isActive()) return false;
        return NebulaConfig.get().moduleStates.getOrDefault(id, false);
    }

    static int opt(String key) {
        return PvpModules.get(key);
    }

    static boolean flag(String key) {
        return PvpModules.get(key) != 0;
    }

    static void off(String id) {
        NebulaConfig.get().moduleStates.put(id, false);
        NebulaConfig.save();
    }

    // ------------------------------------------------------------------ inventory

    static int hotbar(Inventory inv, Predicate<ItemStack> f) {
        for (int i = 0; i < 9; i++) if (f.test(inv.getItem(i))) return i;
        return -1;
    }

    static boolean has(Inventory inv, Predicate<ItemStack> f) {
        for (int i = 0; i < 36; i++) if (f.test(inv.getItem(i))) return true;
        return false;
    }

    /** Standard inventory swap-with-offhand action (same as Auto Totem). */
    static boolean swapToOffhand(Minecraft mc, Predicate<ItemStack> f) {
        Player p = mc.player;
        if (p == null || mc.level == null || mc.gameMode == null || mc.getConnection() == null
                || mc.screen != null || !p.isAlive() || p.isSpectator()
                || p.level() != mc.level || p.containerMenu != p.inventoryMenu
                || !p.inventoryMenu.getCarried().isEmpty()) return false;
        Inventory inv = p.getInventory();
        int found = -1;
        for (int i = 9; i < 36 && found < 0; i++) if (f.test(inv.getItem(i))) found = i;
        for (int i = 0; i < 9 && found < 0; i++) if (f.test(inv.getItem(i))) found = i;
        if (found < 0 || !f.test(inv.getItem(found))) return false;
        int menuSlot = found < 9 ? 36 + found : found;
        mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, menuSlot, 40, ClickType.SWAP, p);
        return true;
    }

    // ------------------------------------------------------------------ targets

    static boolean isFriend(Player other) {
        String name = other.getGameProfile().name().toLowerCase(Locale.ROOT);
        for (String f : NebulaConfig.get().triggerFriends) if (f.trim().toLowerCase(Locale.ROOT).equals(name)) return true;
        return false;
    }

    static boolean validTarget(Player self, Entity e, boolean players, boolean hostiles, boolean passives) {
        if (self == null || !self.isAlive() || e == null || e == self || e.level() != self.level()
                || !(e instanceof LivingEntity le) || !le.isAlive() || le.isSpectator()) return false;
        if (e.getType() == EntityType.ARMOR_STAND) return false;
        if (e instanceof Player other) return players && !isFriend(other);
        if (e instanceof Enemy) return hostiles;
        return passives;
    }

    static LivingEntity nearestLivingTarget(Minecraft mc, double range, boolean players, boolean hostiles) {
        if (mc == null || mc.player == null || mc.level == null || mc.gameMode == null
                || mc.getConnection() == null || !mc.player.isAlive() || mc.player.isSpectator()
                || mc.player.level() != mc.level) return null;
        Player self = mc.player;
        LivingEntity best = null;
        double bestDistance = range * range;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity target) || !validTarget(self, target, players, hostiles, false)) continue;
            double distance = target.distanceToSqr(self);
            if (distance <= bestDistance) {
                best = target;
                bestDistance = distance;
            }
        }
        return best;
    }

    static Player nearestEnemy(Minecraft mc, double range) {
        if (mc == null || mc.player == null || mc.level == null || mc.gameMode == null
                || mc.getConnection() == null || !mc.player.isAlive() || mc.player.isSpectator()
                || mc.player.level() != mc.level) return null;
        Player self = mc.player;
        Player best = null;
        double bestD = range;
        for (Player o : mc.level.players()) {
            if (o == self || o.level() != mc.level || !o.isAlive() || o.isSpectator() || isFriend(o)) continue;
            double d = o.distanceTo(self);
            if (d <= bestD) { best = o; bestD = d; }
        }
        return best;
    }

    static Player lowestHealthEnemy(Minecraft mc, double range) {
        if (mc == null || mc.player == null || mc.level == null || mc.gameMode == null
                || mc.getConnection() == null || !mc.player.isAlive() || mc.player.isSpectator()
                || mc.player.level() != mc.level) return null;
        Player self = mc.player;
        Player best = null;
        double bestHealth = Double.MAX_VALUE;
        for (Player other : mc.level.players()) {
            if (other == self || other.level() != mc.level || !other.isAlive() || other.isSpectator() || isFriend(other)
                    || other.distanceTo(self) > range) continue;
            double health = other.getHealth() + other.getAbsorptionAmount();
            if (health < bestHealth) { best = other; bestHealth = health; }
        }
        return best;
    }

    // ------------------------------------------------------------------ geometry and damage

    static void look(Player p, Vec3 target) {
        Vec3 eye = p.getEyePosition();
        double dx = target.x - eye.x, dy = target.y - eye.y, dz = target.z - eye.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        p.setYRot((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D));
        p.setXRot((float) Mth.clamp(-Math.toDegrees(Math.atan2(dy, h)), -90.0D, 90.0D));
    }

    /**
     * Rough explosion damage at {@code e} (vanilla formula, full exposure, armor reduction without enchantments).
     * It ignores blocks in the way, so it over-estimates; treat it as a conservative guide.
     */
    static float estimate(Vec3 center, LivingEntity e, float power) {
        double diameter = power * 2.0D;
        double d = Math.sqrt(e.distanceToSqr(center)) / diameter;
        if (d > 1.0D) return 0.0F;
        double impact = 1.0D - d;
        float dmg = (float) ((int) ((impact * impact + impact) / 2.0D * 7.0D * diameter + 1.0D));
        float armor = (float) e.getAttributeValue(Attributes.ARMOR);
        float tough = (float) e.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        float f = 2.0F + tough / 4.0F;
        float g = Mth.clamp(armor - dmg / f, armor * 0.2F, 20.0F);
        return dmg * (1.0F - g / 25.0F);
    }

    static boolean explosiveBeds(Minecraft mc) {
        return mc != null && mc.level != null && mc.level.dimension() != Level.OVERWORLD;
    }

    static boolean explosiveAnchors(Minecraft mc) {
        return mc != null && mc.level != null && mc.level.dimension() != Level.NETHER;
    }

    // ------------------------------------------------------------------ block placing

    private static boolean interactive(BlockState s) {
        var b = s.getBlock();
        return b instanceof EntityBlock || b instanceof AnvilBlock || b instanceof CraftingTableBlock
                || b instanceof BedBlock || b instanceof DoorBlock || b instanceof TrapDoorBlock
                || b instanceof FenceGateBlock || b instanceof ButtonBlock || b instanceof LeverBlock;
    }

    /**
     * Places one block at {@code pos} by right-clicking a neighbouring block face within reach.
     * No view change, no packets other than the normal hotbar switch and use-item-on.
     * @return true when vanilla accepts the placement interaction
     */
    static boolean place(Minecraft mc, BlockPos pos, Predicate<ItemStack> item) {
        Player p = mc.player;
        Level level = mc.level;
        if (p == null || level == null || mc.gameMode == null || mc.getConnection() == null
                || mc.screen != null || !p.isAlive() || p.isSpectator()
                || p.level() != level || p.containerMenu != p.inventoryMenu
                || !p.inventoryMenu.getCarried().isEmpty() || pos == null) return false;
        if (!level.getBlockState(pos).canBeReplaced()) return false;
        Inventory inv = p.getInventory();
        int slot = hotbar(inv, item);
        if (slot < 0) return false;
        boolean allowEntityOverlap = item == COBWEB || item == STRING || item == BUTTON_OR_PRESSURE_PLATE
                || inv.getItem(slot).is(Items.COBWEB);
        if (!allowEntityOverlap && !level.getEntitiesOfClass(LivingEntity.class, new AABB(pos), e -> !e.isSpectator()).isEmpty()) return false;
        Vec3 eye = p.getEyePosition();
        for (Direction d : Direction.values()) {
            BlockPos n = pos.relative(d);
            BlockState ns = level.getBlockState(n);
            if (ns.isAir() || ns.canBeReplaced() || interactive(ns)) continue;
            Direction face = d.getOpposite();
            Vec3 hit = Vec3.atCenterOf(n).add(face.getStepX() * 0.5D, face.getStepY() * 0.5D, face.getStepZ() * 0.5D);
            if (eye.distanceTo(hit) > p.blockInteractionRange()) continue;
            BlockHitResult visibleFace = level.clip(new net.minecraft.world.level.ClipContext(
                    eye, hit, net.minecraft.world.level.ClipContext.Block.OUTLINE,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, p));
            if (!visibleFace.getBlockPos().equals(n) || visibleFace.getDirection() != face) continue;
            int previousSlot = inv.getSelectedSlot();
            inv.setSelectedSlot(slot);
            boolean accepted;
            try {
                var result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(hit, face, n, false));
                accepted = result.consumesAction();
                if (accepted) p.swing(InteractionHand.MAIN_HAND);
            } finally {
                // Restore the player's selected slot even if the interaction path throws.
                inv.setSelectedSlot(previousSlot);
            }
            if (accepted) return true;
        }
        return false;
    }

    static int pending(Level level, List<BlockPos> cells) {
        if (level == null || cells == null || cells.isEmpty()) return 0;
        int n = 0;
        for (BlockPos c : cells) if (level.getBlockState(c).canBeReplaced()) n++;
        return n;
    }

    /** Places up to {@code budget} blocks, in list order (list earlier cells that later ones lean on first). */
    static int fill(Minecraft mc, List<BlockPos> cells, Predicate<ItemStack> item, int budget) {
        if (mc == null || mc.player == null || mc.level == null || mc.gameMode == null
                || mc.getConnection() == null || !mc.player.isAlive() || mc.player.isSpectator()
                || mc.player.level() != mc.level || cells == null || item == null || budget <= 0) return 0;
        int placed = 0;
        for (BlockPos c : cells) {
            if (placed >= budget) break;
            if (!mc.level.getBlockState(c).canBeReplaced()) continue;
            if (place(mc, c, item)) placed++;
        }
        return placed;
    }

    /** Obsidian cage around {@code feet}: ring at feet level, ring at head level, then the roof. */
    static List<BlockPos> cage(BlockPos feet) {
        List<BlockPos> c = new ArrayList<>();
        for (Direction d : SIDES) c.add(feet.relative(d));
        for (Direction d : SIDES) c.add(feet.above().relative(d));
        c.add(feet.above(2).relative(Direction.NORTH));
        c.add(feet.above(2));
        return c;
    }

    static boolean floorSturdy(Level level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }
}
