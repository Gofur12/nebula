package dev.nebula.client.visual.cyberspace;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/**
 * Lightweight world-space digital dome. Uses vanilla line rendering only,
 * avoiding custom shaders and framebuffer requirements on mobile GL drivers.
 */
public final class CyberspaceSkyRenderer {
    private static final double RADIUS = 24.0;
    private static boolean registered;
    private static long epoch;
    private static long lastFadeNanos;
    private static double opacity;

    private CyberspaceSkyRenderer() {}

    public static void initialize() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(CyberspaceSkyRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        NebulaConfig cfg = NebulaConfig.get();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || context.consumers() == null) return;
        long now = System.nanoTime();
        if (lastFadeNanos == 0L) lastFadeNanos = now;
        double fadeStep = Math.min(1.0, (double) (now - lastFadeNanos) / 450_000_000L);
        lastFadeNanos = now;
        boolean targetEnabled = cfg.cyberspaceEnabled && cfg.cyberspaceSkyEnabled;
        opacity = Math.max(0.0, Math.min(1.0, opacity + (targetEnabled ? fadeStep : -fadeStep)));
        if (opacity <= 0.001) return;

        if (epoch == 0L) epoch = now;
        double time = (now - epoch) / 1_000_000_000.0;
        double speed = Math.max(0.25, Math.min(3.0, cfg.cyberspaceAnimationSpeed / 100.0));
        double glow = Math.max(0.0, Math.min(1.0, cfg.cyberspaceGlowIntensity / 100.0));
        // Keep a strong visibility floor so the lattice remains readable against a bright daytime sky.
        double intensity = (0.42 + glow * 0.18) * opacity;
        Vec3 camera = mc.gameRenderer.getMainCamera().position();
        double cx = mc.player.getX();
        double cy = mc.player.getY() + 3.0;
        double cz = mc.player.getZ();

        PoseStack poseStack = context.matrices();
        poseStack.pushPose();
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer out = context.consumers().getBuffer(RenderTypes.LINES);

