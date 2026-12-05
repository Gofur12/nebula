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
 * Mobile-safe purple horizon lattice paired with the Cyberspace world-fog tint.
 * Geometry stays world-space and uses vanilla line rendering; no custom shader or framebuffer.
 */
public final class CyberspaceAtmosphereRenderer {
    private static final long FADE_NANOS = 550_000_000L;
    private static boolean registered;
    private static long lastFrame;
    private static double opacity;

    private CyberspaceAtmosphereRenderer() {}

    public static void initialize() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(CyberspaceAtmosphereRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || context.consumers() == null) return;

        NebulaConfig cfg = NebulaConfig.get();
        boolean targetEnabled = cfg.cyberspaceEnabled && cfg.cyberspaceAtmosphereEnabled;
        long now = System.nanoTime();
        if (lastFrame == 0L) lastFrame = now;
        double step = Math.min(1.0, (double) (now - lastFrame) / FADE_NANOS);
        lastFrame = now;
        opacity += (targetEnabled ? step : -step);
        opacity = Math.max(0.0, Math.min(1.0, opacity));
        if (opacity <= 0.001) return;

        Vec3 camera = mc.gameRenderer.getMainCamera().position();
        double cx = mc.player.getX();
        double cy = mc.player.getY();
        double cz = mc.player.getZ();
        double time = now / 1_000_000_000.0;
        double speed = Math.max(0.25, Math.min(3.0, cfg.cyberspaceAnimationSpeed / 100.0));
        double glow = Math.max(0.0, Math.min(1.0, cfg.cyberspaceGlowIntensity / 100.0));
        // This control tunes the horizon lattice only; vanilla world fog stays untouched.
        double latticeIntensity = Math.max(0.0, Math.min(1.0, cfg.cyberspaceFogIntensity / 100.0));
        int baseAlpha = (int) (opacity * (155.0 + glow * 100.0) * latticeIntensity);

        PoseStack matrices = context.matrices();
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        PoseStack.Pose pose = matrices.last();
        VertexConsumer out = context.consumers().getBuffer(RenderTypes.LINES);

        // Lower tessellation on mobile-friendly density settings to reduce line vertices.
        int density = Math.max(25, Math.min(100, cfg.cyberspaceEffectDensity));
        int segments = density >= 75 ? 48 : density >= 45 ? 32 : 24;
        // Three gently breathing horizon bands create depth without covering terrain or HUD.
        for (int band = 0; band < 3; band++) {
            double radius = 11.0 + band * 3.5;
            double height = cy + 1.5 + band * 3.2
                    + Math.sin(time * speed * 0.45 + band * 1.3) * 0.28;
            int alpha = Math.max(0, Math.min(255, baseAlpha - band * 9));
            int color = argb(alpha, 155 + band * 12, 80 + band * 8, 255);
            for (int i = 0; i < segments; i++) {
                double a1 = Math.PI * 2.0 * i / segments;
                double a2 = Math.PI * 2.0 * (i + 1) / segments;
                line(out, pose,
                        cx + Math.cos(a1) * radius, height, cz + Math.sin(a1) * radius,
                        cx + Math.cos(a2) * radius, height, cz + Math.sin(a2) * radius, color);
            }
        }

        // Sparse vertical links turn the horizon bands into a subtle digital atmosphere cage.
        for (int i = 0; i < 40; i++) {
            double angle = Math.PI * 2.0 * i / 40.0;
            double radius = 11.0 + (i % 3) * 3.5;
            double x = cx + Math.cos(angle) * radius;
            double z = cz + Math.sin(angle) * radius;
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 0.8 + i * 0.71);
            int alpha = (int) (baseAlpha * (0.58 + pulse * 0.42));
            line(out, pose, x, cy + 1.5, z, x, cy + 11.0, z,
                    argb(alpha, 105, 205, 255));
        }

        // Curved vertical meridians connect the horizon bands into a continuous
        // translucent lattice wall, rather than three isolated glowing circles.
        int meridians = density >= 75 ? 40 : density >= 45 ? 32 : 24;
        int tiers = density >= 75 ? 5 : 4;
        double lower = cy + 0.8;
        double upper = cy + 12.8;
        for (int i = 0; i < meridians; i++) {
            double angle = Math.PI * 2.0 * i / meridians;
            double wave = 0.5 + 0.5 * Math.sin(time * speed * 0.62 + i * 0.47);
            double radius = 11.0 + (i % 3) * 3.5;
            double x = cx + Math.cos(angle) * radius;
            double z = cz + Math.sin(angle) * radius;
            for (int tier = 0; tier < tiers; tier++) {
                double t0 = tier / (double) tiers;
                double t1 = (tier + 1) / (double) tiers;
                double y0 = lower + (upper - lower) * t0;
                double y1 = lower + (upper - lower) * t1;
                double bend = Math.sin(t0 * Math.PI) * 0.42;
                double bendNext = Math.sin(t1 * Math.PI) * 0.42;
                double x0 = x + Math.cos(angle + Math.PI * 0.5) * bend;
                double z0 = z + Math.sin(angle + Math.PI * 0.5) * bend;
                double x1 = x + Math.cos(angle + Math.PI * 0.5) * bendNext;
                double z1 = z + Math.sin(angle + Math.PI * 0.5) * bendNext;
                int a = (int) (opacity * (62.0 + wave * 105.0) * (1.0 - t0 * 0.28));
                line(out, pose, x0, y0, z0, x1, y1, z1,
                        argb(a, 105, 175, 255));
            }
        }

        // Fine horizontal cross-links make the volume read as a digital atmosphere grid.
        for (int tier = 1; tier <= tiers; tier++) {
            double y = lower + (upper - lower) * tier / (double) tiers;
            for (int i = 0; i < meridians; i++) {
                double a1 = Math.PI * 2.0 * i / meridians;
                double a2 = Math.PI * 2.0 * (i + 1) / meridians;
                double r1 = 11.0 + (i % 3) * 3.5;
                double r2 = 11.0 + ((i + 1) % 3) * 3.5;
                double pulse = 0.5 + 0.5 * Math.sin(time * speed * 0.9 + i * 0.63 + tier);
                int a = (int) (opacity * (38.0 + pulse * 72.0));
                line(out, pose,
                        cx + Math.cos(a1) * r1, y, cz + Math.sin(a1) * r1,
                        cx + Math.cos(a2) * r2, y, cz + Math.sin(a2) * r2,
                        argb(a, 125, 105, 255));
            }
        }

        // Short vertical signal bars drift in brightness along the horizon edge.
        for (int i = 0; i < 18; i++) {
            double angle = Math.PI * 2.0 * i / 18.0;
            double radius = 15.0 + Math.sin(time * speed * 0.35 + i) * 0.8;
            double x = cx + Math.cos(angle) * radius;
            double z = cz + Math.sin(angle) * radius;
            double pulse = 0.5 + 0.5 * Math.sin(time * speed * 1.7 + i * 1.9);
            double h = 0.45 + pulse * 1.55;
            int a = (int) (opacity * (95.0 + pulse * 125.0));
            line(out, pose, x, cy + 2.0, z, x, cy + 2.0 + h, z,
                    argb(a, 155, 205, 255));
        }

        matrices.popPose();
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
}
