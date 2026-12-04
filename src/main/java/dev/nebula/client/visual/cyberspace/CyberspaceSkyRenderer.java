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
    private static final double RADIUS = 42.0;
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
        double intensity = Math.max(0.0, Math.min(1.0, cfg.cyberspaceGlowIntensity / 100.0)) * opacity;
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
            int color = color((int) (intensity * (105 + pulse * 105)), 75, 185, 255);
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
            int c = color((int) (intensity * (90 + pulse * 115)), 105, 195, 255);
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

        // Moving light points travel around the dome without allocating per-frame objects.
        for (int i = 0; i < 8; i++) {
            double a = time * speed * (0.12 + i * 0.009) + i * 0.785;
            double elevation = 0.28 + 0.42 * (0.5 + 0.5 * Math.sin(time * speed * 0.35 + i * 1.7));
            double rr = RADIUS * Math.cos(elevation);
            double x = cx + Math.cos(a) * rr;
            double z = cz + Math.sin(a) * rr;
            double y = cy + RADIUS * Math.sin(elevation);
            int c = color((int) (intensity * 255), 190, 225, 255);
            line(out, pose, x - 0.18, y, z, x + 0.18, y, z, c);
            line(out, pose, x, y - 0.18, z, x, y + 0.18, z, c);
        }

        poseStack.popPose();
    }

    private static void line(VertexConsumer out, PoseStack.Pose pose,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2, int color) {
        out.addVertex(pose, (float) x1, (float) y1, (float) z1)
                .setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(1.0F);
        out.addVertex(pose, (float) x2, (float) y2, (float) z2)
                .setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(1.0F);
    }

    private static int color(int a, int r, int g, int b) {
        return (Math.max(0, Math.min(255, a)) << 24)
                | (r << 16) | (g << 8) | b;
    }
}
