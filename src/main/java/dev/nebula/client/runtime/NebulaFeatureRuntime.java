package dev.nebula.client.runtime;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.particles.DustParticleOptions;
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
    private static ParticleStatus oldParticles;
    private static Double oldEntityDistance;
    private static Integer oldWeatherRadius;
    private static Integer oldRenderDistance;
    private static Integer oldSimulationDistance;
    private static Integer oldFrameRateLimit;
    private static CloudStatus oldCloudStatus;
    private static Boolean oldHideLightning;
    private static Boolean oldAutoJump;
    private static Boolean oldVignette;
    private static boolean autoRenderWasEnabled;
    private static boolean autoSimulationWasEnabled;
    private static long lastAutoTune;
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
    private static Long savedWorldTime;
    private static int lastAppliedSkyTime = -1;

    private NebulaFeatureRuntime() {}

    public static void initialize() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "client_hud"),
                NebulaHud::render
        );
        ClientTickEvents.END_CLIENT_TICK.register(NebulaFeatureRuntime::tick);
        NebulaClient.LOGGER.info("Nebula runtime hooks registered");
    }

    public static boolean enabled(String id) {
        return NebulaConfig.get().moduleStates.getOrDefault(id, false);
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
        NebulaConfig cfg = NebulaConfig.get();
        if (mc.player == null || mc.level == null) {
            restoreOverrides(mc);
            restoreWorldTime(mc);
            currentPlayer = null;
            lastHealth = -1;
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
        }
        sessionTicks++;

        applyClientOptions(mc);
        updateAutomaticPerformance(mc, cfg);
        updateMovement(mc);
        updateCosmetics(mc, cfg);
        updateDamageFlash(mc);
        applyCustomWorldTime(mc, cfg);

        if (mc.options != null && System.currentTimeMillis() - lastOptionsSave > 5000) {
            lastOptionsSave = System.currentTimeMillis();
            if (cfg.autoSave) NebulaConfig.save();
        }
    }

    private static void applyClientOptions(Minecraft mc) {
        if (mc.options == null) return;

        boolean fpsBooster = enabled("fps_booster");
        boolean automaticParticles = enabled("automatic_particle_adjustment");
        boolean particles = enabled("particle_control") || enabled("particle_optimization")
                || automaticParticles || fpsBooster;
        if (particles) {
            if (oldParticles == null) oldParticles = mc.options.particles().get();
            if (!automaticParticles) mc.options.particles().set(ParticleStatus.MINIMAL);
        } else if (oldParticles != null) {
            mc.options.particles().set(oldParticles);
            oldParticles = null;
        }

        boolean autoEntityDistance = enabled("automatic_entity_distance");
        boolean entities = enabled("entity_optimization") || autoEntityDistance || fpsBooster;
        if (entities) {
            if (oldEntityDistance == null) oldEntityDistance = mc.options.entityDistanceScaling().get();
            if (!autoEntityDistance) mc.options.entityDistanceScaling().set(0.5);
        } else if (oldEntityDistance != null) {
            mc.options.entityDistanceScaling().set(oldEntityDistance);
            oldEntityDistance = null;
        }

        boolean weather = enabled("weather_optimization") || fpsBooster;
        if (weather) {
            if (oldWeatherRadius == null) oldWeatherRadius = mc.options.weatherRadius().get();
            if (oldHideLightning == null) oldHideLightning = mc.options.hideLightningFlash().get();
            mc.options.weatherRadius().set(3);
            mc.options.hideLightningFlash().set(true);
        } else if (oldWeatherRadius != null || oldHideLightning != null) {
            if (oldWeatherRadius != null) mc.options.weatherRadius().set(oldWeatherRadius);
            if (oldHideLightning != null) mc.options.hideLightningFlash().set(oldHideLightning);
            oldWeatherRadius = null;
            oldHideLightning = null;
        }

        boolean clouds = enabled("cloud_optimization") || fpsBooster;
        if (clouds) {
            if (oldCloudStatus == null) oldCloudStatus = mc.options.cloudStatus().get();
            mc.options.cloudStatus().set(CloudStatus.OFF);
        } else if (oldCloudStatus != null) {
            mc.options.cloudStatus().set(oldCloudStatus);
            oldCloudStatus = null;
        }

        boolean autoJump = enabled("auto_jump");
        if (autoJump) {
            if (oldAutoJump == null) oldAutoJump = mc.options.autoJump().get();
            mc.options.autoJump().set(true);
        } else if (oldAutoJump != null) {
            mc.options.autoJump().set(oldAutoJump);
            oldAutoJump = null;
        }

        boolean noVignette = enabled("no_vignette");
        if (noVignette) {
            if (oldVignette == null) oldVignette = mc.options.vignette().get();
            mc.options.vignette().set(false);
        } else if (oldVignette != null) {
            mc.options.vignette().set(oldVignette);
            oldVignette = null;
        }

        boolean fpsCap = enabled("smooth_fps");
        if (fpsCap) {
            if (oldFrameRateLimit == null) oldFrameRateLimit = mc.options.framerateLimit().get();
            mc.options.framerateLimit().set(Math.max(30, Math.min(144, NebulaConfig.get().targetUiFps)));
        } else if (oldFrameRateLimit != null) {
            mc.options.framerateLimit().set(oldFrameRateLimit);
            oldFrameRateLimit = null;
        }
    }

    private static void updateAutomaticPerformance(Minecraft mc, NebulaConfig cfg) {
        if (mc.options == null || System.currentTimeMillis() - lastAutoTune < 2000) return;
        lastAutoTune = System.currentTimeMillis();
        int fps = mc.getFps();
        boolean autoRender = enabled("automatic_render_distance");
        boolean autoSimulation = enabled("automatic_simulation_distance");
        boolean autoParticles = enabled("automatic_particle_adjustment");
        boolean autoEntityDistance = enabled("automatic_entity_distance");

        if (autoRender) {
            if (oldRenderDistance == null) oldRenderDistance = mc.options.renderDistance().get();
            int current = mc.options.renderDistance().get();
            int desired = Math.max(2, Math.min(32, cfg.renderDistance));
            if (fps > 0 && fps < Math.max(30, cfg.targetUiFps - 20)) desired = Math.max(2, current - 1);
            else if (fps >= cfg.targetUiFps && current < desired) desired = Math.min(desired, current + 1);
            mc.options.renderDistance().set(desired);
        } else if (autoRenderWasEnabled) {
            if (oldRenderDistance != null) mc.options.renderDistance().set(oldRenderDistance);
            oldRenderDistance = null;
        }
        autoRenderWasEnabled = autoRender;

        if (autoSimulation) {
            if (oldSimulationDistance == null) oldSimulationDistance = mc.options.simulationDistance().get();
            int current = mc.options.simulationDistance().get();
            int desired = Math.max(5, Math.min(32, cfg.simulationDistance));
            if (fps > 0 && fps < Math.max(30, cfg.targetUiFps - 20)) desired = Math.max(5, current - 1);
            else if (fps >= cfg.targetUiFps && current < desired) desired = Math.min(desired, current + 1);
            mc.options.simulationDistance().set(desired);
        } else if (autoSimulationWasEnabled) {
            if (oldSimulationDistance != null) mc.options.simulationDistance().set(oldSimulationDistance);
            oldSimulationDistance = null;
        }
        autoSimulationWasEnabled = autoSimulation;

        if (autoParticles) {
            if (oldParticles == null) oldParticles = mc.options.particles().get();
            mc.options.particles().set(fps > 0 && fps < cfg.targetUiFps - 15
                    ? ParticleStatus.MINIMAL : ParticleStatus.DECREASED);
        }

        if (autoEntityDistance) {
            if (oldEntityDistance == null) oldEntityDistance = mc.options.entityDistanceScaling().get();
            double desired = fps > 0 && fps < cfg.targetUiFps - 15 ? 0.5 : oldEntityDistance;
            mc.options.entityDistanceScaling().set(desired);
        }
    }

    private static void updateMovement(Minecraft mc) {
        var player = mc.player;
        if (player == null || mc.options == null) return;
        boolean sprintModule = enabled("toggle_sprint");
        boolean sprintDown = mc.options.keySprint.isDown();
        if (sprintModule && sprintDown && !sprintWasDown) sprintLatched = !sprintLatched;
        if (sprintModule) {
            if (sprintLatched && player.getFoodData().getFoodLevel() > 6) player.setSprinting(true);
            else if (!sprintLatched) player.setSprinting(false);
        } else {
            sprintLatched = false;
        }
        sprintWasDown = sprintDown;

        boolean tripleJump = enabled("triple_jump");
        boolean jumpDown = mc.options.keyJump.isDown();
        if (player.onGround()) extraJumps = 0;
        if (tripleJump && mc.hasSingleplayerServer() && jumpDown && !jumpWasDown
                && !player.onGround() && extraJumps < 2) {
            Vec3 velocity = player.getDeltaMovement();
            player.setDeltaMovement(velocity.x, 0.42, velocity.z);
            extraJumps++;
        }
        jumpWasDown = jumpDown;
    }

    private static void updateCosmetics(Minecraft mc, NebulaConfig cfg) {
        var p = mc.player;
        if (p == null || mc.level == null || mc.level.getGameTime() % 3 != 0) return;
        Vec3 velocity = p.getDeltaMovement();
        boolean moving = velocity.horizontalDistanceSqr() > 0.0025 && p.onGround();
        boolean running = p.isSprinting();
        double x = p.getX() - velocity.x * 0.35;
        double y = p.getY() + 0.08;
        double z = p.getZ() - velocity.z * 0.35;
        float scale = switch (cfg.trailStyle) {
            case 1 -> 0.55F;
            case 2 -> 1.35F;
            case 3 -> 0.9F;
            case 4 -> 1.7F;
            default -> 1.0F;
        };
        int color = cfg.trailColor & 0xFFFFFF;
        DustParticleOptions dust = new DustParticleOptions(color, scale);

        if (moving && ((running && cfg.runTrail) || (!running && cfg.walkTrail))) {
            mc.level.addParticle(dust, x, y, z, 0.0, 0.015, 0.0);
        }
        if (!p.onGround() && velocity.y > 0.12 && cfg.jumpTrail) {
            mc.level.addParticle(dust, x, y, z, 0.0, 0.04, 0.0);
        }
        if (!p.onGround() && velocity.y < -0.12 && cfg.fallTrail) {
            mc.level.addParticle(dust, x, y, z, 0.0, 0.02, 0.0);
        }
    }

    private static void applyCustomWorldTime(Minecraft mc, NebulaConfig cfg) {
        if (!cfg.customSky || !mc.hasSingleplayerServer()) {
            restoreWorldTime(mc);
            return;
        }
        var server = mc.getSingleplayerServer();
        if (server == null) return;
        server.execute(() -> {
            if (savedWorldTime == null) savedWorldTime = server.overworld().getDayTime();
            if (lastAppliedSkyTime != cfg.skyTime) {
                server.overworld().setDayTime(cfg.skyTime);
                lastAppliedSkyTime = cfg.skyTime;
            }
        });
    }

    private static void restoreWorldTime(Minecraft mc) {
        if (savedWorldTime == null) return;
        var server = mc.getSingleplayerServer();
        long restore = savedWorldTime;
        savedWorldTime = null;
        lastAppliedSkyTime = -1;
        if (server != null) server.execute(() -> server.overworld().setDayTime(restore));
    }

    private static void updateDamageFlash(Minecraft mc) {
        if (mc.player == null) return;
        int health = Math.round(mc.player.getHealth());
        if (lastHealth >= 0 && health < lastHealth) damageFlashUntil = System.currentTimeMillis() + 350;
        lastHealth = health;
    }

    private static void restoreOverrides(Minecraft mc) {
        if (mc.options == null) return;
        if (oldParticles != null) mc.options.particles().set(oldParticles);
        if (oldEntityDistance != null) mc.options.entityDistanceScaling().set(oldEntityDistance);
        if (oldWeatherRadius != null) mc.options.weatherRadius().set(oldWeatherRadius);
        if (oldHideLightning != null) mc.options.hideLightningFlash().set(oldHideLightning);
        if (oldAutoJump != null) mc.options.autoJump().set(oldAutoJump);
        if (oldVignette != null) mc.options.vignette().set(oldVignette);
        if (oldCloudStatus != null) mc.options.cloudStatus().set(oldCloudStatus);
        if (oldFrameRateLimit != null) mc.options.framerateLimit().set(oldFrameRateLimit);
        oldParticles = null;
        oldEntityDistance = null;
        oldWeatherRadius = null;
        oldHideLightning = null;
        oldAutoJump = null;
        oldVignette = null;
        oldCloudStatus = null;
        oldFrameRateLimit = null;
        if (oldRenderDistance != null) mc.options.renderDistance().set(oldRenderDistance);
        if (oldSimulationDistance != null) mc.options.simulationDistance().set(oldSimulationDistance);
        oldRenderDistance = null;
        oldSimulationDistance = null;
        autoRenderWasEnabled = false;
        autoSimulationWasEnabled = false;
    }

    public static int ping(Minecraft mc) {
        if (mc.player == null || mc.getConnection() == null) return -1;
        PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        return info == null ? -1 : info.getLatency();
    }

    public static int count(Inventory inv, Item item) {
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var stack = inv.getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    public static int potionCount(Inventory inv) {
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
