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
import net.minecraft.resources.Identifier;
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
    private static final Identifier PCB_GROUND_TEXTURE = Identifier.fromNamespaceAndPath("nebula", "textures/cyberspace/pcb_ground.png");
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
        // Filled chip faces use the normal entity vertex format and a real texture.
        // Avoid debugQuads: its debug pipeline can request incompatible vertex elements on mobile.


        int density = Math.max(25, Math.min(100, cfg.cyberspaceEffectDensity));
        // Keep a hard vertex budget for mobile GPUs; density controls detail, not an unbounded radius.
        int radius = Math.max(8, Math.min(20, 10 + density / 10));
        int alpha = (int) (Math.max(90, Math.min(235, 90 + cfg.cyberspaceGlowIntensity * 1.45)) * opacity);
        double speed = Math.max(0.25, Math.min(3.0, cfg.cyberspaceAnimationSpeed / 100.0));

        // World-anchored grid. Integer world coordinates keep the pattern from sliding with camera motion.
        int minX = (int) Math.floor(centerX) - radius;
        int maxX = (int) Math.floor(centerX) + radius;
        int minZ = (int) Math.floor(centerZ) - radius;
        int maxZ = (int) Math.floor(centerZ) + radius;
        if (cfg.cyberspaceGroundEnabled) {
            drawPcbSurface(mc, context.consumers().getBuffer(RenderTypes.entityCutout(PCB_GROUND_TEXTURE)), pose, ((int) Math.floor(centerX) - radius), ((int) Math.floor(centerX) + radius), ((int) Math.floor(centerZ) - radius), ((int) Math.floor(centerZ) + radius));
        }

        // Follow the actual terrain height instead of drawing one floating horizontal plane.
        // Two-block sampling bounds vertex work on mobile while preserving visible contours.
        int terrainStride = density >= 75 ? 1 : 2;
        for (int x = Math.floorDiv(minX, GRID_STEP) * GRID_STEP; x <= maxX; x++) {
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 1.7 + x * 0.37);
            int a = (int) (alpha * (0.34 + pulse * 0.28));
            int color = argb(a, 145, 75, 255);
            for (int z = minZ; z < maxZ; z += terrainStride) {
                int nextZ = Math.min(maxZ, z + terrainStride);
                double y0 = terrainSurfaceY(mc, x, z);
                double y1 = terrainSurfaceY(mc, x, nextZ);
                line(lines, pose, x, y0, z, x, y1, nextZ, color);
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
                line(lines, pose, x, y0, z, nextX, y1, z, color);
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
            drawCircuitComponents(mc, lines, lines, pose, minX, maxX, minZ, maxZ,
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
        int spacing = density >= 75 ? 4 : density >= 45 ? 5 : 7;
        for (int x = minX; x < maxX - 3; x += spacing) {
            for (int z = minZ; z < maxZ - 3; z += spacing) {
                long hash = mix(x * 73428767L + z * 912931L);
                if ((hash & 3L) == 0L) continue;
                int length = 2 + (int) ((hash >>> 5) & 3L);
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
                line(out, pose, sx, sy, sz, ex, ey, ez, violet);

                // A perpendicular branch and a short terminal cap make the trace visibly fork.
                double branchX = east ? sx + length * 0.55 : ex;
                double branchZ = east ? ez : sz + length * 0.55;
                double branchEndX = branchX + (east ? 0.0 : 1.15);
                double branchEndZ = branchZ + (east ? 1.15 : 0.0);
                line(out, pose, branchX, terrainSurfaceY(mc, (int) branchX, (int) branchZ) + 0.19, branchZ,
                        branchEndX, terrainSurfaceY(mc, (int) branchEndX, (int) branchEndZ) + 0.19, branchEndZ,
                        argb((int)(a * 0.88), 75, 220, 255));
                if (east) {
                    line(out, pose, ex, ey, ez, ex + 0.55, terrainSurfaceY(mc, (int) (ex + 0.55), (int) ez) + 0.19, ez, argb((int)(a * 0.75), 105, 205, 255));
                } else {
                    line(out, pose, ex, ey, ez, ex, terrainSurfaceY(mc, (int) ex, (int) (ez + 0.55)) + 0.19, ez + 0.55, argb((int)(a * 0.75), 105, 205, 255));
                }

                // Bright junctions are larger than the old tiny grid intersections.
                circuitNode(out, pose, sx, sy, sz, 0.22, argb((int)(a * 0.95), 220, 205, 255));
                circuitNode(out, pose, branchEndX, terrainSurfaceY(mc, (int) branchEndX, (int) branchEndZ) + 0.19, branchEndZ, 0.28,
                        argb((int)(a * (0.72 + pulse * 0.28)), 115, 230, 255));
                if (pulse > 0.72) {
                    circuitNode(out, pose, ex, ey, ez, 0.34,
                            argb((int)(opacity * 245), 245, 245, 255));
                }
            }
        }
    }

    /**
     * Raised, world-anchored electronic packages that make the field read as a circuit board
     * rather than a flat wire grid. Built only from vanilla line primitives for mobile GL drivers.
     */
    private static void drawCircuitComponents(Minecraft mc, MultiBufferSource out, MultiBufferSource faces,
                                              PoseStack.Pose pose, int minX, int maxX, int minZ, int maxZ,
                                              double time, double speed,
                                              int density, double opacity) {
        int spacing = density >= 75 ? 5 : density >= 45 ? 6 : 8;
        int budget = density >= 75 ? 22 : density >= 45 ? 16 : 10;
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
                // Opaque, filled package body: top plate plus four side walls.
                // This is the key visual difference from the previous wireframe-only chips.
                int topFace = argb((int)(opacity * (105 + pulse * 75)), 48, 35, 82);
                int sideFace = argb((int)(opacity * (145 + pulse * 55)), 25, 18, 48);
                int sideFaceDark = argb((int)(opacity * (155 + pulse * 45)), 15, 12, 31);
                quad(faces, pose,
                        x0, topY[0], z0, x0, topY[3], z0 + depth,
                        x0 + width, topY[2], z0 + depth, x0 + width, topY[1], z0,
                        topFace);
                quad(faces, pose,
                        x0, baseY[0], z0, x0 + width, baseY[1], z0,
                        x0 + width, topY[1], z0, x0, topY[0], z0,
                        sideFaceDark);
                quad(faces, pose,
                        x0 + width, baseY[1], z0, x0 + width, baseY[2], z0 + depth,
                        x0 + width, topY[2], z0 + depth, x0 + width, topY[1], z0,
                        sideFace);
                quad(faces, pose,
                        x0 + width, baseY[2], z0 + depth, x0, baseY[3], z0 + depth,
                        x0, topY[3], z0 + depth, x0 + width, topY[2], z0 + depth,
                        sideFaceDark);
                quad(faces, pose,
                        x0, baseY[3], z0 + depth, x0, baseY[0], z0,
                        x0, topY[0], z0, x0, topY[3], z0 + depth,
                        sideFace);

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
                int dieFill = argb((int)(opacity * (175 + pulse * 65)), 65, 48, 112);
                int dieSide = argb((int)(opacity * (190 + pulse * 55)), 28, 22, 58);
                quad(faces, pose,
                        dx0, dieTop, dz0, dx0, dieTop, dz1,
                        dx1, dieTop, dz1, dx1, dieTop, dz0, dieFill);
                quad(faces, pose,
                        dx0, dieBase, dz0, dx1, dieBase, dz0,
                        dx1, dieTop, dz0, dx0, dieTop, dz0, dieSide);
                quad(faces, pose,
                        dx1, dieBase, dz0, dx1, dieBase, dz1,
                        dx1, dieTop, dz1, dx1, dieTop, dz0, dieSide);
                quad(faces, pose,
                        dx1, dieBase, dz1, dx0, dieBase, dz1,
                        dx0, dieTop, dz1, dx1, dieTop, dz1, dieSide);
                quad(faces, pose,
                        dx0, dieBase, dz1, dx0, dieBase, dz0,
                        dx0, dieTop, dz0, dx0, dieTop, dz1, dieSide);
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


    /**
     * Textured PCB skin over the loaded terrain footprint. Each block top receives a
     * world-anchored tile; exposed height changes receive matching vertical side panels.
     */
    private static void drawPcbSurface(Minecraft mc, VertexConsumer out, PoseStack.Pose pose,
                                       int minX, int maxX, int minZ, int maxZ) {
        for (int x = minX; x < maxX; x++) {
            for (int z = minZ; z < maxZ; z++) {
                double y = terrainSurfaceY(mc, x, z) + 0.035;
                // Two-block world-anchored UV tiles prevent the entire PCB artwork from
                // being stretched independently over every single block top.
                float u0 = Math.floorMod(x, 2) * 0.5F;
                float u1 = u0 + 0.5F;
                float v0 = Math.floorMod(z, 2) * 0.5F;
                float v1 = v0 + 0.5F;
                texturedQuad(out, pose,
                        x, y, z, x, y, z + 1, x + 1, y, z + 1, x + 1, y, z,
                        u0, v0, u0, v1, u1, v1, u1, v0,
                        0.0F, 1.0F, 0.0F);
                double west = terrainSurfaceY(mc, x - 1, z);
                double east = terrainSurfaceY(mc, x + 1, z);
                double north = terrainSurfaceY(mc, x, z - 1);
                double south = terrainSurfaceY(mc, x, z + 1);
                // Side panels use the same half-texture tile scale as the top faces.
                // Their horizontal UV follows the world axis; vertical UV follows the
                // exposed wall's world height so the PCB artwork does not stretch full-size.
                float westU0 = Math.floorMod(z, 2) * 0.5F;
                float westU1 = westU0 + 0.5F;
                float westV0 = Math.floorMod((int) Math.floor(west), 2) * 0.5F;
                float westV1 = westV0 + 0.5F;
                if (west < y - 0.5) {
                    texturedQuad(out, pose, x, west, z, x, west, z + 1,
                            x, y, z + 1, x, y, z,
                            westU0, westV0, westU1, westV0, westU1, westV1, westU0, westV1,
                            -1, 0, 0);
                }
                float eastU0 = westU0;
                float eastU1 = westU1;
                float eastV0 = Math.floorMod((int) Math.floor(east), 2) * 0.5F;
                float eastV1 = eastV0 + 0.5F;
                if (east < y - 0.5) {
                    texturedQuad(out, pose, x + 1, east, z + 1,
                            x + 1, east, z, x + 1, y, z, x + 1, y, z + 1,
                            eastU1, eastV0, eastU0, eastV0, eastU0, eastV1, eastU1, eastV1,
                            1, 0, 0);
                }
                float northU0 = Math.floorMod(x, 2) * 0.5F;
                float northU1 = northU0 + 0.5F;
                float northV0 = Math.floorMod((int) Math.floor(north), 2) * 0.5F;
                float northV1 = northV0 + 0.5F;
                if (north < y - 0.5) {
                    texturedQuad(out, pose, x + 1, north, z, x, north, z,
                            x, y, z, x + 1, y, z,
                            northU1, northV0, northU0, northV0, northU0, northV1, northU1, northV1,
                            0, 0, -1);
                }
                float southU0 = northU0;
                float southU1 = northU1;
                float southV0 = Math.floorMod((int) Math.floor(south), 2) * 0.5F;
                float southV1 = southV0 + 0.5F;
                if (south < y - 0.5) {
                    texturedQuad(out, pose, x, south, z + 1, x + 1, south, z + 1,
                            x + 1, y, z + 1, x, y, z + 1,
                            southU0, southV0, southU1, southV0, southU1, southV1, southU0, southV1,
                            0, 0, 1);
                }
            }
        }
    }

    private static void texturedQuad(VertexConsumer out, PoseStack.Pose pose,
                                     double x0, double y0, double z0,
                                     double x1, double y1, double z1,
                                     double x2, double y2, double z2,
                                     double x3, double y3, double z3,
                                     float u0, float v0, float u1, float v1,
                                     float u2, float v2, float u3, float v3,
                                     float nx, float ny, float nz) {
        texturedVertex(out, pose, x0, y0, z0, u0, v0, nx, ny, nz);
        texturedVertex(out, pose, x1, y1, z1, u1, v1, nx, ny, nz);
        texturedVertex(out, pose, x2, y2, z2, u2, v2, nx, ny, nz);
        texturedVertex(out, pose, x3, y3, z3, u3, v3, nx, ny, nz);
    }

    private static void texturedVertex(VertexConsumer out, PoseStack.Pose pose,
                                       double x, double y, double z, float u, float v,
                                       float nx, float ny, float nz) {
        out.addVertex(pose, (float) x, (float) y, (float) z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setUv1(0, 0)
                .setUv2(240, 240)
                .setNormal(pose, nx, ny, nz);
    }

    /** Emits a filled quad through the quad-format consumer (never the line-format buffer). */
    private static void quad(MultiBufferSource buffers, PoseStack.Pose pose,
                             double x0, double y0, double z0,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2,
                             double x3, double y3, double z3, int color) {
        VertexConsumer out = buffers.getBuffer(RenderTypes.entityTranslucent(PCB_GROUND_TEXTURE));
        out.addVertex(pose, (float) x0, (float) y0, (float) z0).setColor(color).setUv(0.0F, 0.0F).setUv1(0, 0).setUv2(240, 240).setNormal(pose, 0.0F, 1.0F, 0.0F);
        out.addVertex(pose, (float) x1, (float) y1, (float) z1).setColor(color).setUv(0.0F, 1.0F).setUv1(0, 0).setUv2(240, 240).setNormal(pose, 0.0F, 1.0F, 0.0F);
        out.addVertex(pose, (float) x2, (float) y2, (float) z2).setColor(color).setUv(1.0F, 1.0F).setUv1(0, 0).setUv2(240, 240).setNormal(pose, 0.0F, 1.0F, 0.0F);
        out.addVertex(pose, (float) x3, (float) y3, (float) z3).setColor(color).setUv(1.0F, 0.0F).setUv1(0, 0).setUv2(240, 240).setNormal(pose, 0.0F, 1.0F, 0.0F);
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
