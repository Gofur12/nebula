package dev.nebula.client.runtime;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;
import java.util.ArrayDeque;
import java.util.Deque;

/** Runtime bridge between saved module state and real client-side Minecraft hooks. */
public final class NebulaFeatureRuntime {
    private static Boolean oldAutoJump;
    private static Boolean oldVignette;
    private static long lastOptionsSave;
    private static boolean jumpWasDown;
    private static int extraJumps;
    private static boolean sprintWasDown;
    private static boolean sprintLatched;
    private static long sessionStarted = System.currentTimeMillis();
    private static long sessionTicks;
    private static int lastHealth = -1;
    private static long damageFlashUntil;
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static UUID currentPlayer;
    private static boolean worldGlowWasEnabled;

    private NebulaFeatureRuntime() {}

    public static void initialize() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "client_hud"),
                NebulaHud::render
        );
        // Keep vanilla status bars unless the custom renderer can actually draw them.
        // Custom bars are drawn by GuiMixin at the end of the GUI render.
        for (Identifier id : new Identifier[] {VanillaHudElements.HEALTH_BAR,
                VanillaHudElements.ARMOR_BAR, VanillaHudElements.FOOD_BAR}) {
            HudElementRegistry.replaceElement(id, vanilla -> (g, delta) -> {
                if (!dev.nebula.client.hud.NebulaHudBars.customActive()) vanilla.render(g, delta);
            });
        }
        // Air and mount health are not replaced by the custom renderer.
        ClientTickEvents.END_CLIENT_TICK.register(NebulaFeatureRuntime::tick);
        NebulaClient.LOGGER.info("Nebula runtime hooks registered");
    }

    public static boolean enabled(String id) {
        return (!PremiumLicense.requiresPremium(id) || PremiumLicense.isActive())
                && NebulaConfig.get().moduleStates.getOrDefault(id, false);
    }

    public static long sessionTicks() { return sessionTicks; }
    public static long sessionStarted() { return sessionStarted; }
    public static long damageFlashUntil() { return damageFlashUntil; }

    /** Records physical mouse presses while the player is in-world; this is telemetry only. */
    public static void recordMouseClick(int button) {
        long now = System.currentTimeMillis();
        if (button == org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT) LEFT_CLICKS.addLast(now);
        else if (button == org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT) RIGHT_CLICKS.addLast(now);
        pruneClicks(now);
    }

    public static int leftCps() { pruneClicks(System.currentTimeMillis()); return LEFT_CLICKS.size(); }
    public static int rightCps() { pruneClicks(System.currentTimeMillis()); return RIGHT_CLICKS.size(); }

    private static void pruneClicks(long now) {
        while (!LEFT_CLICKS.isEmpty() && now - LEFT_CLICKS.peekFirst() > 1000L) LEFT_CLICKS.removeFirst();
        while (!RIGHT_CLICKS.isEmpty() && now - RIGHT_CLICKS.peekFirst() > 1000L) RIGHT_CLICKS.removeFirst();
    }

    private static void tick(Minecraft mc) {
        if (mc == null) return;
        NebulaConfig cfg = NebulaConfig.get();
        if (mc.player == null || mc.level == null || mc.getConnection() == null
                || mc.gameMode == null || !mc.player.isAlive() || mc.player.isSpectator()
                || mc.player.level() != mc.level) {
            restoreOverrides(mc);
            currentPlayer = null;
            lastHealth = -1;
            sessionTicks = 0;
            jumpWasDown = false;
            extraJumps = 0;
            sprintWasDown = false;
            sprintLatched = false;
            LEFT_CLICKS.clear();
            RIGHT_CLICKS.clear();
            return;
        }

        if (!mc.player.getUUID().equals(currentPlayer)) {
            currentPlayer = mc.player.getUUID();
            lastHealth = Math.round(mc.player.getHealth());
            sessionStarted = System.currentTimeMillis();
            sessionTicks = 0;
            extraJumps = 0;
            jumpWasDown = false;
            sprintWasDown = false;
            sprintLatched = false;
            LEFT_CLICKS.clear();
            RIGHT_CLICKS.clear();
        }
        sessionTicks++;

        // Terrain meshes are cached: rebuild once when the independent toggle changes.
        boolean worldGlow = enabled("world_glow");
        if (worldGlow != worldGlowWasEnabled && mc.levelRenderer != null) {
            worldGlowWasEnabled = worldGlow;
            mc.levelRenderer.allChanged();
        }

        applyClientOptions(mc);
        updateMovement(mc);
        updateDamageFlash(mc);

        if (mc.options != null && System.currentTimeMillis() - lastOptionsSave > 30000) {
            lastOptionsSave = System.currentTimeMillis();
            if (cfg.autoSave) NebulaConfig.save();
        }
    }

    private static void applyClientOptions(Minecraft mc) {
        if (mc.options == null) return;

        boolean autoJump = enabled("auto_jump");
        if (autoJump) {
            if (oldAutoJump == null) oldAutoJump = mc.options.autoJump().get();
            if (!mc.options.autoJump().get()) mc.options.autoJump().set(true);
        } else if (oldAutoJump != null) {
            mc.options.autoJump().set(oldAutoJump);
            oldAutoJump = null;
        }

        boolean noVignette = enabled("no_vignette");
        if (noVignette) {
            if (oldVignette == null) oldVignette = mc.options.vignette().get();
            if (mc.options.vignette().get()) mc.options.vignette().set(false);
        } else if (oldVignette != null) {
            mc.options.vignette().set(oldVignette);
            oldVignette = null;
        }
    }

    private static void updateMovement(Minecraft mc) {
        if (mc == null) return;
        var player = mc.player;
        if (player == null || mc.options == null || mc.level == null || mc.gameMode == null
                || mc.getConnection() == null || !player.isAlive() || player.isSpectator()
                || player.level() != mc.level) {
            jumpWasDown = false;
            sprintWasDown = false;
            sprintLatched = false;
            extraJumps = 0;
            return;
        }
        // A GUI owns keyboard focus: movement assists must not latch keys or
        // alter sprint/jump state until the player returns to the world.
        boolean controlsActive = mc.screen == null && player.isAlive()
                && !player.isPassenger() && !player.isSpectator()
                && mc.getConnection() != null && mc.gameMode != null
                && player.level() == mc.level;
        boolean sprintModule = enabled("toggle_sprint") && controlsActive;
        boolean sprintDown = controlsActive && mc.options.keySprint.isDown();
        if (sprintModule && sprintDown && !sprintWasDown) sprintLatched = !sprintLatched;
        if (sprintModule) {
            if (sprintLatched && player.getFoodData().getFoodLevel() > 6) player.setSprinting(true);
            else if (!sprintLatched) player.setSprinting(false);
        } else {
            sprintLatched = false;
        }
        sprintWasDown = sprintDown;

        // Run Fast is a client-side sprint assist; vanilla hunger and server movement
        // validation still apply. It never fabricates speed packets or bypasses checks.
        if (controlsActive && enabled("run_fast") && player.getFoodData().getFoodLevel() > 6
                && !player.isCrouching()) {
            player.setSprinting(true);
        }

        boolean tripleJump = enabled("triple_jump") && controlsActive;
        boolean jumpDown = controlsActive && mc.options.keyJump.isDown();
        if (player.onGround()) extraJumps = 0;
        if (tripleJump && jumpDown && !jumpWasDown
                && !player.onGround() && extraJumps < 2) {
            Vec3 velocity = player.getDeltaMovement();
            player.setDeltaMovement(velocity.x, 0.42, velocity.z);
            extraJumps++;
        }
        jumpWasDown = jumpDown;
    }

    private static void updateDamageFlash(Minecraft mc) {
        if (mc == null || mc.player == null || mc.level == null || mc.getConnection() == null
                || !mc.player.isAlive() || mc.player.level() != mc.level) return;
        int health = Math.round(mc.player.getHealth());
        if (lastHealth >= 0 && health < lastHealth) damageFlashUntil = System.currentTimeMillis() + 350;
        lastHealth = health;
    }

    private static void restoreOverrides(Minecraft mc) {
        if (mc.options == null) return;
        if (oldAutoJump != null) mc.options.autoJump().set(oldAutoJump);
        if (oldVignette != null) mc.options.vignette().set(oldVignette);
        oldAutoJump = null;
        oldVignette = null;
    }

    public static int ping(Minecraft mc) {
        if (mc == null || mc.player == null || mc.level == null || mc.getConnection() == null
                || mc.player.level() != mc.level || !mc.player.isAlive()) return -1;
        PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        return info == null ? -1 : info.getLatency();
    }

    public static int count(Inventory inv, Item item) {
        if (inv == null || item == null) return 0;
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var stack = inv.getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    public static int potionCount(Inventory inv) {
        if (inv == null) return 0;
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var stack = inv.getItem(i);
            if (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION)) {
                total += stack.getCount();
            }
        }
        return total;
    }
}
