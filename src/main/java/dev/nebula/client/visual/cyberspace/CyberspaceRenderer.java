package dev.nebula.client.visual.cyberspace;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.levelgen.Heightmap;


/**
 * Camera-independent, world-anchored animated circuit field.
 *
 * The first implementation deliberately uses Fabric's supported world-render event and
 * vanilla line render type: no framebuffer, custom shader, block mutation, or GL state changes.
 */
public final class CyberspaceRenderer {
    private static final int GRID_STEP = 1;
    private static final double SURFACE_OFFSET = 0.025;

    private static boolean registered;
    private static Boolean lastMaterialEnabled;
    private static long animationEpochNanos;
    private static long lastFadeNanos;
    private static double opacity;
    private static double lastGroundY = Double.NaN;
    private static final double[] PULSE_POINT = new double[2];
    private static final double[] PULSE_NEXT = new double[2];
    private static final double[] PULSE_HEAD = new double[2];
    // Reused per-frame height samples: both circuit passes share the same local terrain scan.
    private static final int[][] SURFACE_HEIGHT_CACHE = new int[21][21];
    private static int surfaceCacheBaseX = Integer.MIN_VALUE;
    private static int surfaceCacheBaseZ = Integer.MIN_VALUE;
    private static long surfaceCacheSampleNanos;

    private CyberspaceRenderer() {}

