package com.nebula.client.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nebula.client.config.NebulaConfig;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

/**
 * Modul "Custom Sky" (Nebula): langit 3D berbentuk bola yang dipetakan dari foto nebula.
 * 5 lapisan bola bersusun (awan, gas magenta, inti, bintang A, bintang B) dengan alpha sendiri-sendiri.
 * Tiap lapisan bergeser sedikit berbeda (selalu dibatasi beberapa derajat) supaya bentuk tetap seperti
 * foto tapi terasa punya kedalaman. Hanya tekstur biasa, tanpa shader khusus (aman untuk Mobile GLUES).
 *
 * API Minecraft yang sensitif versi ditandai [VERSI].
 */
@Environment(EnvType.CLIENT)
public final class NebulaSky {
    // === Setting modul (sambungkan ke Config Manager / Visual Hub) ===
    public static boolean enabled = false;        // OFF secara default
    public static float brightness = 1.0f;        // 0..1.5
    public static float speed = 1.0f;             // pengali kecepatan animasi
    public static boolean hideVanillaSky = true;  // sembunyikan matahari/bulan/bintang vanilla saat aktif
    public static boolean flipWinding = false;    // ubah ke true kalau langit tidak terlihat (sisi dalam ter-cull)

    private static final String MOD_ID = "nebula"; // [GANTI] sesuaikan dengan mod id proyek
    private static final float R = 100f;
    private static final int LAT = 24, LON = 48;

    private static final Identifier CLOUD   = tex("cloud");
    private static final Identifier GAS     = tex("gas");
    private static final Identifier CORE    = tex("core");
    private static final Identifier STARS_A = tex("stars_a");
    private static final Identifier STARS_B = tex("stars_b");
    private static final long START = System.nanoTime();

    private NebulaSky() {}

    private static Identifier tex(String n) {
        return Identifier.fromNamespaceAndPath(MOD_ID, "textures/sky/" + n + ".png"); // [VERSI]
    }

    /** Dipanggil dari mixin. true = sky vanilla (matahari/bulan/bintang) dibatalkan. */
    public static boolean render(PoseStack pose, MultiBufferSource.BufferSource buffers) {
        // Read the shared Custom Sky settings directly so profiles/config reloads
        // immediately control this renderer without a second UI registry.
        NebulaConfig config = NebulaConfig.get();
        enabled = config.customSkyEnabled && config.customSky3dLayersEnabled;
        brightness = config.customSky3dBrightness / 100.0f;
        speed = config.customSky3dSpeed / 100.0f;
        hideVanillaSky = config.customSky3dHideVanilla;
        if (!enabled) return false;
        float t = ((System.nanoTime() - START) / 1_000_000_000f) * speed;
        float base = t * 0.25f; // putaran global pelan (derajat), semua lapisan ikut

        layer(pose, buffers, CLOUD,   base + 2.0f * sin(t * 0.05f),        1.5f * sin(t * 0.037f),       1.0f);
        layer(pose, buffers, GAS,     base - 2.5f * sin(t * 0.05f + 0.6f), 1.2f * sin(t * 0.041f + 1f),  0.88f + 0.12f * sin(t * 0.6f));
        layer(pose, buffers, CORE,    base + 0.5f * sin(t * 0.07f),        0f,                           0.85f + 0.15f * sin(t * 1.7f));
        layer(pose, buffers, STARS_A, base,                                0f,                           0.65f + 0.35f * sin(t * 2.3f));
        layer(pose, buffers, STARS_B, base,                                0f,                           0.65f + 0.35f * sin(t * 1.9f + 2f));
        return hideVanillaSky;
    }

    private static float sin(float x) { return (float) Math.sin(x); }

    private static void layer(PoseStack pose, MultiBufferSource.BufferSource buffers, Identifier tex,
                              float yawDeg, float pitchDeg, float alpha) {
        int a = Math.round(Math.max(0f, Math.min(1f, alpha)) * 255f);
        int c = Math.round(Math.max(0f, Math.min(1f, brightness)) * 255f);
        int argb = (a << 24) | (c << 16) | (c << 8) | c;

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(yawDeg));
        pose.mulPose(Axis.XP.rotationDegrees(pitchDeg));
        Matrix4f m = pose.last().pose();
        VertexConsumer vc = buffers.getBuffer(RenderType.celestial(tex)); // [VERSI]

        for (int i = 0; i < LAT; i++) {
            float lat0 = (float) (Math.PI * ((float) i / LAT - 0.5));
            float lat1 = (float) (Math.PI * ((float) (i + 1) / LAT - 0.5));
            float v0 = 0.5f - lat0 / (float) Math.PI, v1 = 0.5f - lat1 / (float) Math.PI;
            for (int j = 0; j < LON; j++) {
                float lon0 = (float) (2 * Math.PI * j / LON), lon1 = (float) (2 * Math.PI * (j + 1) / LON);
                float u0 = (float) j / LON, u1 = (float) (j + 1) / LON;
                float[][] p = {
                    pt(lat0, lon0, u0, v0), pt(lat1, lon0, u0, v1),
                    pt(lat1, lon1, u1, v1), pt(lat0, lon1, u1, v0)
                };
                for (int k = 0; k < 4; k++) {
                    float[] q = p[flipWinding ? 3 - k : k];
                    vc.addVertex(m, q[0], q[1], q[2]).setUv(q[3], q[4]).setColor(argb); // [VERSI]
                }
            }
        }
        buffers.endBatch(); // jaga urutan lapisan
        pose.popPose();
    }

    /** Titik pada bola; lon=0 menghadap utara (-Z), lon bertambah ke arah timur (+X) sehingga gambar tidak terbalik. */
    private static float[] pt(float lat, float lon, float u, float v) {
        float cl = (float) Math.cos(lat);
        return new float[]{R * cl * (float) Math.sin(lon), R * (float) Math.sin(lat), -R * cl * (float) Math.cos(lon), u, v};
    }
}
