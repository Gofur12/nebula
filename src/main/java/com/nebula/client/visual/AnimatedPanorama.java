package com.nebula.client.visual;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.InputStream;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Modul "Animated Panorama": background title screen nebula beranimasi, tampilan penuh seperti fotonya.
 * 60 frame animasi (loop 10 dtk) dicampur (cross-fade) tiap frame render, jadi gerak halus di 60 fps.
 *
 * API Minecraft yang sensitif versi ditandai [VERSI].
 */
@Environment(EnvType.CLIENT)
public final class AnimatedPanorama {
    // === Setting modul (sambungkan ke Config Manager / Visual Hub) ===
    public static boolean enabled = false;      // OFF secara default
    public static float animFps = 6.0f;         // kecepatan animasi (6 = loop 10 dtk), dicampur halus
    public static float panDegPerSec = 3.0f;    // geser horizontal; 0 = diam
    public static float zoom = 1.0f;            // 1.0 = tampilan penuh; >1 lebih dekat

    private static final String MOD_ID = "nebula";   // [GANTI] sesuaikan dengan mod id proyek
    private static final int FRAMES = 60;
    private static final int TEX_W = 800, TEX_H = 400;

    private static final Identifier ID_A = Identifier.fromNamespaceAndPath(MOD_ID, "animated_panorama_a"); // [VERSI]
    private static final Identifier ID_B = Identifier.fromNamespaceAndPath(MOD_ID, "animated_panorama_b");
    private static DynamicTexture texA, texB;
    private static int idxA = -1;
    private static boolean failed = false;
    // PNG decoding happens off-thread; NativeImage upload remains on the render thread.
    private static CompletableFuture<FramePair> pendingFrames;
    private static int pendingFrameIndex = -1;
    private static int generation = 0;
    private static int pendingGeneration = -1;

    private static final class FramePair implements AutoCloseable {
        final NativeImage first;
        final NativeImage second;

        FramePair(NativeImage first, NativeImage second) {
            this.first = first;
            this.second = second;
        }

        @Override public void close() {
            first.close();
            second.close();
        }
    }
    private static long startNanos = System.nanoTime();

    private AnimatedPanorama() {}

    public static void init() { /* tidak perlu tick handler; semua berbasis waktu render */ }

