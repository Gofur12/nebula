package dev.nebula.client.journey;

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
import dev.nebula.client.ui.menu.SelectMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryStack;

import java.util.OptionalInt;

/** Astronot Nebula (core/astro.fsh): semua adegan digambar langsung ke layar, di bawah GUI. */
public final class JourneyShader {
    public static final int SUIT = 0, ENTER = 1, ARRIVE = 2, LAND = 3, RIFT = 4;
    private static final int UBO_SIZE = 112; // tujuh vec4

    private static final RenderPipeline[] pipelines = new RenderPipeline[5];
    private static int warmed;
    private static long warmAt;
    private static float load = 1f;          // pengecil resolusi otomatis
    private static long lastDraw;
    private static float frameAverage = 0.016f;
    private static GpuBuffer uniforms;
    private static GpuTexture shot;
    private static GpuTextureView shotView;
    private static boolean shotValid, broken;
    private static RenderPipeline blit;
    private static GpuTexture low;
    private static GpuTextureView lowView;

    private static long suitStart;
    private static boolean suitOn = true;

    private JourneyShader() {}

    public static boolean broken() {
        return broken;
    }

    // ---------- helm dan jetpack di menu ----------

    /** true: mulai memasang; false: mulai melepas (kembali ke title). */
    public static void suit(boolean on) {
        JourneyAudio.play(on ? "suit" : "unsuit");
        suitOn = on;
        suitStart = System.currentTimeMillis();
    }

    /** Karakter di title screen disentuh. */
    public static void hello() {
        JourneyAudio.play("hello");
    }

    /** Layar pilih dunia/server yang dibuka tanpa lewat title tetap memasang perlengkapan. */
    public static void ensureSuit() {
        if (!suitOn) suit(true);
    }

    /** Detik animasi pemasangan; 0 tanpa perlengkapan, 3 sudah terpasang. */
    public static float suitTime() {
        if (suitStart == 0L) return 3f;
        float e = (System.currentTimeMillis() - suitStart) / 1000f;
        return suitOn ? Math.min(3f, e) : Math.max(0f, 1.9f - e * 2.5f);
    }

    /** Karakter di dalam kotak GUI (dipakai title screen dan layar pilih dunia/server). */
    public static void menuCharacter(int x, int y, int boxW, int boxH, float yaw, float suit, long cheerStart) {
        prewarm();
        float[] r = rect(x, y, boxW, boxH);
        r[3] = (float) Math.toRadians(yaw);
        float cheer = cheerStart < 0 ? 0f : (System.currentTimeMillis() - cheerStart) / 1000f;
        draw(SUIT, suit, clock(), cheer > 1.6f ? 0f : cheer, r, null);
    }

    /** {kaki x, kaki y dari bawah, tinggi karakter, arah} dalam piksel framebuffer. */
    static float[] rect(int x, int y, int boxW, int boxH) {
        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.getMainRenderTarget();
        float s = main.width / (float) Math.max(1, mc.getWindow().getGuiScaledWidth());
        float tall = Math.min(boxH * 0.74f, boxW * 1.2f);
        float feet = y + boxH * 0.5f + tall * 0.5f;
        return new float[] { (x + boxW * 0.5f) * s, main.height - feet * s, tall * s, -0.35f };
    }

    static float clock() {
        return (System.nanoTime() / 1_000_000L % 600_000L) / 1000f;
    }

    // ---------- tangkapan layar untuk kaca pecah dan robekan ----------

    static void capture() {
        try {
            RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
            GpuDevice device = RenderSystem.getDevice();
            if (shot == null || shot.getWidth(0) != main.width || shot.getHeight(0) != main.height) {
                if (shot != null) {
                    shotView.close();
                    shot.close();
                }
                shot = device.createTexture("nebula journey shot",
                        GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
                        TextureFormat.RGBA8, main.width, main.height, 1, 1);
                shotView = device.createTextureView(shot);
            }
            device.createCommandEncoder().copyTextureToTexture(main.getColorTexture(), shot,
                    0, 0, 0, 0, 0, main.width, main.height);
            shotValid = true;
        } catch (Exception e) {
            shotValid = false;
            NebulaClient.LOGGER.warn("Tidak bisa menyalin layar", e);
        }
    }

    static void dropShot() {
        shotValid = false;
    }

    // ---------- gambar ----------

    private static RenderPipeline pipeline(int mode) {
        if (pipelines[mode] == null) {
            pipelines[mode] = RenderPipelines.register(RenderPipeline.builder()
                    .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/astro_" + mode))
                    .withVertexShader("core/screenquad")
                    .withFragmentShader(Identifier.fromNamespaceAndPath("nebula", "core/astro"))
                    .withShaderDefine("MODE", mode)
                    .withUniform("Astro", UniformType.UNIFORM_BUFFER)
                    .withSampler("Skin")
                    .withSampler("Shot")
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withDepthWrite(false)
                    .withCull(false)
                    .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                    .build());
        }
        return pipelines[mode];
    }