    public static void initialize() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(CyberspaceRenderer::render);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean materialEnabled = NebulaConfig.get().cyberspaceEnabled
                    && NebulaConfig.get().cyberspaceGroundEnabled;
            if (lastMaterialEnabled == null) {
                lastMaterialEnabled = materialEnabled;
                if (!materialEnabled) return;
            } else if (lastMaterialEnabled == materialEnabled) {
                return;
            } else {
                lastMaterialEnabled = materialEnabled;
            }
            // The material mixin runs while chunk meshes are baked. Rebuild once when
            // the toggle changes so already-cached vanilla chunks receive the new palette.
            if (client.level != null && client.levelRenderer != null) {
                client.levelRenderer.allChanged();
            }
        });
    }

    private static void render(WorldRenderContext context) {
        NebulaConfig cfg = NebulaConfig.get();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || context.consumers() == null) return;
        long now = System.nanoTime();
        if (lastFadeNanos == 0L) lastFadeNanos = now;
        double fadeStep = Math.min(1.0, (double) (now - lastFadeNanos) / 450_000_000L);
        lastFadeNanos = now;
        boolean targetEnabled = cfg.cyberspaceEnabled && cfg.cyberspaceGroundEnabled;
        opacity = Math.max(0.0, Math.min(1.0, opacity + (targetEnabled ? fadeStep : -fadeStep)));
        if (opacity <= 0.001) return;

        Vec3 camera = mc.gameRenderer.getMainCamera().position();
        double centerX = mc.player.getX();
        double centerZ = mc.player.getZ();
        // Lock the grid to the last grounded surface while jumping; refresh on landing or teleport.
        double playerY = mc.player.getY();
        if (mc.player.onGround() || Double.isNaN(lastGroundY)
                || Math.abs(playerY - lastGroundY) > 6.0) {
            lastGroundY = Math.floor(playerY) + SURFACE_OFFSET;
        }
        double groundY = lastGroundY;
        if (animationEpochNanos == 0L) animationEpochNanos = System.nanoTime();
        double time = (System.nanoTime() - animationEpochNanos) / 1_000_000_000.0;

        PoseStack matrices = context.matrices();
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        PoseStack.Pose pose = matrices.last();
        MultiBufferSource lines = context.consumers();


        int density = Math.max(25, Math.min(100, cfg.cyberspaceEffectDensity));
        // Keep a hard vertex budget for mobile GPUs; density controls detail, not an unbounded radius.
        // Match the full Cyberspace footprint to Minecraft's configured chunk render distance.
        // The detailed center tiles remain locally bounded; the surrounding field scales with chunks.
        int renderChunks = Math.max(2, mc.options.renderDistance().get());
        int radius = renderChunks * 16;
        int baseAlpha = (int) Math.max(110, Math.min(245, 110 + cfg.cyberspaceGlowIntensity * 1.35));
        int alpha = (int) (baseAlpha * opacity);
        double speed = Math.max(0.25, Math.min(3.0, cfg.cyberspaceAnimationSpeed / 100.0));

        // World-anchored grid. Integer world coordinates keep the pattern from sliding with camera motion.
        int minX = (int) Math.floor(centerX) - radius;
        int maxX = (int) Math.floor(centerX) + radius;
        int minZ = (int) Math.floor(centerZ) - radius;
        int maxZ = (int) Math.floor(centerZ) + radius;

        // The old continuous floor grid flattened the entire scene into one plane.
        // The terrain is now built from individual raised tiles below; do not draw
        // another player-height wireframe over their geometry.

        drawTransitionBoundary(mc, lines, pose, minX, maxX, minZ, maxZ,
                time, speed, opacity);
        drawConversionWave(mc, lines, pose, centerX, centerZ, groundY,
                radius, time, speed, opacity);
        if (cfg.cyberspaceCircuitEnabled) {
            int baseX = (int) Math.floor(centerX);
            int baseZ = (int) Math.floor(centerZ);
            sampleSurfaceHeights(mc, baseX, baseZ);
            drawDepth(mc, lines, pose, baseX, baseZ, density, time, speed, opacity);
            drawBlockTiles(mc, lines, pose, baseX, baseZ, density, opacity);
            int terrainGridRadius = radius;
            drawTerrainGrid(mc, lines, pose, baseX, baseZ, terrainGridRadius, density, opacity);
            drawBlockSurfaceCircuits(mc, lines, pose, baseX, baseZ,
                    density, time, speed, opacity);
            drawBlockSideCircuits(mc, lines, pose, baseX, baseZ,
                    density, time, speed, opacity);
        }
        if (cfg.cyberspaceCircuitEnabled) {
            drawCircuit(mc, lines, pose, minX, maxX, minZ, maxZ, time, speed, baseAlpha, density, opacity);
        }
        if (cfg.cyberspaceCircuitEnabled) {
            drawCircuitComponents(mc, lines, pose, minX, maxX, minZ, maxZ,
                    time, speed, density, opacity);
        }
        if (cfg.cyberspaceEnergyEnabled) {
            drawEnergyPulses(mc, lines, pose, minX, maxX, minZ, maxZ, time, speed, opacity);
        }
        if (cfg.cyberspaceScanEnabled) {
            drawScan(mc, lines, pose, minX, maxX, minZ, maxZ, time, speed, opacity);
        }
        drawDigitalParticles(mc, lines, pose, centerX, centerZ, time, speed, density, opacity);

        matrices.popPose();
    }


    /**
     * Expanding/retracting conversion wave. The ring advances with the material
     * fade so the floor appears to digitize outward instead of simply fading in.
     * Sparse vertical signal pillars add depth without replacing the terrain.
     */
    private static void drawConversionWave(Minecraft mc, MultiBufferSource out, PoseStack.Pose pose,
                                           double cx, double cz, double groundY, int radius,
                                           double time, double speed, double opacity) {
        if (opacity <= 0.015 || opacity >= 0.995) return;
        // Opacity rises on activation and falls on deactivation, so the same
        // radius mapping naturally expands in and retracts out in reverse.
        double waveRadius = 2.0 + opacity * (radius * 1.35);
        double pulse = 0.5 + 0.5 * Math.sin(time * speed * 3.2);
        int segments = 64;
        int core = argb((int) (opacity * (145 + pulse * 95)), 220, 195, 255);
        int outer = argb((int) (opacity * (55 + pulse * 85)), 135, 75, 255);
        double previousX = cx + waveRadius;
        double previousZ = cz;
        for (int i = 1; i <= segments; i++) {
            double angle = Math.PI * 2.0 * i / segments;
            double x = cx + Math.cos(angle) * waveRadius;
            double z = cz + Math.sin(angle) * waveRadius;
            line(out, pose, previousX, groundY + 0.075, previousZ,
                    x, groundY + 0.075, z, core);
            line(out, pose, previousX, groundY + 0.035, previousZ,
                    x, groundY + 0.035, z, outer);
            previousX = x;
            previousZ = z;
        }

        // Vertical conversion signals add depth without building a full-volume cage.
        for (int i = 0; i < 20; i++) {
            double angle = Math.PI * 2.0 * i / 20.0 + time * speed * 0.035;
            double wobble = 0.72 + 0.28 * Math.sin(time * speed * 1.7 + i * 1.91);
            double x = cx + Math.cos(angle) * waveRadius;
            double z = cz + Math.sin(angle) * waveRadius;
            double height = 1.2 + wobble * (2.8 + pulse * 2.2);
            int pillar = argb((int) (opacity * (65 + wobble * 105)), 155, 105, 255);
            line(out, pose, x, groundY + 0.08, z,
                    x, groundY + height, z, pillar);
            double cap = 0.10 + wobble * 0.08;
            line(out, pose, x - cap, groundY + height, z,
                    x + cap, groundY + height, z, core);
        }
    }

    /**
     * Small PCB traces placed on real top surfaces instead of a single player-height plane.
     * The scan is deliberately radius-bounded for mobile GPUs and uses the no-leaves
     * heightmap so tree canopies do not become a second circuit floor.
     */
    private static void sampleSurfaceHeights(Minecraft mc, int baseX, int baseZ) {
        long now = System.nanoTime();
        // Heightmap queries are relatively expensive on mobile. Keep the 21x21
        // neighborhood for a short interval and refresh immediately after moving
        // into another block so the circuits still follow changing terrain.
        if (baseX == surfaceCacheBaseX && baseZ == surfaceCacheBaseZ
                && now - surfaceCacheSampleNanos < 250_000_000L) {
            return;
        }
        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                SURFACE_HEIGHT_CACHE[dx + 10][dz + 10] =
                        mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                baseX + dx, baseZ + dz);
            }
        }
        surfaceCacheBaseX = baseX;
        surfaceCacheBaseZ = baseZ;
        surfaceCacheSampleNanos = now;
    }

    private static int cachedSurfaceHeight(int baseX, int baseZ, int x, int z) {
        int dx = x - baseX + 10;
        int dz = z - baseZ + 10;
        if (dx < 0 || dx >= 21 || dz < 0 || dz >= 21) return Integer.MIN_VALUE;
        return SURFACE_HEIGHT_CACHE[dx][dz];
    }

    /**
     * Render-distance-sized chunk grid. Lines follow real terrain heights, while
     * segment spacing scales with effect density to cap mobile GPU vertex work.
     */
    private static void drawTerrainGrid(Minecraft mc, MultiBufferSource out,
                                        PoseStack.Pose pose, int baseX, int baseZ,
                                        int radius, int density, double opacity) {
        int segmentStep = density >= 75 ? 4 : density >= 45 ? 8 : 16;
        int lineStep = 16;
        int minX = baseX - radius, maxX = baseX + radius;
        int minZ = baseZ - radius, maxZ = baseZ + radius;
        int color = argb((int) (opacity * (density >= 75 ? 190 : 165)), 145, 105, 230);
        int inner = argb((int) (opacity * 72), 105, 72, 180);

        for (int z = Math.floorDiv(minZ, lineStep) * lineStep; z <= maxZ; z += lineStep) {
            for (int x = minX; x < maxX; x += segmentStep) {
                int nx = Math.min(maxX, x + segmentStep);
                int y0 = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                int y1 = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, nx, z);
                if (y0 <= mc.level.getMinY() || y1 <= mc.level.getMinY()) continue;
                double h0 = y0 + 0.145, h1 = y1 + 0.145;
                line(out, pose, x, h0, z, nx, h1, z, color);
                line(out, pose, x, h0 + 0.006, z, nx, h1 + 0.006, z, inner);
            }
        }
        for (int x = Math.floorDiv(minX, lineStep) * lineStep; x <= maxX; x += lineStep) {
            for (int z = minZ; z < maxZ; z += segmentStep) {
                int nz = Math.min(maxZ, z + segmentStep);
                int y0 = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                int y1 = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, nz);
                if (y0 <= mc.level.getMinY() || y1 <= mc.level.getMinY()) continue;
                double h0 = y0 + 0.145, h1 = y1 + 0.145;
                line(out, pose, x, h0, z, x, h1, nz, color);
                line(out, pose, x, h0 + 0.006, z, x, h1 + 0.006, nz, inner);
            }
        }
    }

    /**
     * Builds a connected field of individually readable raised PCB tiles.
     * Each tile has a recessed seam, a dark vertical skirt and a violet top face.
     * Only a compact radius is emitted so the geometry remains mobile-friendly.
     */
    private static void drawBlockTiles(Minecraft mc, MultiBufferSource out,
                                       PoseStack.Pose pose, int baseX, int baseZ,
                                       int density, double opacity) {
        int radius = density >= 75 ? 7 : density >= 45 ? 5 : 4;
        double inset = 0.035;
        double skirt = 0.115;
        for (int x = baseX - radius; x <= baseX + radius; x++) {
            for (int z = baseZ - radius; z <= baseZ + radius; z++) {
                int dx = x - baseX;
                int dz = z - baseZ;
                if (dx * dx + dz * dz > radius * radius) continue;
                int surface = cachedSurfaceHeight(baseX, baseZ, x, z);
                if (surface <= mc.level.getMinY()) continue;

                double baseY = surface + 0.012;
                double topY = surface + 0.105;
                double x0 = x + inset;
                double x1 = x + 1.0 - inset;
                double z0 = z + inset;
                double z1 = z + 1.0 - inset;
                int shade = (int) (opacity * 150);
                int top = argb(shade, 42, 27, 76);
                int skirtColor = argb((int) (opacity * 185), 19, 12, 37);
                int rim = argb((int) (opacity * 175), 132, 91, 210);
                int grid = argb((int) (opacity * 205), 91, 61, 151);

                // Recessed top plane and four short walls make every cell read as a block.
                quad(out, pose, x0, topY, z0, x1, topY, z0,
                        x1, topY, z1, x0, topY, z1, top, 0, 1, 0);
                quad(out, pose, x0, baseY, z0, x1, baseY, z0,
                        x1, topY, z0, x0, topY, z0, skirtColor, 0, 0, -1);
                quad(out, pose, x1, baseY, z0, x1, baseY, z1,
                        x1, topY, z1, x1, topY, z0, skirtColor, 1, 0, 0);
                quad(out, pose, x1, baseY, z1, x0, baseY, z1,
                        x0, topY, z1, x1, topY, z1, skirtColor, 0, 0, 1);
                quad(out, pose, x0, baseY, z1, x0, baseY, z0,
                        x0, topY, z0, x0, topY, z1, skirtColor, -1, 0, 0);

                // Thin upper edges define the tile silhouette without turning it cyan/neon.
                line(out, pose, x0, topY + 0.002, z0, x1, topY + 0.002, z0, rim);
                line(out, pose, x1, topY + 0.002, z0, x1, topY + 0.002, z1, rim);
                line(out, pose, x1, topY + 0.002, z1, x0, topY + 0.002, z1, rim);
                line(out, pose, x0, topY + 0.002, z1, x0, topY + 0.002, z0, rim);

                // Restore the recognizable world grid, but drape each segment over
                // the raised tile surface instead of drawing one flat player-height plane.
                double gridY = topY + 0.008;
                line(out, pose, x, gridY, z, x + 1.0, gridY, z, grid);
                line(out, pose, x + 1.0, gridY, z, x + 1.0, gridY, z + 1.0, grid);
                line(out, pose, x + 1.0, gridY, z + 1.0, x, gridY, z + 1.0, grid);
                line(out, pose, x, gridY, z + 1.0, x, gridY, z, grid);
            }
        }
    }

    private static void drawBlockSurfaceCircuits(Minecraft mc, MultiBufferSource out,
                                                 PoseStack.Pose pose, int baseX, int baseZ,
                                                 int density, double time, double speed, double opacity) {
        int radius = density >= 75 ? 9 : density >= 45 ? 7 : 5;
        int radiusSquared = radius * radius;
        for (int x = baseX - radius; x <= baseX + radius; x++) {
            for (int z = baseZ - radius; z <= baseZ + radius; z++) {
                int dx = x - baseX;
                int dz = z - baseZ;
                if (dx * dx + dz * dz > radiusSquared) continue;
                int surfaceY = cachedSurfaceHeight(baseX, baseZ, x, z);
                if (surfaceY <= mc.level.getMinY()) continue;
                double y = surfaceY + 0.125;
                long hash = mix(((long) x * 0x9E3779B97F4A7C15L) ^ ((long) z * 0xC2B2AE3D27D4EB4FL));
                double inset = 0.16 + ((hash >>> 8) & 3L) * 0.025;
                double x0 = x + inset;
                double x1 = x + 1.0 - inset;
                double z0 = z + inset;
                double z1 = z + 1.0 - inset;
                double cx = x + 0.5;
                double cz = z + 0.5;
                double pulse = 0.72 + 0.28 * Math.sin(time * speed * 2.0 + (hash & 1023L) * 0.018);
                int alpha = (int) (opacity * (42 + pulse * 76));
                // Keep the whole circuit language in Nebula violet; avoid cyan accents
                // that make the transformed terrain look like a debug overlay.
                int color = argb(alpha,
                        132 + (int) ((hash >>> 16) & 35L),
                        78 + (int) ((hash >>> 24) & 28L),
                        228 + (int) ((hash >>> 32) & 27L));
                // A compact right-angle trace and a plated center contact fit inside each block.
                boolean routeFromWest = (hash & 1L) == 0L;
                if (routeFromWest) {
                    line(out, pose, x0, y, cz, cx - 0.08, y, cz, color);
                    line(out, pose, cx - 0.08, y, cz, cx - 0.08, y, z0, color);
                } else {
                    line(out, pose, cx + 0.08, y, z1, cx + 0.08, y, cz, color);
                    line(out, pose, cx + 0.08, y, cz, x1, y, cz, color);
                }
                // Secondary branch, offset from the main trace, gives each tile
                // a recognizable PCB routing pattern instead of a lone L marker.
                double branchX = (hash & 8L) == 0L ? x0 + 0.08 : x1 - 0.08;
                double branchZ = (hash & 16L) == 0L ? z0 + 0.08 : z1 - 0.08;
                double branchMid = (branchX + cx) * 0.5;
                int branchColor = argb((int) (alpha * 0.82), 105, 65, 190);
                line(out, pose, branchX, y + 0.004, branchZ,
                        branchMid, y + 0.004, branchZ, branchColor);
                line(out, pose, branchMid, y + 0.004, branchZ,
                        branchMid, y + 0.004, cz, branchColor);
                line(out, pose, branchMid, y + 0.004, cz,
                        cx, y + 0.004, cz, branchColor);

                int nodeColor = argb((int) (alpha * 1.35), 205, 180, 255);
                line(out, pose, cx - 0.075, y + 0.010, cz, cx + 0.075, y + 0.010, cz, nodeColor);
                line(out, pose, cx, y + 0.010, cz - 0.075, cx, y + 0.010, cz + 0.075, nodeColor);
                // Two small via pads at branch endpoints.
                double via = 0.035;
                line(out, pose, branchX - via, y + 0.012, branchZ,
                        branchX + via, y + 0.012, branchZ, nodeColor);
                line(out, pose, branchX, y + 0.012, branchZ - via,
                        branchX, y + 0.012, branchZ + via, nodeColor);

                // A restrained L-shaped corner marker makes individual block faces readable
                // against the continuous floor grid. Only half the tiles receive one.
                if ((hash & 1L) == 0L) {
                    double markerSize = 0.13;
                    double markerY = y + 0.012;
                    boolean eastCorner = (hash & 2L) != 0L;
                    boolean southCorner = (hash & 4L) != 0L;
                    double markerX = eastCorner ? x1 : x0;
                    double markerZ = southCorner ? z1 : z0;
                    double markerDx = eastCorner ? -markerSize : markerSize;
                    double markerDz = southCorner ? -markerSize : markerSize;
                    int markerColor = argb((int) (opacity * (62 + pulse * 58)),
                            185, 145, 255);
                    line(out, pose, markerX, markerY, markerZ,
                            markerX + markerDx, markerY, markerZ, markerColor);
                    line(out, pose, markerX, markerY, markerZ,
                            markerX, markerY, markerZ + markerDz, markerColor);
                }
            }
        }
    }

    /**
     * Adds short circuit traces to exposed vertical terrain faces. Height differences
     * are sampled from the local surface map; each edge is capped to five blocks to
     * avoid huge cliff-spanning geometry and keep the mobile render budget predictable.
     */
    private static void drawBlockSideCircuits(Minecraft mc, MultiBufferSource out,
                                              PoseStack.Pose pose, int baseX, int baseZ,
                                              int density, double time, double speed, double opacity) {
        int radius = density >= 75 ? 8 : density >= 45 ? 6 : 4;
        int radiusSquared = radius * radius;
        for (int x = baseX - radius; x <= baseX + radius; x++) {
            for (int z = baseZ - radius; z <= baseZ + radius; z++) {
                int dx = x - baseX;
                int dz = z - baseZ;
                if (dx * dx + dz * dz > radiusSquared) continue;
                int here = cachedSurfaceHeight(baseX, baseZ, x, z);
                if (here <= mc.level.getMinY()) continue;
                int east = cachedSurfaceHeight(baseX, baseZ, x + 1, z);
                int south = cachedSurfaceHeight(baseX, baseZ, x, z + 1);
                long hash = mix(((long) x * 0x165667B19E3779F9L) ^ ((long) z * 0x85EBCA77C2B2AE63L));
                double pulse = 0.5 + 0.5 * Math.sin(time * speed * 2.4 + (hash & 2047L) * 0.012);
                int alpha = (int) (opacity * (55 + pulse * 105));
                int color = argb(alpha,
                        142 + (int) ((hash >>> 12) & 24L),
                        82 + (int) ((hash >>> 20) & 24L),
                        232 + (int) ((hash >>> 28) & 23L));

                int eastRise = Math.min(5, here - east);
                if (eastRise > 0) {
                    double faceX = x + 1.006;
                    double faceZ = z + 0.5;
                    double bottom = here - eastRise;
                    double top = here;
                    // A block-fitted right-angle trace on the exposed east face.
                    double traceY = bottom + Math.max(0.16, eastRise * 0.38);
                    double traceZ = z + 0.5;
                    line(out, pose, faceX, bottom + 0.10, traceZ,
                            faceX, traceY, traceZ, color);
                    line(out, pose, faceX, traceY, z + 0.20,
                            faceX, traceY, traceZ, color);
                    line(out, pose, faceX, traceY, traceZ,
                            faceX, Math.min(top - 0.10, traceY + 0.28), traceZ, color);
                    line(out, pose, faceX, top - 0.16, z + 0.18,
                            faceX, top - 0.16, z + 0.82, color);
                }

                int southRise = Math.min(5, here - south);
                if (southRise > 0) {
                    double faceZ = z + 1.006;
                    double faceX = x + 0.5;
                    double bottom = here - southRise;
                    double top = here;
                    // Same orthogonal PCB route on the exposed south face.
                    double traceY = bottom + Math.max(0.16, southRise * 0.38);
                    double traceX = x + 0.5;
                    line(out, pose, traceX, bottom + 0.10, faceZ,
                            traceX, traceY, faceZ, color);
                    line(out, pose, x + 0.20, traceY, faceZ,
                            traceX, traceY, faceZ, color);
                    line(out, pose, traceX, traceY, faceZ,
                            traceX, Math.min(top - 0.10, traceY + 0.28), faceZ, color);
                    line(out, pose, x + 0.18, top - 0.16, faceZ,
                            x + 0.82, top - 0.16, faceZ, color);
                }
            }
        }
    }

    /**
     * Lightweight world-space digital motes. Deterministic anchors avoid per-frame allocation
     * and keep the effect stable while the camera moves; animation is only a vertical drift/pulse.
     */
    private static double terrainSurfaceY(Minecraft mc, int x, int z) {
        // Follow the real terrain so lines climb hills and steps instead of lying on one flat plane.
        int y = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y > mc.level.getMinY()) return y + SURFACE_OFFSET;
        return Double.isNaN(lastGroundY) ? Math.floor(mc.player.getY()) + SURFACE_OFFSET : lastGroundY;
    }

    /**
     * Gives the digital world volume: lit block faces wherever the ground steps, data towers that
     * rise out of the terrain and slowly turning hologram cubes above it.
     */
    private static void drawDepth(Minecraft mc, MultiBufferSource out, PoseStack.Pose pose,
                                  int baseX, int baseZ, int density, double time, double speed, double opacity) {
        int radius = density >= 75 ? 14 : density >= 45 ? 12 : 10;
        // Tinggi permukaan dibaca sekali per frame, dipakai kedua pass.
        int span = radius * 2 + 3;
        int[] heights = new int[span * span];
        for (int i = 0; i < span; i++)
            for (int j = 0; j < span; j++)
                heights[i * span + j] = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        baseX - radius - 1 + i, baseZ - radius - 1 + j);
        // Faces first, then lines: switching render types for every shape would flush the batch each time.
        for (int pass = 0; pass < 2; pass++) {
            facePass = pass == 0;
        for (int x = baseX - radius; x <= baseX + radius; x++) {
            for (int z = baseZ - radius; z <= baseZ + radius; z++) {
                int dx = x - baseX, dz = z - baseZ;
                if (dx * dx + dz * dz > radius * radius) continue;
                int cell = (x - baseX + radius + 1) * span + (z - baseZ + radius + 1);
                int here = heights[cell];
                if (here <= mc.level.getMinY()) continue;
                double fade = opacity * Math.min(1.0, (radius - Math.sqrt(dx * dx + dz * dz)) / 4.0);
                double wave = 0.5 + 0.5 * Math.sin(time * speed * 2.0 - Math.sqrt(dx * dx + dz * dz) * 0.55);
                int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int i = 0; i < 4; i++) {
                    int next = heights[cell + sides[i][0] * span + sides[i][1]];
                    int drop = Math.min(6, here - next);
                    if (drop <= 0 || next <= mc.level.getMinY()) continue;
                    wall(out, pose, x, z, i, here - drop, here, fade, wave);
                }
                long hash = mix(x * 0x632BE59BD9B4E019L ^ z * 0x9E3779B97F4A7C15L);
                long pick = Math.floorMod(hash, 97L);
                if (pick == 0 && dx * dx + dz * dz > 16) {
                    double phase = ((hash >>> 20) & 1023L) / 1023.0 * Math.PI * 2.0;
                    double height = 1.5 + 4.5 * (0.5 + 0.5 * Math.sin(time * speed * 0.9 + phase)) * opacity;
                    box(out, pose, x + 0.3, here, z + 0.3, x + 0.7, here + height, z + 0.7, fade);
                } else if (!facePass && pick == 1 && ((hash >>> 8) & 1L) == 0L) {
                    double turn = time * speed * 0.8 + (hash & 255L);
                    cube(out, pose, x + 0.5, here + 2.4 + Math.sin(turn * 1.3) * 0.5, z + 0.5,
                            0.28 + ((hash >>> 16) & 3L) * 0.07, turn, fade);
                }
            }
        }
        }
    }

    private static boolean facePass;

    /** One exposed block face: dark at the foot, bright at the top, like a lit server rack. */
    private static void wall(MultiBufferSource out, PoseStack.Pose pose, int x, int z, int side,
                             double bottom, double top, double fade, double wave) {
        double e = 0.012;
        double ax = side == 1 ? x - e : side == 0 ? x + 1 + e : x;
        double bx = side < 2 ? ax : x + 1;
        double az = side == 3 ? z - e : side == 2 ? z + 1 + e : z;
        double bz = side < 2 ? z + 1 : az;
        int low = argb((int) (fade * 120), 14, 6, 40);
        int shade = side < 2 ? 0 : 34;      // two brightness levels so corners read as 3D
        int high = argb((int) (fade * (120 + wave * 80)), 70 + shade, 40 + shade / 2, 170 + shade);
        if (facePass) {
            VertexConsumer c = out.getBuffer(RenderTypes.debugQuads());
            c.addVertex(pose, (float) ax, (float) bottom, (float) az).setColor(low);
            c.addVertex(pose, (float) bx, (float) bottom, (float) bz).setColor(low);
            c.addVertex(pose, (float) bx, (float) top, (float) bz).setColor(high);
            c.addVertex(pose, (float) ax, (float) top, (float) az).setColor(high);
            return;
        }
        int edge = argb((int) (fade * (130 + wave * 120)), 196, 160, 255);
        line(out, pose, ax, top, az, bx, top, bz, edge);
        line(out, pose, ax, bottom, az, ax, top, az, argb((int) (fade * 110), 130, 95, 240));
        double scan = bottom + (top - bottom) * wave;
        line(out, pose, ax, scan, az, bx, scan, bz, argb((int) (fade * 90), 90, 220, 255));
    }

    private static void box(MultiBufferSource out, PoseStack.Pose pose, double x0, double y0, double z0,
                            double x1, double y1, double z1, double fade) {
        int foot = argb((int) (fade * 40), 40, 20, 110);
        double[][] ring = {{x0, z0}, {x1, z0}, {x1, z1}, {x0, z1}};
        for (int i = 0; facePass && i < 4; i++) {
            VertexConsumer c = out.getBuffer(RenderTypes.debugQuads());
            double[] a = ring[i], b = ring[(i + 1) % 4];
            int tip = argb((int) (fade * (90 + (i % 2) * 60)), 130 + (i % 2) * 50, 90, 255);
            c.addVertex(pose, (float) a[0], (float) y0, (float) a[1]).setColor(foot);
            c.addVertex(pose, (float) b[0], (float) y0, (float) b[1]).setColor(foot);
            c.addVertex(pose, (float) b[0], (float) y1, (float) b[1]).setColor(tip);
            c.addVertex(pose, (float) a[0], (float) y1, (float) a[1]).setColor(tip);
        }
        if (facePass) return;
        int edge = argb((int) (fade * 220), 214, 190, 255);
        for (int i = 0; i < 4; i++) {
            double[] a = ring[i], b = ring[(i + 1) % 4];
            line(out, pose, a[0], y1, a[1], b[0], y1, b[1], edge);
            line(out, pose, a[0], y0, a[1], a[0], y1, a[1], argb((int) (fade * 140), 150, 110, 255));
        }
    }

    private static void cube(MultiBufferSource out, PoseStack.Pose pose, double cx, double cy, double cz,
                             double r, double turn, double fade) {
        double[][] p = new double[8][3];
        double cos = Math.cos(turn), sin = Math.sin(turn);
        double tc = Math.cos(turn * 0.6), ts = Math.sin(turn * 0.6);
        for (int i = 0; i < 8; i++) {
            double x = (i & 1) == 0 ? -r : r, y = (i & 2) == 0 ? -r : r, z = (i & 4) == 0 ? -r : r;
            double x1 = x * cos - z * sin, z1 = x * sin + z * cos;
            p[i] = new double[] {cx + x1, cy + y * tc - z1 * ts, cz + y * ts + z1 * tc};
        }
        int edge = argb((int) (fade * 225), 150, 225, 255);
        for (int i = 0; i < 8; i++)
            for (int bit = 1; bit < 8; bit <<= 1)
                if ((i & bit) == 0)
                    line(out, pose, p[i][0], p[i][1], p[i][2], p[i | bit][0], p[i | bit][1], p[i | bit][2], edge);
    }

    /**
     * Bright perimeter separating the transformed circuit field from the untouched world.
     * The two animated strokes follow terrain height so the transition remains grounded.
     */
    private static void drawTransitionBoundary(Minecraft mc, MultiBufferSource out, PoseStack.Pose pose,
                                               int minX, int maxX, int minZ, int maxZ,
                                               double time, double speed, double opacity) {
        double pulse = 0.72 + 0.28 * Math.sin(time * speed * 2.0);
        int core = argb((int) (opacity * (185.0 + pulse * 65.0)), 238, 232, 255);
        int aura = argb((int) (opacity * (72.0 + pulse * 68.0)), 155, 105, 255);
        int left = minX + 1;
        int right = maxX - 1;
        int near = minZ + 1;
        int far = maxZ - 1;
        for (int x = left; x < right; x++) {
            double y0 = terrainSurfaceY(mc, x, near) + 0.045;
            double y1 = terrainSurfaceY(mc, x + 1, near) + 0.045;
            line(out, pose, x, y0, near, x + 1, y1, near, core);
            line(out, pose, x, y0 + 0.018, near, x + 1, y1 + 0.018, near, aura);
            y0 = terrainSurfaceY(mc, x, far) + 0.045;
            y1 = terrainSurfaceY(mc, x + 1, far) + 0.045;
            line(out, pose, x, y0, far, x + 1, y1, far, core);
            line(out, pose, x, y0 + 0.018, far, x + 1, y1 + 0.018, far, aura);
        }
        for (int z = near; z < far; z++) {
            double y0 = terrainSurfaceY(mc, left, z) + 0.045;
            double y1 = terrainSurfaceY(mc, left, z + 1) + 0.045;
            line(out, pose, left, y0, z, left, y1, z + 1, core);
            line(out, pose, left, y0 + 0.018, z, left, y1 + 0.018, z + 1, aura);
            y0 = terrainSurfaceY(mc, right, z) + 0.045;
            y1 = terrainSurfaceY(mc, right, z + 1) + 0.045;
            line(out, pose, right, y0, z, right, y1, z + 1, core);
            line(out, pose, right, y0 + 0.018, z, right, y1 + 0.018, z + 1, aura);
        }
    }

    private static void drawDigitalParticles(Minecraft mc, MultiBufferSource out, PoseStack.Pose pose,
                                             double centerX, double centerZ,
                                             double time, double speed, int density, double opacity) {
        int count = density >= 75 ? 8 : density >= 45 ? 5 : 3;
        for (int i = 0; i < count; i++) {
            long hash = mix(i * 0x9E3779B97F4A7C15L + 0x51EDL);
            double angle = ((hash & 0xFFFFL) / 65535.0) * Math.PI * 2.0;
            double radius = 3.5 + ((hash >>> 16) & 0xFFL) / 255.0 * 13.0;
            double phase = ((hash >>> 24) & 0xFFFFL) / 65535.0 * Math.PI * 2.0;
            double drift = (time * speed * (0.22 + (i % 5) * 0.055) + phase) % 3.8;
            double x = centerX + Math.cos(angle) * radius;
            double z = centerZ + Math.sin(angle) * radius;
            double y = terrainSurfaceY(mc, (int) Math.floor(x), (int) Math.floor(z)) + 0.7 + drift;
            double pulse = 0.35 + 0.65 * (0.5 + 0.5 * Math.sin(time * speed * 2.2 + phase));
            int alpha = (int) (opacity * (55.0 + pulse * 150.0));
            int color = argb(alpha, 155 + (int) (pulse * 75), 105 + (int) (pulse * 100), 255);
            double size = 0.035 + pulse * 0.045;
            line(out, pose, x - size, y, z, x + size, y, z, color);
            line(out, pose, x, y - size, z, x, y + size, z, color);
            if ((i & 3) == 0) {
                line(out, pose, x, y, z - size, x, y, z + size, color);
            }
        }
    }

    private static void drawCircuit(Minecraft mc, MultiBufferSource out, PoseStack.Pose pose,
                                    int minX, int maxX, int minZ, int maxZ,
                                    double time, double speed, int alpha, int density, double opacity) {
        // A separate micro-routing motif is generated inside every block cell.
        // Circular culling removes square-corner work that sits outside the visible field.
        // The block coordinates seed each motif, keeping it stable across frames and reloads.
        int centerX = (minX + maxX) / 2;
        int centerZ = (minZ + maxZ) / 2;
        int radius = Math.max(maxX - centerX, maxZ - centerZ);
        int radiusSquared = radius * radius;
        // Increase motif spacing at larger view distances to keep per-frame work bounded.
        int viewDistanceStep = Math.max(1, (maxX - minX + 127) / 128);
        int blockStep = Math.max(density >= 75 ? 2 : density >= 45 ? 4 : 8, viewDistanceStep);
        for (int x = minX; x < maxX; x += blockStep) {
            for (int z = minZ; z < maxZ; z += blockStep) {
                int dx = x - centerX;
                int dz = z - centerZ;
                if (dx * dx + dz * dz > radiusSquared) continue;
                long hash = mix(((long) x * 0x632BE59BD9B4E019L)
                        ^ ((long) z * 0x9E3779B97F4A7C15L));
                long shape = mix(hash ^ 0xD1B54A32D192ED03L);

                // Keep every trace comfortably inside its own 1x1 block footprint.
                double left = x + 0.13 + ((shape >>> 4) & 7L) * 0.012;
                double right = x + 0.87 - ((shape >>> 9) & 7L) * 0.012;
                double near = z + 0.13 + ((shape >>> 14) & 7L) * 0.012;
                double far = z + 0.87 - ((shape >>> 19) & 7L) * 0.012;
                int startSide = (int) (shape & 3L);
                int turns = 2 + (int) ((shape >>> 22) & 1L);
                double px;
                double pz;
                if (startSide == 0) { px = left; pz = near + (far - near) * (((shape >>> 25) & 255L) / 255.0); }
                else if (startSide == 1) { px = right; pz = near + (far - near) * (((shape >>> 25) & 255L) / 255.0); }
                else if (startSide == 2) { px = left + (right - left) * (((shape >>> 25) & 255L) / 255.0); pz = near; }
                else { px = left + (right - left) * (((shape >>> 25) & 255L) / 255.0); pz = far; }

                double phase = ((hash >>> 18) & 1023L) / 1023.0 * Math.PI * 2.0;
                double pulse = 0.5 + 0.5 * Math.sin(time * speed * 2.3 + phase);
                int a = (int) Math.min(255, opacity * alpha * (0.48 + pulse * 0.48));
                int color = argb(a, 155 + (int) (pulse * 65), 105 + (int) (pulse * 55), 255);
                double y = terrainSurfaceY(mc, x, z) + 0.105
                        + (((shape >>> 31) & 3L) * 0.006);
                double previousX = px;
                double previousZ = pz;

                for (int segment = 0; segment < turns; segment++) {
                    long stepHash = mix(shape + segment * 0x9E3779B97F4A7C15L);
                    boolean horizontal = ((stepHash >>> 3) & 1L) == 0L;
                    double fraction = 0.22 + ((stepHash >>> 8) & 15L) * 0.035;
                    double nextX = previousX;
                    double nextZ = previousZ;
                    if (horizontal) {
                        nextX = left + (right - left) * fraction;
                    } else {
                        nextZ = near + (far - near) * fraction;
                    }
                    // Alternate axes to form compact orthogonal, hand-routed PCB traces.
                    if (segment == 0 && startSide < 2) nextX = left + (right - left) * fraction;
                    else if (segment == 0) nextZ = near + (far - near) * fraction;
                    if (segment == 1) {
                        if (startSide < 2) nextZ = near + (far - near) * fraction;
                        else nextX = left + (right - left) * fraction;
                    }
                    if (segment == 2) {
                        if (startSide < 2) nextX = left + (right - left) * (0.30 + ((stepHash >>> 14) & 7L) * 0.08);
                        else nextZ = near + (far - near) * (0.30 + ((stepHash >>> 14) & 7L) * 0.08);
                    }
                    glowLine(out, pose, previousX, y, previousZ, nextX, y, nextZ, color);
                    previousX = nextX;
                    previousZ = nextZ;
                }

                // A tiny plated via is added to only some motifs; its position and size
                // are also seeded per block to avoid a repeated stamp-like appearance.
                if ((hash & 3L) != 0L) {
                    double nx = left + (right - left) * (0.28 + ((hash >>> 35) & 7L) * 0.055);
                    double nz = near + (far - near) * (0.28 + ((hash >>> 39) & 7L) * 0.055);
                    double nodeSize = 0.025 + ((hash >>> 43) & 3L) * 0.006;
                    int nodeColor = argb((int) (opacity * (105 + pulse * 120)), 205, 175, 255);
                    line(out, pose, nx - nodeSize, y + 0.008, nz,
                            nx + nodeSize, y + 0.008, nz, nodeColor);
                    line(out, pose, nx, y + 0.008, nz - nodeSize,
                            nx, y + 0.008, nz + nodeSize, nodeColor);
                }
            }
        }
    }

    /**
     * Raised, world-anchored electronic packages that make the field read as a circuit board
     * rather than a flat wire grid. Built only from vanilla line primitives for mobile GL drivers.
     */
    private static void drawCircuitComponents(Minecraft mc, MultiBufferSource out,
                                              PoseStack.Pose pose, int minX, int maxX, int minZ, int maxZ,
                                              double time, double speed,
                                              int density, double opacity) {
        int spacing = density >= 75 ? 8 : density >= 45 ? 12 : 16;
        int budget = density >= 75 ? 10 : density >= 45 ? 6 : 3;
        int drawn = 0;
        for (int x = Math.floorDiv(minX, spacing) * spacing; x <= maxX - 2 && drawn < budget; x += spacing) {
            for (int z = Math.floorDiv(minZ, spacing) * spacing; z <= maxZ - 2 && drawn < budget; z += spacing) {
                long hash = mix(x * 0x632BE59BD9B4E019L + z * 0x9E3779B97F4A7C15L);
                if ((hash & 3L) == 0L) continue;
                double ox = ((hash >>> 8) & 15L) / 32.0;
                double oz = ((hash >>> 12) & 15L) / 32.0;
                double x0 = x + 0.28 + ox;
                double z0 = z + 0.28 + oz;
                double width = 0.72 + ((hash >>> 20) & 3L) * 0.12;
                double depth = 0.62 + ((hash >>> 24) & 3L) * 0.12;
                double height = 0.22 + ((hash >>> 28) & 3L) * 0.10;
                double pulse = 0.5 + 0.5 * Math.sin(time * speed * 1.8 + (hash & 1023L) * 0.021);
                int body = argb((int)(opacity * (105 + pulse * 90)), 105, 76, 174);
                int edge = argb((int)(opacity * (150 + pulse * 100)), 190, 170, 255);
                int pin = argb((int)(opacity * (125 + pulse * 100)), 105, 220, 255);

                // Each package corner samples its own terrain height. The chip now follows slopes
                // and stepped block surfaces instead of floating on one averaged horizontal base.
                double[][] corners = {
                        {x0, z0}, {x0 + width, z0},
                        {x0 + width, z0 + depth}, {x0, z0 + depth}
                };
                double[] baseY = new double[4];
                double[] topY = new double[4];
                for (int c = 0; c < 4; c++) {
                    baseY[c] = terrainSurfaceY(mc, (int) Math.floor(corners[c][0]),
                            (int) Math.floor(corners[c][1])) + 0.06;
                    topY[c] = baseY[c] + height;
                }
                // Solid, low-alpha package shell: the old outline-only chip was too flat.
                // DEBUG_QUADS uses Minecraft's built-in position/color pipeline, so this stays
                // texture-free and avoids custom shaders or framebuffer work on mobile.
                int topFill = argb((int) (opacity * (92 + pulse * 42)), 62, 43, 105);
                int sideFill = argb((int) (opacity * (112 + pulse * 38)), 34, 23, 65);
                int sideFillLight = argb((int) (opacity * (118 + pulse * 38)), 47, 31, 82);
                quad(out, pose, x0, topY[0], z0, x0 + width, topY[1], z0,
                        x0 + width, topY[2], z0 + depth, x0, topY[3], z0 + depth,
                        topFill, 0, 1, 0);
                for (int face = 0; face < 4; face++) {
                    int next = (face + 1) & 3;
                    int faceColor = (face == 0 || face == 2) ? sideFill : sideFillLight;
                    quad(out, pose,
                            corners[face][0], baseY[face], corners[face][1],
                            corners[next][0], baseY[next], corners[next][1],
                            corners[next][0], topY[next], corners[next][1],
                            corners[face][0], topY[face], corners[face][1],
                            faceColor, 0, 0, 1);
                }
                
                
                
                
                

                // Procedural top plating: close-spaced strokes create a dark filled-face
                // impression without a texture, sprite, or unsupported quad render type.
                int plate = argb((int) (opacity * (58 + pulse * 28)), 78, 58, 132);
                for (int row = 1; row <= 4; row++) {
                    double t = row / 5.0;
                    double hatchZ = z0 + depth * t;
                    double leftY = topY[0] + (topY[3] - topY[0]) * t + 0.008;
                    double rightY = topY[1] + (topY[2] - topY[1]) * t + 0.008;
                    line(out, pose, x0 + 0.06, leftY, hatchZ,
                            x0 + width - 0.06, rightY, hatchZ, plate);
                }
                // Fine side hatching gives the raised package readable volume on stepped terrain.
                for (int edgeIndex = 1; edgeIndex <= 2; edgeIndex++) {
                    double t = edgeIndex / 3.0;
                    double hatchX = x0 + width * t;
                    double bottom = baseY[0] + (baseY[1] - baseY[0]) * t;
                    double top = topY[0] + (topY[1] - topY[0]) * t;
                    line(out, pose, hatchX, bottom + 0.025, z0,
                            hatchX, top - 0.015, z0, plate);
                    bottom = baseY[3] + (baseY[2] - baseY[3]) * t;
                    top = topY[3] + (topY[2] - topY[3]) * t;
                    line(out, pose, hatchX, bottom + 0.025, z0 + depth,
                            hatchX, top - 0.015, z0 + depth, plate);
                }

                // Four raised corner posts and a terrain-conforming 3D chip perimeter.
                for (int c = 0; c < 4; c++) {
                    int next = (c + 1) & 3;
                    double[] a = corners[c];
                    double[] b = corners[next];
                    line(out, pose, a[0], baseY[c], a[1], b[0], baseY[next], b[1], body);
                    line(out, pose, a[0], topY[c], a[1], b[0], topY[next], b[1], edge);
                    line(out, pose, a[0], baseY[c], a[1], a[0], topY[c], a[1], edge);
                }
                double y0 = (baseY[0] + baseY[1] + baseY[2] + baseY[3]) * 0.25;
                double y1 = y0 + height;

                // Small solder pins project outward from each side of the package.
                for (int p = 1; p <= 2; p++) {
                    double t = p / 3.0;
                    double px = x0 + width * t;
                    double pz = z0 + depth * t;
                    double pinY = y0 + 0.035;
                    line(out, pose, px, pinY, z0, px, pinY, z0 - 0.19, pin);
                    line(out, pose, px, pinY, z0 + depth, px, pinY, z0 + depth + 0.19, pin);
                    line(out, pose, x0, pinY, pz, x0 - 0.19, pinY, pz, pin);
                    line(out, pose, x0 + width, pinY, pz, x0 + width + 0.19, pinY, pz, pin);
                }

                // A luminous center die and corner status lights provide readable scale.
                double cx = x0 + width * 0.5;
                double cz = z0 + depth * 0.5;
                double insetX = width * 0.22;
                double insetZ = depth * 0.22;
                line(out, pose, cx - insetX, y1 + 0.012, cz - insetZ,
                        cx + insetX, y1 + 0.012, cz - insetZ, edge);
                line(out, pose, cx + insetX, y1 + 0.012, cz - insetZ,
                        cx + insetX, y1 + 0.012, cz + insetZ, edge);
                line(out, pose, cx + insetX, y1 + 0.012, cz + insetZ,
                        cx - insetX, y1 + 0.012, cz + insetZ, edge);
                line(out, pose, cx - insetX, y1 + 0.012, cz + insetZ,
                        cx - insetX, y1 + 0.012, cz - insetZ, edge);
                // Raised secondary die: a smaller 3D package sits above the main chip,
                // matching the stacked electronic components visible in the reference frames.
                double dieHalfX = width * 0.19;
                double dieHalfZ = depth * 0.19;
                double dieBase = y1 + 0.045;
                double dieTop = y1 + 0.16;
                double dx0 = cx - dieHalfX;
                double dx1 = cx + dieHalfX;
                double dz0 = cz - dieHalfZ;
                double dz1 = cz + dieHalfZ;
                int diePlate = argb((int) (opacity * (85 + pulse * 35)), 92, 74, 158);
                int dieSide = argb((int) (opacity * (126 + pulse * 35)), 39, 28, 78);
                quad(out, pose, dx0, dieTop, dz0, dx1, dieTop, dz0,
                        dx1, dieTop, dz1, dx0, dieTop, dz1,
                        argb((int) (opacity * (118 + pulse * 35)), 83, 65, 142), 0, 1, 0);
                quad(out, pose, dx0, dieBase, dz0, dx1, dieBase, dz0,
                        dx1, dieTop, dz0, dx0, dieTop, dz0, dieSide, 0, 0, -1);
                quad(out, pose, dx1, dieBase, dz0, dx1, dieBase, dz1,
                        dx1, dieTop, dz1, dx1, dieTop, dz0, dieSide, 1, 0, 0);
                quad(out, pose, dx1, dieBase, dz1, dx0, dieBase, dz1,
                        dx0, dieTop, dz1, dx1, dieTop, dz1, dieSide, 0, 0, 1);
                quad(out, pose, dx0, dieBase, dz1, dx0, dieBase, dz0,
                        dx0, dieTop, dz0, dx0, dieTop, dz1, dieSide, -1, 0, 0);
                for (int row = 1; row <= 3; row++) {
                    double dieHatchZ = dz0 + (dz1 - dz0) * row / 4.0;
                    line(out, pose, dx0 + 0.025, dieTop, dieHatchZ,
                            dx1 - 0.025, dieTop, dieHatchZ, diePlate);
                }

                line(out, pose, dx0, dieBase, dz0, dx1, dieBase, dz0, body);
                line(out, pose, dx1, dieBase, dz0, dx1, dieBase, dz1, body);
                line(out, pose, dx1, dieBase, dz1, dx0, dieBase, dz1, body);
                line(out, pose, dx0, dieBase, dz1, dx0, dieBase, dz0, body);
                line(out, pose, dx0, dieTop, dz0, dx1, dieTop, dz0, edge);
                line(out, pose, dx1, dieTop, dz0, dx1, dieTop, dz1, edge);
                line(out, pose, dx1, dieTop, dz1, dx0, dieTop, dz1, edge);
                line(out, pose, dx0, dieTop, dz1, dx0, dieTop, dz0, edge);
                line(out, pose, dx0, dieBase, dz0, dx0, dieTop, dz0, edge);
                line(out, pose, dx1, dieBase, dz0, dx1, dieTop, dz0, edge);
                line(out, pose, dx1, dieBase, dz1, dx1, dieTop, dz1, edge);
                line(out, pose, dx0, dieBase, dz1, dx0, dieTop, dz1, edge);
                circuitNode(out, pose, cx, dieTop + 0.012, cz, 0.075,
                        argb((int)(opacity * (185 + pulse * 70)), 225, 235, 255));
                drawn++;
            }
        }
    }


    /** Four-stroke plated pad used by the dense ground field to limit mobile vertex work. */
    private static void circuitPad(MultiBufferSource out, PoseStack.Pose pose,
                                   double x, double y, double z, double size, int color) {
        line(out, pose, x, y, z - size, x + size, y, z, color);
        line(out, pose, x + size, y, z, x, y, z + size, color);
        line(out, pose, x, y, z + size, x - size, y, z, color);
        line(out, pose, x - size, y, z, x, y, z - size, color);
    }

    private static void circuitNode(MultiBufferSource out, PoseStack.Pose pose,
                                    double x, double y, double z, double size, int color) {
        // PCB solder pads read as circular plated vias in the reference, not only square grid nodes.
        // Keep the diamond/cross core, then add an eight-segment ring with a small inner aperture.
        line(out, pose, x, y, z - size, x + size, y, z, color);
        line(out, pose, x + size, y, z, x, y, z + size, color);
        line(out, pose, x, y, z + size, x - size, y, z, color);
        line(out, pose, x - size, y, z, x, y, z - size, color);
        line(out, pose, x - size * 0.45, y, z, x + size * 0.45, y, z, color);
        line(out, pose, x, y, z - size * 0.45, x, y, z + size * 0.45, color);
        double ring = size * 0.68;
        double previousX = x + ring;
        double previousZ = z;
        for (int segment = 1; segment <= 8; segment++) {
            double angle = segment * (Math.PI / 4.0);
            double nextX = x + Math.cos(angle) * ring;
            double nextZ = z + Math.sin(angle) * ring;
            line(out, pose, previousX, y + 0.006, previousZ,
                    nextX, y + 0.006, nextZ, color);
            previousX = nextX;
            previousZ = nextZ;
        }
    }

    private static void drawEnergyPulses(Minecraft mc, MultiBufferSource out, PoseStack.Pose pose,
                                         int minX, int maxX, int minZ, int maxZ,
                                         double time, double speed, double opacity) {
        // Each pulse loops around a rectangular multi-turn trace, with a bright head and fading tail.
        int width = Math.max(1, maxX - minX - 5);
        int depth = Math.max(1, maxZ - minZ - 5);
        for (int i = 0; i < 2; i++) {
            double sx = minX + 2.0 + Math.floorMod(i * 7 + 1, width);
            double sz = minZ + 2.0 + Math.floorMod(i * 11 + 3, depth);
            double horizontal = 2.5 + (i % 3) * 1.5;
            double vertical = 2.0 + ((i + 1) % 3) * 1.4;
            double directionX = (i & 1) == 0 ? 1.0 : -1.0;
            double directionZ = (i & 2) == 0 ? 1.0 : -1.0;
            double x1 = sx + horizontal * directionX;
            double z1 = sz;
            double x2 = x1;
            double z2 = sz + vertical * directionZ;
            double x3 = sx;
            double z3 = z2;
            double total = 2.0 * (horizontal + vertical);
            double progress = (time * speed * (2.0 + i * 0.17) + i * 2.73) % total;

            for (int t = 3; t >= 1; t--) {
                double distance = progress - t * 0.24;
                if (distance < 0.0) continue;
                routePoint(sx, sz, x1, z1, x2, z2, x3, z3,
                        horizontal, vertical, distance, PULSE_POINT);
                routePoint(sx, sz, x1, z1, x2, z2, x3, z3,
                        horizontal, vertical, Math.min(total, distance + 0.20), PULSE_NEXT);
                int a = (int)(opacity * (18 + (8 - t) * 19));
                int color = argb(a, 105 + (8 - t) * 18, 115 + (8 - t) * 16, 255);
                double pointY = terrainSurfaceY(mc, (int) Math.floor(PULSE_POINT[0]),
                        (int) Math.floor(PULSE_POINT[1])) + 0.20;
                double nextY = terrainSurfaceY(mc, (int) Math.floor(PULSE_NEXT[0]),
                        (int) Math.floor(PULSE_NEXT[1])) + 0.20;
                line(out, pose, PULSE_POINT[0], pointY, PULSE_POINT[1],
                        PULSE_NEXT[0], nextY, PULSE_NEXT[1], color);
            }
            routePoint(sx, sz, x1, z1, x2, z2, x3, z3,
                    horizontal, vertical, progress, PULSE_HEAD);
            double headY = terrainSurfaceY(mc, (int) Math.floor(PULSE_HEAD[0]),
                    (int) Math.floor(PULSE_HEAD[1])) + 0.205;
            node(out, pose, PULSE_HEAD[0], headY, PULSE_HEAD[1],
                    argb((int)(opacity * 245), 235, 245, 255));
            line(out, pose, PULSE_HEAD[0] - 0.12, headY, PULSE_HEAD[1],
                    PULSE_HEAD[0] + 0.12, headY, PULSE_HEAD[1],
                    argb((int)(opacity * 210), 90, 225, 255));
        }
    }

    /** Samples a closed four-sided orthogonal route into a reusable coordinate pair. */
    private static void routePoint(double sx, double sz,
                                   double x1, double z1, double x2, double z2,
                                   double x3, double z3,
                                   double firstLength, double secondLength, double distance,
                                   double[] result) {
        double thirdLength = firstLength;
        double fourthLength = secondLength;
        double d = distance % (2.0 * (firstLength + secondLength));
        if (d <= firstLength) {
            double t = d / Math.max(0.001, firstLength);
            result[0] = sx + (x1 - sx) * t;
            result[1] = sz;
        } else if ((d -= firstLength) <= secondLength) {
            double t = d / Math.max(0.001, secondLength);
            result[0] = x1;
            result[1] = z1 + (z2 - z1) * t;
        } else if ((d -= secondLength) <= thirdLength) {
            double t = d / Math.max(0.001, thirdLength);
            result[0] = x2 + (x3 - x2) * t;
            result[1] = z3;
        } else {
            d -= thirdLength;
            double t = d / Math.max(0.001, fourthLength);
            result[0] = sx;
            result[1] = z3 + (sz - z3) * t;
        }
    }

    private static void drawScan(Minecraft mc, MultiBufferSource out, PoseStack.Pose pose,
                                 int minX, int maxX, int minZ, int maxZ,
                                 double time, double speed, double opacity) {
        int width = Math.max(1, maxX - minX);
        // A broad scan front sweeps across the PCB field. Every stroke samples the heightmap,
        // so the beam hugs slopes and steps instead of cutting through the terrain.
        double progress = (time * speed * 2.1) % (width + 8.0);
        double scanX = minX - 4.0 + progress;
        int scanColumn = (int) Math.floor(scanX);

        // Layered trailing bands create the luminous scanner wake seen in the reference.
        for (int layer = 1; layer >= 0; layer--) {
            double offset = layer * 0.42;
            double x = scanX - offset;
            int column = (int) Math.floor(x);
            int a = (int) (opacity * (layer == 0 ? 185 : 55));
            int color = layer == 0
                    ? argb(a, 235, 225, 255)
                    : argb(a, 125 + layer * 8, 85 + layer * 5, 255);
            int previousZ = minZ;
            double previousY = terrainSurfaceY(mc, column, previousZ) + 0.045 + layer * 0.003;
            for (int z = minZ + 2; z <= maxZ; z += 2) {
                int nextZ = Math.min(maxZ, z);
                double nextY = terrainSurfaceY(mc, column, nextZ) + 0.045 + layer * 0.003;
                line(out, pose, x, previousY, previousZ, x, nextY, nextZ, color);
                previousZ = nextZ;
                previousY = nextY;
            }
        }

        // Short transverse ticks and bright junctions make the moving scan read as a
        // ground sweep, not a lone vertical line. They remain anchored to PCB surface height.
        for (int z = minZ + 2; z < maxZ; z += 4) {
            double y = terrainSurfaceY(mc, scanColumn, z) + 0.065;
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 7.0 + z * 0.8);
            int a = (int) (opacity * (115 + pulse * 115));
            line(out, pose, scanX - 0.28, y, z, scanX + 0.28, y, z,
                    argb(a, 170, 225, 255));
            if (pulse > 0.72) {
                circuitNode(out, pose, scanX, y + 0.008, z, 0.10,
                        argb((int) (opacity * 225), 235, 230, 255));
            }
        }
    }

    private static void node(MultiBufferSource out, PoseStack.Pose pose, double x, double y, double z, int color) {
        line(out, pose, x - 0.24, y, z, x + 0.24, y, z, color);
        line(out, pose, x, y, z - 0.24, x, y, z + 0.24, color);
    }

    /** Emits one filled, depth-tested quad using the vanilla debug position/color pipeline. */
    private static void quad(MultiBufferSource out, PoseStack.Pose pose,
                             double x0, double y0, double z0,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2,
                             double x3, double y3, double z3,
                             int color, float nx, float ny, float nz) {
        VertexConsumer consumer = out.getBuffer(RenderTypes.debugQuads());
        consumer.addVertex(pose, (float) x0, (float) y0, (float) z0)
                .setColor(color).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, (float) x1, (float) y1, (float) z1)
                .setColor(color).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, (float) x2, (float) y2, (float) z2)
                .setColor(color).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, (float) x3, (float) y3, (float) z3)
                .setColor(color).setNormal(pose, nx, ny, nz);
    }

    private static void line(MultiBufferSource out, PoseStack.Pose pose,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2, int color) {
        VertexConsumer consumer = out.getBuffer(RenderTypes.LINES);
        consumer.addVertex(pose, (float) x1, (float) y1, (float) z1)
                .setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
        consumer.addVertex(pose, (float) x2, (float) y2, (float) z2)
                .setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
    }

    /** Layered line strokes fake a soft emissive halo on mobile-compatible vanilla pipelines. */
    private static void glowLine(MultiBufferSource out, PoseStack.Pose pose,
                                 double x1, double y1, double z1,
                                 double x2, double y2, double z2, int color) {
        // Single narrow stroke instead of four layered halo strokes.
        line(out, pose, x1, y1 + 0.012, z1, x2, y2 + 0.012, z2,
                argb((color >>> 24) & 0xFF, Math.min(255, ((color >>> 16) & 0xFF) + 18),
                        Math.min(255, ((color >>> 8) & 0xFF) + 18), color & 0xFF));
    }

    private static int argb(int a, int r, int g, int b) {
        return (Math.max(0, Math.min(255, a)) << 24)
                | (Math.max(0, Math.min(255, r)) << 16)
                | (Math.max(0, Math.min(255, g)) << 8)
                | Math.max(0, Math.min(255, b));
    }

    private static long mix(long value) {
        value ^= value >>> 30;
        value *= 0xbf58476d1ce4e5b9L;
        value ^= value >>> 27;
        value *= 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }
}