        // Scale dome tessellation with the module density to keep mobile vertex counts bounded.
        int density = Math.max(25, Math.min(100, cfg.cyberspaceEffectDensity));
        int longitudes = density >= 75 ? 32 : density >= 45 ? 24 : 16;
        int latitudes = density >= 75 ? 9 : density >= 45 ? 7 : 5;
        // Latitude rings form a broad overhead dome; longitude arcs create the digital canopy.
        for (int ring = 1; ring <= latitudes; ring++) {
            double theta = (Math.PI * 0.5) * ring / (latitudes + 1.0);
            double ringRadius = RADIUS * Math.cos(theta);
            double height = RADIUS * Math.sin(theta);
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 0.8 + ring * 0.91);
            int color = color((int) (intensity * (92 + pulse * 58)), 112, 58, 205);
            for (int seg = 0; seg < longitudes; seg++) {
                double a1 = Math.PI * 2.0 * seg / longitudes;
                double a2 = Math.PI * 2.0 * (seg + 1) / longitudes;
                line(out, pose, cx + Math.cos(a1) * ringRadius, cy + height,
                        cz + Math.sin(a1) * ringRadius, cx + Math.cos(a2) * ringRadius,
                        cy + height, cz + Math.sin(a2) * ringRadius, color);
            }
        }

        for (int meridian = 0; meridian < longitudes; meridian += (longitudes >= 24 ? 2 : 1)) {
            double angle = Math.PI * 2.0 * meridian / longitudes;
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 1.1 + meridian * 0.43);
            int c = color((int) (intensity * (82 + pulse * 55)), 148, 82, 226);
            double previousX = cx + Math.cos(angle) * RADIUS;
            double previousZ = cz + Math.sin(angle) * RADIUS;
            double previousY = cy;
            for (int step = 1; step <= (latitudes + 3); step++) {
                double t = (Math.PI * 0.5) * step / (double) (latitudes + 3);
                double x = cx + Math.cos(angle) * RADIUS * Math.cos(t);
                double z = cz + Math.sin(angle) * RADIUS * Math.cos(t);
                double y = cy + RADIUS * Math.sin(t);
                line(out, pose, previousX, previousY, previousZ, x, y, z, c);
                previousX = x;
                previousY = y;
                previousZ = z;
            }
        }

        // A cubic digital enclosure extends the canopy into a room-like cyberspace volume.
        // It is intentionally sparse and density-scaled for mobile GPUs.
        // The former full-volume cube read as bright cyan debug geometry in normal gameplay.\n        // Keep the sky canopy open; the ground renderer owns the digital-room language.

        // Violet comets sweep across the upper digital sky with fading segmented tails.
        drawComets(out, pose, cx, cy, cz, time, speed, intensity);

        // Moving light points travel around the dome without allocating per-frame objects.
        int motes = density >= 75 ? 8 : density >= 45 ? 6 : 4;
        for (int i = 0; i < motes; i++) {
            double a = time * speed * (0.12 + i * 0.009) + i * (Math.PI * 2.0 / motes);
            double elevation = 0.28 + 0.42 * (0.5 + 0.5 * Math.sin(time * speed * 0.35 + i * 1.7));
            double rr = RADIUS * Math.cos(elevation);
            double x = cx + Math.cos(a) * rr;
            double z = cz + Math.sin(a) * rr;
            double y = cy + RADIUS * Math.sin(elevation);
            int c = color((int) (intensity * 185), 220, 205, 255);
            line(out, pose, x - 0.18, y, z, x + 0.18, y, z, c);
            line(out, pose, x, y - 0.18, z, x, y + 0.18, z, c);
        }

        poseStack.popPose();
    }


    private static void drawDigitalCube(VertexConsumer out, PoseStack.Pose pose,
                                        double cx, double cy, double cz,
                                        double time, double speed, double intensity, int density) {
        double half = RADIUS * 0.88;
        double bottom = cy - 5.0;
        double top = cy + RADIUS * 0.82;
        int divisions = density >= 75 ? 8 : density >= 45 ? 6 : 4;
        int levels = density >= 75 ? 6 : 4;

        // Horizontal square lattice planes create the perspective "digital room".
        for (int level = 0; level <= levels; level++) {
            double y = bottom + (top - bottom) * level / (double) levels;
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 0.75 + level * 0.9);
            int c = color((int) (intensity * (72 + pulse * 92)), 65, 145, 255);
            line(out, pose, cx - half, y, cz - half, cx + half, y, cz - half, c);
            line(out, pose, cx + half, y, cz - half, cx + half, y, cz + half, c);
            line(out, pose, cx + half, y, cz + half, cx - half, y, cz + half, c);
            line(out, pose, cx - half, y, cz + half, cx - half, y, cz - half, c);
        }

        // Vertical face divisions connect the horizontal planes into cube-like panels.
        for (int i = 1; i < divisions; i++) {
            double t = -half + (2.0 * half * i / divisions);
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 0.55 + i * 1.31);
            int c = color((int) (intensity * (48 + pulse * 76)), 75, 155, 255);
            line(out, pose, cx + t, bottom, cz - half, cx + t, top, cz - half, c);
            line(out, pose, cx + t, bottom, cz + half, cx + t, top, cz + half, c);
            line(out, pose, cx - half, bottom, cz + t, cx - half, top, cz + t, c);
            line(out, pose, cx + half, bottom, cz + t, cx + half, top, cz + t, c);
        }

        // Four corner pillars and a few moving signal nodes emphasize depth and motion.
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                double x = cx + sx * half;
                double z = cz + sz * half;
                line(out, pose, x, bottom, z, x, top, z,
                        color((int) (intensity * 225), 95, 195, 255));
            }
        }
        for (int i = 0; i < 6; i++) {
            double progress = (time * speed * (0.10 + i * 0.012) + i / 6.0) % 1.0;
            double y = bottom + (top - bottom) * progress;
            double side = (i & 1) == 0 ? -half : half;
            double x = cx + Math.sin(time * speed * 0.32 + i * 1.7) * half * 0.82;
            int c = color((int) (intensity * 235), 175, 225, 255);
            line(out, pose, x - 0.22, y, side == -half ? cz - half : cz + half,
                    x + 0.22, y, side == -half ? cz - half : cz + half, c);
            line(out, pose, side, y, cz - 0.22, side, y, cz + 0.22, c);
        }
    }


    private static void drawComets(VertexConsumer out, PoseStack.Pose pose,
                                   double cx, double cy, double cz,
                                   double time, double speed, double intensity) {
        for (int comet = 0; comet < 3; comet++) {
            double cycle = 7.5 + comet * 2.1;
            double progress = (time * speed / cycle + comet * 0.37) % 1.0;
            double x = cx - 20.0 + progress * 40.0;
            double z = cz + (comet - 1) * 8.5 + Math.sin(time * speed * 0.22 + comet) * 2.0;
            double y = cy + 11.0 + Math.sin(progress * Math.PI) * 7.0
                    + Math.sin(time * speed * 0.3 + comet * 2.0) * 1.4;

            // Tail points backward along the trajectory; alpha decays toward the end.
            double tailX = 5.8;
            double tailY = -2.2;
            for (int segment = 0; segment < 7; segment++) {
                double t0 = segment / 7.0;
                double t1 = (segment + 1) / 7.0;
                double fade0 = (1.0 - t0) * (1.0 - t0);
                double fade1 = (1.0 - t1) * (1.0 - t1);
                int a0 = (int) (intensity * (45.0 + fade0 * 185.0));
                int a1 = (int) (intensity * (45.0 + fade1 * 185.0));
                int c0 = comet == 1 ? color(a0, 185, 95, 255) : color(a0, 115, 65, 225);
                int c1 = comet == 1 ? color(a1, 185, 95, 255) : color(a1, 115, 65, 225);
                double x0 = x - tailX * t0;
                double y0 = y - tailY * t0;
                double x1 = x - tailX * t1;
                double y1 = y - tailY * t1;
                gradientLine(out, pose, x0, y0, z, c0, x1, y1, z, c1);
            }

            int head = color((int) (intensity * 255.0), 205, 235, 255);
            line(out, pose, x - 0.48, y - 0.18, z, x + 0.48, y + 0.18, z, head);
            line(out, pose, x, y - 0.48, z, x, y + 0.48, z, head);
        }
    }

    private static void gradientLine(VertexConsumer out, PoseStack.Pose pose,
                                     double x1, double y1, double z1, int color1,
                                     double x2, double y2, double z2, int color2) {
        out.addVertex(pose, (float) x1, (float) y1, (float) z1)
                .setColor(color1).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
        out.addVertex(pose, (float) x2, (float) y2, (float) z2)
                .setColor(color2).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
    }

    private static void line(VertexConsumer out, PoseStack.Pose pose,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2, int color) {
        out.addVertex(pose, (float) x1, (float) y1, (float) z1)
                .setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
        out.addVertex(pose, (float) x2, (float) y2, (float) z2)
                .setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
    }

    private static int color(int a, int r, int g, int b) {
        return (Math.max(0, Math.min(255, a)) << 24)
                | (r << 16) | (g << 8) | b;
    }
}