    /**
     * Membuat shader tiap adegan lebih dulu di title screen, satu per setengah detik, supaya tidak
     * dikompilasi tepat saat dunia baru dipilih (di HP itu yang membuat layar macet).
     */
    private static void prewarm() {
        if (warmed >= pipelines.length || broken) return;
        long now = System.currentTimeMillis();
        if (warmAt == 0L) warmAt = now + 1500L;
        if (now < warmAt) return;
        warmAt = now + 500L;
        try {
            RenderSystem.getDevice().precompilePipeline(pipeline(warmed++));
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Shader astronot belum bisa disiapkan", e);
        }
    }

    /** Turunkan resolusi adegan selama frame terasa berat; naik lagi kalau sudah ringan. */
    private static float adapt() {
        long now = System.nanoTime();
        float dt = (now - lastDraw) / 1_000_000_000f;
        lastDraw = now;
        if (dt > 0.25f) return load; // jeda antar adegan atau macet memuat dunia, bukan beban shader
        frameAverage += (dt - frameAverage) * 0.1f;
        if (frameAverage > 0.030f && load > 0.75f) {
            load -= 0.1f;
            frameAverage = 0.022f;
        } else if (frameAverage < 0.018f && load < 1f) {
            load += 0.1f;
            frameAverage = 0.022f;
        }
        return load;
    }

    /** camera: CamR, CamU, CamF, Feet (16 angka) atau null. */
    static void draw(int mode, float time, float wall, float cheer, float[] rect, float[] camera) {
        if (broken) return;
        try {
            RenderPipeline pipeline = pipeline(mode);
            Minecraft mc = Minecraft.getInstance();
            RenderTarget main = mc.getMainRenderTarget();
            GpuDevice device = RenderSystem.getDevice();
            CommandEncoder encoder = device.createCommandEncoder();
            if (uniforms == null) {
                uniforms = device.createBuffer(() -> "nebula astro ubo",
                        GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, UBO_SIZE);
            }
            GpuTextureView skin = mc.getTextureManager().getTexture(SelectMenu.skinTexture()).getTextureView();
            float[] r = rect != null ? rect : new float[] { main.width * 0.78f, main.height * 0.14f,
                    main.height * 0.64f, -0.35f };
            float[] c = camera != null ? camera : new float[16];
            // Shader penuh layar berat di GPU HP: digambar lebih kecil lalu diperbesar.
            // sebelum close-up (detik 3.6) sobekan menyatu dengan dunia, jadi dibuat lebih tajam
            float scale = mode == SUIT || mode == LAND || (mode == RIFT && time < 3.6f) ? 0.85f : 0.8f;
            if (NebulaConfig.get().quality <= 1) scale *= 0.85f;
            scale *= adapt();
            int width = Math.max(1, Math.round(main.width * scale));
            int height = Math.max(1, Math.round(main.height * scale));
            float sx = width / (float) main.width, sy = height / (float) main.height;
            if (low == null || low.getWidth(0) != width || low.getHeight(0) != height) {
                if (low != null) {
                    lowView.close();
                    low.close();
                }
                low = device.createTexture("nebula astro low",
                        GpuTexture.USAGE_RENDER_ATTACHMENT | GpuTexture.USAGE_TEXTURE_BINDING,
                        TextureFormat.RGBA8, width, height, 1, 1);
                lowView = device.createTextureView(low);
            }
            if (blit == null) {
                blit = RenderPipelines.register(RenderPipeline.builder()
                        .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/astro_blit"))
                        .withVertexShader("core/screenquad")
                        .withFragmentShader(Identifier.fromNamespaceAndPath("nebula", "core/astro_blit"))
                        .withSampler("Source")
                        .withBlend(BlendFunction.TRANSLUCENT)
                        .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                        .withDepthWrite(false)
                        .withCull(false)
                        .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                        .build());
            }
            try (MemoryStack stack = MemoryStack.stackPush()) {
                encoder.writeToBuffer(uniforms.slice(), Std140Builder.onStack(stack, UBO_SIZE)
                        .putVec4(width, height, time, wall)
                        .putVec4(mode, SelectMenu.slimSkin() ? 1f : 0f, shotValid ? 1f : 0f, cheer)
                        .putVec4(r[0] * sx, r[1] * sy, r[2] * sy, r[3])
                        .putVec4(c[0], c[1], c[2], c[3])
                        .putVec4(c[4], c[5], c[6], c[7])
                        .putVec4(c[8], c[9], c[10], c[11])
                        .putVec4(c[12], c[13], c[14], c[15])
                        .get());
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "nebula astro",
                    lowView, OptionalInt.of(0))) {
                pass.setPipeline(pipeline);
                pass.setUniform("Astro", uniforms);
                pass.bindTexture("Skin", skin, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
                pass.bindTexture("Shot", shotValid ? shotView : skin,
                        RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                pass.draw(0, 3);
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "nebula astro blit",
                    main.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(blit);
                pass.bindTexture("Source", lowView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                pass.draw(0, 3);
            }
        } catch (Exception e) {
            broken = true;
            NebulaClient.LOGGER.error("Shader astronot gagal, memakai tampilan bawaan", e);
        }
    }
}
