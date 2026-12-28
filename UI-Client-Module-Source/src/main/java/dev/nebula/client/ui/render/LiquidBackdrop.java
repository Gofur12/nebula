package dev.nebula.client.ui.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Vector2f;
import org.lwjgl.system.MemoryStack;

import java.util.OptionalInt;

/**
 * Real liquid glass: copies what is already on screen, then draws a blurred and
 * refracted rounded panel underneath the GUI (GUI elements are composited later).
 */
public final class LiquidBackdrop {
    private LiquidBackdrop() {}

    private static final int UBO_SIZE = 48; // three vec4
    private static RenderPipeline pipeline;
    private static GpuTexture copy;
    private static GpuTextureView copyView;
    private static GpuBuffer uniforms;
    private static boolean broken;
    private static long copiedAt;
    private static long lastCall;
    private static long slowSince;
    private static boolean tooSlow;

    private static RenderPipeline pipeline() {
        if (pipeline == null) {
            pipeline = RenderPipelines.register(RenderPipeline.builder()
                    .withLocation(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "pipeline/liquid_glass"))
                    .withVertexShader("core/screenquad")
                    .withFragmentShader(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "core/liquid_glass"))
                    .withSampler("Sampler0")
                    .withUniform("Glass", UniformType.UNIFORM_BUFFER)
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withDepthWrite(false)
                    .withCull(false)
                    .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                    .build());
        }
        return pipeline;
    }

    /** FPS di bawah 40 selama 3 detik: blur dimatikan sampai game dibuka ulang (tidak kedip-kedip). */
    private static boolean tooSlow(long now) {
        if (now - lastCall > 500_000_000L || Minecraft.getInstance().getFps() >= 40) slowSince = 0L;
        else if (slowSince == 0L) slowSince = now;
        else if (now - slowSince > 3_000_000_000L) tooSlow = true;
        lastCall = now;
        return tooSlow;
    }

    /** Draws glass behind the given GUI rectangle. Returns false so callers can use the flat fallback. */
    public static boolean draw(GuiGraphics g, int x, int y, int w, int h, int radius) {
        NebulaConfig cfg = NebulaConfig.get();
        // Blur asli menyalin layar lalu memproses tiap piksel: hanya untuk High. Draw.quality ikut
        // dicek supaya HP yang diturunkan otomatis (mis. Helio G81) tidak menjalankannya.
        if (broken || cfg.quality < 2 || Draw.quality < 2 || w < 40 || h < 30) return false;
        if (cfg.adaptiveUi && tooSlow(System.nanoTime())) return false;
        try {
            Minecraft mc = Minecraft.getInstance();
            RenderTarget main = mc.getMainRenderTarget();
            GpuDevice device = RenderSystem.getDevice();
            CommandEncoder encoder = device.createCommandEncoder();
            int fw = main.width, fh = main.height;

            boolean fresh = copy == null || copy.getWidth(0) != fw || copy.getHeight(0) != fh;
            if (fresh) {
                if (copyView != null) copyView.close();
                if (copy != null) copy.close();
                copy = device.createTexture("nebula glass copy",
                        GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
                        TextureFormat.RGBA8, fw, fh, 1, 1);
                copyView = device.createTextureView(copy);
            }
            if (uniforms == null) {
                uniforms = device.createBuffer(() -> "nebula glass ubo",
                        GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, UBO_SIZE);
            }
            // Panel-panel dalam satu frame memakai salinan yang sama.
            long nowNano = System.nanoTime();
            if (fresh || nowNano - copiedAt > 12_000_000L) {
                encoder.copyTextureToTexture(main.getColorTexture(), copy, 0, 0, 0, 0, 0, fw, fh);
                copiedAt = nowNano;
            }

            // GUI units -> framebuffer pixels, honouring the open/bounce pose.
            Vector2f a = g.pose().transformPosition(x, y, new Vector2f());
            Vector2f b = g.pose().transformPosition(x + w, y + h, new Vector2f());
            float gs = (float) mc.getWindow().getGuiScale();
            float rx = a.x * gs, rw = (b.x - a.x) * gs, rh = (b.y - a.y) * gs;
            float ry = fh - b.y * gs; // OpenGL origin is bottom-left
            float r = radius * rw / w;

            float time = cfg.animations ? (System.nanoTime() / 1_000_000L % 600_000L) / 1000f : 0f;
            // Liquid droplet that follows the pointer / finger.
            boolean spatial = WorldGui.wanted();
            // Di panel 3D, posisi kursor memakai koordinat panel yang sudah dipetakan.
            float mx = spatial ? (float) mc.mouseHandler.getScaledXPos(mc.getWindow()) * gs
                    : (float) (mc.mouseHandler.xpos() * fw / Math.max(1, mc.getWindow().getScreenWidth()));
            float my = fh - (spatial ? (float) mc.mouseHandler.getScaledYPos(mc.getWindow()) * gs
                    : (float) (mc.mouseHandler.ypos() * fh / Math.max(1, mc.getWindow().getScreenHeight())));

            try (MemoryStack stack = MemoryStack.stackPush()) {
                encoder.writeToBuffer(uniforms.slice(), Std140Builder.onStack(stack, UBO_SIZE)
                        .putVec4(rx, ry, rw, rh)
                        .putVec4(r, time, Draw.alpha, cfg.blur / 100f)
                        .putVec4(mx, my, cfg.glassDistortion / 100f, cfg.glassChromatic / 100f)
                        .get());
            }
            // Saat spatial, kaca digambar ke lapisan sendiri supaya ikut miring bersama panel.
            GpuTextureView target = spatial ? WorldGui.glassTarget(fw, fh) : main.getColorTextureView();
            try (RenderPass pass = encoder.createRenderPass(() -> "nebula liquid glass",
                    target, OptionalInt.empty())) {
                // Hanya proses area panel (plus tonjolan dan bayangan), bukan seluruh layar.
                float margin = Math.max(r, 12f) * 2f + 40f;
                float x0 = rx - margin, y0 = ry - margin, x1 = rx + rw + margin, y1 = ry + rh + margin;
                if (mx > x0 - margin && mx < x1 + margin && my > y0 - margin && my < y1 + margin) {
                    x0 = Math.min(x0, mx - margin);
                    y0 = Math.min(y0, my - margin);
                    x1 = Math.max(x1, mx + margin);
                    y1 = Math.max(y1, my + margin);
                }
                int sx = Math.max(0, (int) x0), sy = Math.max(0, (int) y0);
                int sw = Math.min(fw, (int) Math.ceil(x1)) - sx, sh = Math.min(fh, (int) Math.ceil(y1)) - sy;
                if (sw <= 0 || sh <= 0) return true;
                pass.enableScissor(sx, sy, sw, sh);
                pass.setPipeline(pipeline());
                pass.setUniform("Glass", uniforms);
                pass.bindTexture("Sampler0", copyView,
                        RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                pass.draw(0, 3);
            }
            return true;
        } catch (Exception e) {
            broken = true;
            NebulaClient.LOGGER.error("Liquid glass shader disabled, using flat glass", e);
            return false;
        }
    }
}
