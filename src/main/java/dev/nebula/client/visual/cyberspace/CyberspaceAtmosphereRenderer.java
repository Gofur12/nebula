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
 * Mobile-safe purple horizon lattice that fades independently without shaders or fog hooks.
 * It is a world-space visual accent, not a replacement for Minecraft's global fog.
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
        int baseAlpha = (int) (opacity * (105.0 + glow * 130.0));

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
            int color = argb(alpha, 112 + band * 16, 48 + band * 7, 220 + band * 10);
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
            int alpha = (int) (baseAlpha * (0.35 + pulse * 0.45));
            line(out, pose, x, cy + 1.5, z, x, cy + 11.0, z,
                    argb(alpha, 145, 75, 255));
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