    /** Dipanggil dari mixin. true = panorama vanilla dibatalkan karena sudah digambar di sini. */
    public static boolean render(GuiGraphics g) {
        if (!enabled || failed) return false;
        Minecraft mc = Minecraft.getInstance();
        if (texA == null) {
            try {
                texA = new DynamicTexture(() -> "nebula_pano_a", TEX_W, TEX_H, false); // [VERSI]
                texB = new DynamicTexture(() -> "nebula_pano_b", TEX_W, TEX_H, false);
                mc.getTextureManager().register(ID_A, texA);                          // [VERSI]
                mc.getTextureManager().register(ID_B, texB);
            } catch (Throwable t) { failed = true; return false; }
        }

        float sec = (System.nanoTime() - startNanos) / 1_000_000_000f;
        float f = sec * animFps;
        int i = ((int) Math.floor(f)) % FRAMES;
        float frac = f - (float) Math.floor(f);
        if (i != idxA) {
            // Never decode PNGs or upload textures synchronously in the title-screen render call.
            // Keep the previous pair visible while the next pair is prepared in the background.
            if (pendingFrames == null) {
                pendingFrameIndex = i;
                final int requested = i;
                final ResourceManager resources = mc.getResourceManager();
                pendingGeneration = generation;
                pendingFrames = CompletableFuture.supplyAsync(() -> decodePair(resources, requested));
            }

            if (pendingFrames.isDone()) {
                CompletableFuture<FramePair> completed = pendingFrames;
                int completedIndex = pendingFrameIndex;
                int completedGeneration = pendingGeneration;
                pendingFrames = null;
                pendingFrameIndex = -1;
                pendingGeneration = -1;

                FramePair pair = null;
                try {
                    pair = completed.join();
                } catch (CompletionException ignored) {
                    // A missing or invalid frame is handled below without crashing the menu.
                }

                if (completedGeneration != generation) {
                    if (pair != null) pair.close();
                } else if (pair == null) {
                    if (completedIndex == i) failed = true;
                } else {
                    // Accept a completed pair even if the animation clock advanced while decoding;
                    // otherwise slow storage could keep invalidating every request on mobile.
                    try (FramePair decoded = pair) {
                        NativeImage dstA = texA.getPixels();
                        NativeImage dstB = texB.getPixels();
                        if (dstA == null || dstB == null
                                || dstA.getWidth() != decoded.first.getWidth()
                                || dstA.getHeight() != decoded.first.getHeight()
                                || dstB.getWidth() != decoded.second.getWidth()
                                || dstB.getHeight() != decoded.second.getHeight()) {
                            failed = true;
                        } else {
                            dstA.copyFrom(decoded.first);
                            dstB.copyFrom(decoded.second);
                            texA.upload();
                            texB.upload();
                            idxA = completedIndex;
                        }
                    } catch (Throwable uploadFailure) {
                        failed = true;
                    }
                }
            }

            if (failed) return false;
            // On the first load, let the caller draw its normal fallback until textures are ready.
            if (idxA < 0) return false;
        }

        int sw = g.guiWidth(), sh = g.guiHeight();
        float scale = (sh / (float) TEX_H) * zoom;
        int srcH = Math.min(TEX_H, Math.round(sh / scale));
        int srcW = Math.min(TEX_W, Math.round(sw / scale));
        float offset = ((sec * panDegPerSec) / 360f * TEX_W) % TEX_W;
        float sway = (float) Math.sin(sec * 0.15) * 0.5f + 0.5f;       // goyangan vertikal (hanya terasa jika zoom > 1)
        int v = Math.round((TEX_H - srcH) * sway);

        int u0 = (int) offset;
        int first = Math.min(srcW, TEX_W - u0);
        int destFirst = Math.round(first * scale);
        int alphaB = ((int) (Math.max(0f, Math.min(1f, frac)) * 255f)) << 24 | 0x00FFFFFF;

        drawLayer(g, ID_A, u0, v, first, srcW, srcH, destFirst, sw, sh, 0xFFFFFFFF);
        drawLayer(g, ID_B, u0, v, first, srcW, srcH, destFirst, sw, sh, alphaB);
        return true;
    }

    private static void drawLayer(GuiGraphics g, Identifier id, int u0, int v, int first, int srcW, int srcH,
                                  int destFirst, int sw, int sh, int argb) {
        // [VERSI] blit dengan region sumber != tujuan + warna/alpha (1.21.6+):
        // blit(pipeline, id, x, y, u, v, destW, destH, regionW, regionH, texW, texH, color)
        g.blit(RenderPipelines.GUI_TEXTURED, id, 0, 0, (float) u0, (float) v, destFirst, sh, first, srcH, TEX_W, TEX_H, argb);
        if (first < srcW) { // sambungan wrap di tepi kanan tekstur
            g.blit(RenderPipelines.GUI_TEXTURED, id, destFirst, 0, 0f, (float) v, sw - destFirst, sh, srcW - first, srcH, TEX_W, TEX_H, argb);
        }
    }

    private static FramePair decodePair(ResourceManager resources, int idx) {
        NativeImage first = decodeFrame(resources, idx);
        if (first == null) return null;
        NativeImage second = decodeFrame(resources, (idx + 1) % FRAMES);
        if (second == null) {
            first.close();
            return null;
        }
        return new FramePair(first, second);
    }

    private static NativeImage decodeFrame(ResourceManager resources, int idx) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID,
                String.format("textures/panorama/f%03d.png", idx));
        try {
            Optional<Resource> res = resources.getResource(id);
            if (res.isEmpty()) return null;
            try (InputStream in = res.get().open()) {
                NativeImage image = NativeImage.read(in);
                if (image.getWidth() != TEX_W || image.getHeight() != TEX_H) {
                    image.close();
                    return null;
                }
                return image;
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Panggil saat resource reload (F3+T) atau modul di-toggle. */
    public static void reset() {
        generation++;
        failed = false;
        idxA = -1;
        startNanos = System.nanoTime();
    }
}
