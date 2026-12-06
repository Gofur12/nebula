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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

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
    // Reused per-frame cache: circuit branches and grid segments frequently sample the same columns.
    private static final Map<Long, Double> TERRAIN_HEIGHT_CACHE = new HashMap<>(2048);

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
        TERRAIN_HEIGHT_CACHE.clear();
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
        int radius = density >= 75 ? 32 : density >= 45 ? 26 : 20;
        int alpha = (int) (Math.max(110, Math.min(245, 110 + cfg.cyberspaceGlowIntensity * 1.35)) * opacity);
        double speed = Math.max(0.25, Math.min(3.0, cfg.cyberspaceAnimationSpeed / 100.0));

        // World-anchored grid. Integer world coordinates keep the pattern from sliding with camera motion.
        int minX = (int) Math.floor(centerX) - radius;
        int maxX = (int) Math.floor(centerX) + radius;
        int minZ = (int) Math.floor(centerZ) - radius;
        int maxZ = (int) Math.floor(centerZ) + radius;

        // Follow terrain height while sampling the base grid every two blocks.
        // Per-block circuit traces below retain the fine PCB detail; this base pass
        // supplies broad structure without doubling the mobile line workload.
        int terrainStride = 1;
        for (int x = Math.floorDiv(minX, GRID_STEP) * GRID_STEP; x <= maxX; x++) {
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 1.7 + x * 0.37);
            int a = (int) (alpha * (0.34 + pulse * 0.28));
            int color = argb(a, 145, 75, 255);
            for (int z = minZ; z < maxZ; z += terrainStride) {
                int nextZ = Math.min(maxZ, z + terrainStride);
                double y0 = terrainSurfaceY(mc, x, z);
                double y1 = terrainSurfaceY(mc, x, nextZ);
                line(lines.getBuffer(RenderTypes.LINES), pose, x, y0, z, x, y1, nextZ, color);
                // Mark exposed terrain steps as vertical PCB traces on block-side boundaries.
                if (Math.abs(y1 - y0) >= 1.0) {
                    double low = Math.min(y0, y1);
                    double high = Math.max(y0, y1);
                    line(lines, pose, x, low, nextZ, x, high, nextZ,
                            argb((int) (a * 0.72), 105, 70, 220));
                }
            }
        }
        for (int z = Math.floorDiv(minZ, GRID_STEP) * GRID_STEP; z <= maxZ; z++) {
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 1.4 + z * 0.31 + 1.2);
            int a = (int) (alpha * (0.30 + pulse * 0.25));
            int color = argb(a, 125, 65, 235);
            for (int x = minX; x < maxX; x += terrainStride) {
                int nextX = Math.min(maxX, x + terrainStride);
                double y0 = terrainSurfaceY(mc, x, z);
                double y1 = terrainSurfaceY(mc, nextX, z);
                line(lines.getBuffer(RenderTypes.LINES), pose, x, y0, z, nextX, y1, z, color);
                // The perpendicular pass outlines vertical risers on the other block faces.
                if (Math.abs(y1 - y0) >= 1.0) {
                    double low = Math.min(y0, y1);
                    double high = Math.max(y0, y1);
                    line(lines, pose, nextX, low, z, nextX, high, z,
                            argb((int) (a * 0.72), 105, 70, 220));
                }
            }
        }

        drawTransitionBoundary(mc, lines, pose, minX, maxX, minZ, maxZ,
                time, speed, opacity);
        if (cfg.cyberspaceCircuitEnabled) {
            drawCircuit(mc, lines, pose, minX, maxX, minZ, maxZ, time, speed, alpha, density, opacity);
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
     * Lightweight world-space digital motes. Deterministic anchors avoid per-frame allocation
     * and keep the effect stable while the camera moves; animation is only a vertical drift/pulse.
     */
    private static double terrainSurfaceY(Minecraft mc, int x, int z) {
        // Reuse each column's height for this frame. Circuit branches, chip corners, and grid
        // segments overlap heavily; caching avoids repeated heightmap lookups on mobile GPUs/CPUs.
        long key = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
        return TERRAIN_HEIGHT_CACHE.computeIfAbsent(key,
                ignored -> (double) mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)
                        + SURFACE_OFFSET);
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
        int count = density >= 75 ? 34 : density >= 45 ? 24 : 14;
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
        // Offset, branching traces sit above the base grid so the ground reads as a circuit board,
        // not simply a second set of square grid lines.
        int spacing = density >= 75 ? 2 : density >= 45 ? 3 : 4;
        for (int x = minX; x < maxX - 3; x += spacing) {
            for (int z = minZ; z < maxZ - 3; z += spacing) {
                long hash = mix(x * 73428767L + z * 912931L);

                // One deterministic trace starts in every terrain block; short lengths
                // keep the PCB routing visually dense instead of leaving empty squares.
                int length = 1 + (int) ((hash >>> 5) & 1L);
                boolean east = (hash & 8L) == 0L;
                double sx = x + 0.32 + ((hash >>> 12) & 1L) * 0.22;
                double sz = z + 0.32 + ((hash >>> 13) & 1L) * 0.22;
                double ex = sx + (east ? length : 0.0);
                double ez = sz + (east ? 0.0 : length);
                double phase = ((hash >>> 18) & 1023L) / 1023.0 * Math.PI * 2.0;
                double pulse = 0.5 + 0.5 * Math.sin(time * speed * 2.3 + phase);
                int a = (int) Math.min(255, opacity * alpha * (0.90 + pulse * 0.95));
                int violet = argb(a, 188 + (int)(pulse * 45), 105 + (int)(pulse * 65), 255);
                double sy = terrainSurfaceY(mc, (int) Math.floor(sx), (int) Math.floor(sz)) + 0.19;
                double ey = terrainSurfaceY(mc, (int) Math.floor(ex), (int) Math.floor(ez)) + 0.19;
                glowLine(out, pose, sx, sy, sz, ex, ey, ez, violet);

                // One compact side branch per block keeps the PCB pattern continuous
                // without multiplying wide halo geometry across the entire mobile render radius.
                double branchX = east ? sx + length * 0.55 : ex;
                double branchZ = east ? ez : sz + length * 0.55;
                double branchEndX = branchX + (east ? 0.0 : 1.15);
                double branchEndZ = branchZ + (east ? 1.15 : 0.0);
                double branchY = terrainSurfaceY(mc, (int) branchX, (int) branchZ) + 0.19;
                double branchEndY = terrainSurfaceY(mc, (int) branchEndX, (int) branchEndZ) + 0.19;
                line(out, pose, branchX, branchY, branchZ, branchEndX, branchEndY, branchEndZ,
                        argb((int)(a * 0.92), 75, 220, 255));
                if (east) {
                    line(out, pose, ex, ey, ez, ex + 0.55,
                            terrainSurfaceY(mc, (int) (ex + 0.55), (int) ez) + 0.19, ez,
                            argb((int)(a * 0.82), 105, 205, 255));
                } else {
                    line(out, pose, ex, ey, ez, ex,
                            terrainSurfaceY(mc, (int) ex, (int) (ez + 0.55)) + 0.19, ez + 0.55,
                            argb((int)(a * 0.82), 105, 205, 255));
                }

                // Small plated pads retain the circuit-board detail at a fraction of the
                // previous vertex count; every terrain block still receives its own trace.
                circuitPad(out, pose, sx, sy, sz, 0.13, argb((int)(a * 0.95), 220, 205, 255));
                circuitPad(out, pose, branchEndX, branchEndY, branchEndZ, 0.22,
                        argb((int)(a * (0.72 + pulse * 0.28)), 115, 230, 255));
                if (pulse > 0.72) {
                    line(out, pose, ex - 0.16, ey, ez, ex + 0.16, ey, ez,
                            argb((int)(opacity * 245), 245, 245, 255));
                    line(out, pose, ex, ey, ez - 0.16, ex, ey, ez + 0.16,
                            argb((int)(opacity * 245), 245, 245, 255));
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
        int spacing = density >= 75 ? 4 : density >= 45 ? 6 : 8;
        int budget = density >= 75 ? 120 : density >= 45 ? 64 : 32;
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
                // Procedural 3D package silhouette: all visible surfaces are outlined directly
                // by renderer lines, avoiding texture-backed quads and atlas dependencies.
                
                
                
                
                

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
        for (int i = 0; i < 6; i++) {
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

            for (int t = 7; t >= 1; t--) {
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
        for (int layer = 4; layer >= 0; layer--) {
            double offset = layer * 0.42;
            double x = scanX - offset;
            int column = (int) Math.floor(x);
            int a = (int) (opacity * (layer == 0 ? 225 : 105 - layer * 15));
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
        int a = (color >>> 24) & 0xFF;
        int r = (color >>> 16) & 0xFF;
        int g = (color >>> 8) & 0xFF;
        int b = color & 0xFF;
        int halo = argb((int) (a * 0.30F), r, g, b);
        int mid = argb((int) (a * 0.56F), Math.min(255, r + 28),
                Math.min(255, g + 28), Math.min(255, b + 18));
        VertexConsumer consumer = out.getBuffer(RenderTypes.LINES);
        consumer.addVertex(pose, (float) x1, (float) y1 + 0.012F, (float) z1)
                .setColor(halo).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(16.0F);
        consumer.addVertex(pose, (float) x2, (float) y2 + 0.012F, (float) z2)
                .setColor(halo).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(12.0F);
        consumer.addVertex(pose, (float) x1, (float) y1 + 0.018F, (float) z1)
                .setColor(mid).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(9.0F);
        consumer.addVertex(pose, (float) x2, (float) y2 + 0.018F, (float) z2)
                .setColor(mid).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(6.0F);
        line(out, pose, x1, y1 + 0.024, z1, x2, y2 + 0.024, z2,
                argb(Math.min(255, (int) (a * 1.12F)), Math.min(255, r + 35),
                        Math.min(255, g + 35), 255));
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
