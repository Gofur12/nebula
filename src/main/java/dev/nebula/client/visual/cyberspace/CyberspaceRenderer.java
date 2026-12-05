package dev.nebula.client.visual.cyberspace;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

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
    private static long animationEpochNanos;
    private static long lastFadeNanos;
    private static double opacity;
    private static double lastGroundY = Double.NaN;
    private static final double[] PULSE_POINT = new double[2];
    private static final double[] PULSE_NEXT = new double[2];
    private static final double[] PULSE_HEAD = new double[2];

    private CyberspaceRenderer() {}

    public static void initialize() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(CyberspaceRenderer::render);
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
        VertexConsumer lines = context.consumers().getBuffer(RenderTypes.LINES);
        VertexConsumer componentFaces = context.consumers().getBuffer(RenderTypes.debugQuads());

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

        // Skin visible terrain tops with a dark digital substrate before drawing the PCB traces.
        drawDigitalSurface(mc, context, pose, minX, maxX, minZ, maxZ, opacity);

        for (int x = Math.floorDiv(minX, GRID_STEP) * GRID_STEP; x <= maxX; x++) {
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 1.7 + x * 0.37);
            int a = (int) (alpha * (0.34 + pulse * 0.28));
            int color = argb(a, 145, 75, 255);
            line(lines, pose, x, groundY, minZ, x, groundY, maxZ, color);
        }
        for (int z = Math.floorDiv(minZ, GRID_STEP) * GRID_STEP; z <= maxZ; z++) {
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 1.4 + z * 0.31 + 1.2);
            int a = (int) (alpha * (0.30 + pulse * 0.25));
            line(lines, pose, minX, groundY, z, maxX, groundY, z, argb(a, 125, 65, 235));
        }

        if (cfg.cyberspaceCircuitEnabled) {
            drawCircuit(lines, pose, minX, maxX, minZ, maxZ, groundY, time, speed, alpha, density, opacity);
        }
        if (cfg.cyberspaceCircuitEnabled) {
            drawCircuitComponents(lines, componentFaces, pose, minX, maxX, minZ, maxZ,
                    groundY, time, speed, density, opacity);
        }
        if (cfg.cyberspaceEnergyEnabled) {
            drawEnergyPulses(lines, pose, minX, maxX, minZ, maxZ, groundY, time, speed, opacity);
        }
        if (cfg.cyberspaceScanEnabled) {
            drawScan(lines, pose, minX, maxX, minZ, maxZ, groundY, time, speed, opacity);
        }
        drawDigitalParticles(lines, pose, centerX, centerZ, groundY, time, speed, density, opacity);

        matrices.popPose();
    }

    /**
     * Covers exposed terrain top faces with a near-opaque navy substrate.
     * This removes the vanilla grass/dirt top texture from the Cyberspace play area
     * while following hills and block heightmaps instead of drawing one floating plane.
     */
    /**
     * Applies one consistent dark substrate to exposed terrain tops.
     *
     * The reference floor is a continuous dark PCB plane; per-block random shades and
     * per-block pseudo-traces made the previous pass read like another Minecraft texture.
     * Keep the terrain-following coverage for uneven worlds, but let the global circuit
     * network below provide the printed paths independently of block coordinates.
     */
    private static void drawDigitalSurface(Minecraft mc, WorldRenderContext context,
                                           PoseStack.Pose pose,
                                           int minX, int maxX, int minZ, int maxZ,
                                           double opacity) {
        VertexConsumer surface = context.consumers().getBuffer(RenderTypes.debugQuads());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int alpha = (int) (255.0 * Math.max(0.0, Math.min(1.0, opacity)));
        int substrate = argb(alpha, 4, 5, 18);

        for (int x = minX; x < maxX; x++) {
            for (int z = minZ; z < maxZ; z++) {
                int topY = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (topY <= mc.level.getMinY()) continue;
                pos.set(x, topY - 1, z);
                BlockState state = mc.level.getBlockState(pos);
                if (state.isAir() || !state.getFluidState().isEmpty()) continue;

                // Identical opaque color on every exposed top removes the block-by-block
                // brightness pattern while retaining terrain-following placement.
                float y = topY + 0.035F;
                quad(surface, pose, x, y, z, x + 1.0, y, z + 1.0, substrate);
            }
        }
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose,
                             double x1, double y, double z1,
                             double x2, double y2, double z2, int color) {
        out.addVertex(pose, (float) x1, (float) y, (float) z1).setColor(color);
        out.addVertex(pose, (float) x1, (float) y, (float) z2).setColor(color);
        out.addVertex(pose, (float) x2, (float) y, (float) z2).setColor(color);
        out.addVertex(pose, (float) x2, (float) y, (float) z1).setColor(color);
    }

    /**
     * Lightweight world-space digital motes. Deterministic anchors avoid per-frame allocation
     * and keep the effect stable while the camera moves; animation is only a vertical drift/pulse.
     */
    private static void drawDigitalParticles(VertexConsumer out, PoseStack.Pose pose,
                                             double centerX, double centerZ, double groundY,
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
            double y = groundY + 0.7 + drift;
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

    private static void drawCircuit(VertexConsumer out, PoseStack.Pose pose,
                                    int minX, int maxX, int minZ, int maxZ,
                                    double y, double time, double speed, int alpha, int density, double opacity) {
        // Offset, branching traces sit above the base grid so the ground reads as a circuit board,
        // not simply a second set of square grid lines.
        int spacing = density >= 75 ? 4 : density >= 45 ? 5 : 7;
        double traceY = y + 0.19;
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
                line(out, pose, sx, traceY, sz, ex, traceY, ez, violet);

                // A perpendicular branch and a short terminal cap make the trace visibly fork.
                double branchX = east ? sx + length * 0.55 : ex;
                double branchZ = east ? ez : sz + length * 0.55;
                double branchEndX = branchX + (east ? 0.0 : 1.15);
                double branchEndZ = branchZ + (east ? 1.15 : 0.0);
                line(out, pose, branchX, traceY, branchZ, branchEndX, traceY, branchEndZ,
                        argb((int)(a * 0.88), 75, 220, 255));
                if (east) {
                    line(out, pose, ex, traceY, ez, ex + 0.55, traceY, ez, argb((int)(a * 0.75), 105, 205, 255));
                } else {
                    line(out, pose, ex, traceY, ez, ex, traceY, ez + 0.55, argb((int)(a * 0.75), 105, 205, 255));
                }

                // Bright junctions are larger than the old tiny grid intersections.
                circuitNode(out, pose, sx, traceY, sz, 0.22, argb((int)(a * 0.95), 220, 205, 255));
                circuitNode(out, pose, branchEndX, traceY, branchEndZ, 0.28,
                        argb((int)(a * (0.72 + pulse * 0.28)), 115, 230, 255));
                if (pulse > 0.72) {
                    circuitNode(out, pose, ex, traceY, ez, 0.34,
                            argb((int)(opacity * 245), 245, 245, 255));
                }
            }
        }
    }

    /**
     * Raised, world-anchored electronic packages that make the field read as a circuit board
     * rather than a flat wire grid. Built only from vanilla line primitives for mobile GL drivers.
     */
    private static void drawCircuitComponents(VertexConsumer out, VertexConsumer faces,
                                              PoseStack.Pose pose,
                                              int minX, int maxX, int minZ, int maxZ,
                                              double groundY, double time, double speed,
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
                double y0 = groundY + 0.06;
                double y1 = y0 + height;
                double pulse = 0.5 + 0.5 * Math.sin(time * speed * 1.8 + (hash & 1023L) * 0.021);
                int body = argb((int)(opacity * (105 + pulse * 90)), 105, 76, 174);

                // Filled translucent package shell: the reference uses raised solid components,
                // not only floating wireframe outlines.
                int sideFill = argb((int)(opacity * (72 + pulse * 34)), 48, 35, 92);
                int topFill = argb((int)(opacity * (105 + pulse * 45)), 91, 65, 151);
                face(faces, pose,
                        x0, y1, z0, x0 + width, y1, z0,
                        x0 + width, y1, z0 + depth, x0, y1, z0 + depth, topFill);
                face(faces, pose,
                        x0, y0, z0, x0 + width, y0, z0,
                        x0 + width, y1, z0, x0, y1, z0, sideFill);
                face(faces, pose,
                        x0 + width, y0, z0, x0 + width, y0, z0 + depth,
                        x0 + width, y1, z0 + depth, x0 + width, y1, z0, sideFill);
                face(faces, pose,
                        x0 + width, y0, z0 + depth, x0, y0, z0 + depth,
                        x0, y1, z0 + depth, x0 + width, y1, z0 + depth, sideFill);
                face(faces, pose,
                        x0, y0, z0 + depth, x0, y0, z0,
                        x0, y1, z0, x0, y1, z0 + depth, sideFill);
                int edge = argb((int)(opacity * (150 + pulse * 100)), 190, 170, 255);
                int pin = argb((int)(opacity * (125 + pulse * 100)), 105, 220, 255);

                // Four raised corner posts and top/bottom perimeter: a small 3D chip package.
                double[][] corners = {
                        {x0, z0}, {x0 + width, z0},
                        {x0 + width, z0 + depth}, {x0, z0 + depth}
                };
                for (int c = 0; c < 4; c++) {
                    double[] a = corners[c];
                    double[] b = corners[(c + 1) & 3];
                    line(out, pose, a[0], y0, a[1], b[0], y0, b[1], body);
                    line(out, pose, a[0], y1, a[1], b[0], y1, b[1], edge);
                    line(out, pose, a[0], y0, a[1], a[0], y1, a[1], edge);
                }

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
                circuitNode(out, pose, cx, y1 + 0.025, cz, 0.11,
                        argb((int)(opacity * (165 + pulse * 90)), 225, 220, 255));
                drawn++;
            }
        }
    }

    private static void face(VertexConsumer out, PoseStack.Pose pose,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2,
                             double x3, double y3, double z3,
                             double x4, double y4, double z4, int color) {
        out.addVertex(pose, (float) x1, (float) y1, (float) z1).setColor(color);
        out.addVertex(pose, (float) x2, (float) y2, (float) z2).setColor(color);
        out.addVertex(pose, (float) x3, (float) y3, (float) z3).setColor(color);
        out.addVertex(pose, (float) x4, (float) y4, (float) z4).setColor(color);
    }

    private static void circuitNode(VertexConsumer out, PoseStack.Pose pose,
                                    double x, double y, double z, double size, int color) {
        // Four-sided diamond plus a bright center cross gives each junction a readable 3D marker.
        line(out, pose, x, y, z - size, x + size, y, z, color);
        line(out, pose, x + size, y, z, x, y, z + size, color);
        line(out, pose, x, y, z + size, x - size, y, z, color);
        line(out, pose, x - size, y, z, x, y, z - size, color);
        line(out, pose, x - size * 0.45, y, z, x + size * 0.45, y, z, color);
        line(out, pose, x, y, z - size * 0.45, x, y, z + size * 0.45, color);
    }

    private static void drawEnergyPulses(VertexConsumer out, PoseStack.Pose pose,
                                         int minX, int maxX, int minZ, int maxZ,
                                         double y, double time, double speed, double opacity) {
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
                line(out, pose, PULSE_POINT[0], y + 0.20, PULSE_POINT[1],
                        PULSE_NEXT[0], y + 0.20, PULSE_NEXT[1], color);
            }
            routePoint(sx, sz, x1, z1, x2, z2, x3, z3,
                    horizontal, vertical, progress, PULSE_HEAD);
            node(out, pose, PULSE_HEAD[0], y + 0.205, PULSE_HEAD[1],
                    argb((int)(opacity * 245), 235, 245, 255));
            line(out, pose, PULSE_HEAD[0] - 0.12, y + 0.205, PULSE_HEAD[1],
                    PULSE_HEAD[0] + 0.12, y + 0.205, PULSE_HEAD[1],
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

    private static void drawScan(VertexConsumer out, PoseStack.Pose pose,
                                 int minX, int maxX, int minZ, int maxZ,
                                 double y, double time, double speed, double opacity) {
        int width = maxX - minX;
        double x = minX + (time * speed * 2.1 % Math.max(1, width));
        line(out, pose, x, y + 0.016, minZ, x, y + 0.016, maxZ,
                argb((int) (175 * opacity), 225, 185, 255));
        line(out, pose, x - 0.35, y + 0.014, minZ, x - 0.35, y + 0.014, maxZ,
                argb((int) (85 * opacity), 165, 125, 255));
    }

    private static void node(VertexConsumer out, PoseStack.Pose pose, double x, double y, double z, int color) {
        line(out, pose, x - 0.24, y, z, x + 0.24, y, z, color);
        line(out, pose, x, y, z - 0.24, x, y, z + 0.24, color);
    }

    private static void line(VertexConsumer out, PoseStack.Pose pose,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2, int color) {
        out.addVertex(pose, (float) x1, (float) y1, (float) z1)
                .setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
        out.addVertex(pose, (float) x2, (float) y2, (float) z2)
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
