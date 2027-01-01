package dev.nebula.client.cosmetic;

/**
 * Small orthographic software rasteriser used by the editor preview: z-buffered, textured, with
 * alpha-tested transparency and simple face shading. No Minecraft types, so the same code path is
 * used for drawing and for converting mouse drags back into model-space movement.
 *
 * <p>Space: Java model space in pixels (x + = player's left, y + = down, z + = back). The camera
 * orbits {@code target}; a point projects to {@code (W/2 + ppb * x', H/2 + ppb * y')}.
 */
public final class CosmeticRaster {
    public static final int W = 320, H = 240;
    private static final float VISIBLE_PX = 40f; // model pixels visible vertically at zoom 1

    public final int[] color = new int[W * H];
    private final float[] depth = new float[W * H];

    public float yaw = -30f, pitch = 12f, zoom = 1f;
    public float targetX, targetY, targetZ;

    private float cy, sy, cp, sp;

    public float pixelsPerModelPx() {
        return H / VISIBLE_PX * zoom;
    }

    public void begin() {
        java.util.Arrays.fill(color, 0);
        java.util.Arrays.fill(depth, Float.MAX_VALUE);
        trig();
    }

    /** Refreshes the cached camera sin/cos from the current yaw and pitch. */
    private void trig() {
        double ya = Math.toRadians(yaw), pa = Math.toRadians(pitch);
        cy = (float) Math.cos(ya);
        sy = (float) Math.sin(ya);
        cp = (float) Math.cos(pa);
        sp = (float) Math.sin(pa);
    }

    /** Camera rotation of a direction (no translation). out = {x, y(down), z(depth)}. */
    private void rot(float x, float y, float z, float[] out) {
        float x1 = x * cy + z * sy, z1 = -x * sy + z * cy;
        out[0] = x1;
        out[1] = y * cp - z1 * sp;
        out[2] = y * sp + z1 * cp;
    }

    /** Screen movement (render pixels) of one model-space unit step along (x, y, z) in Java px. */
    public void screenVector(float x, float y, float z, float[] out2) {
        trig(); // always use the current camera, never the one from the last render
        float[] r = new float[3];
        rot(x, y, z, r);
        out2[0] = r[0] * pixelsPerModelPx();
        out2[1] = r[1] * pixelsPerModelPx();
    }

    /** Solves a * da + b * db = d for (da, db); null when the two axes are nearly parallel on screen. */
    public static float[] solve(float ax, float ay, float bx, float by, float dx, float dy) {
        float det = ax * by - ay * bx;
        if (Math.abs(det) < 1e-3f) return null;
        return new float[] {(dx * by - dy * bx) / det, (ax * dy - ay * dx) / det};
    }

    // ------------------------------------------------------------------ scene

    /** Neutral reference figure so hats, ears and shoulder pets can be judged in context. */
    public void addMannequin() {
        int head = 0xFFB9B0D8, body = 0xFF8D84B8, limb = 0xFF7A72A6;
        box(-4, -8, -4, 4, 0, 4, head);
        box(-4, 0, -2, 4, 12, 2, body);
        box(-8, 0, -2, -4, 12, 2, limb);
        box(4, 0, -2, 8, 12, 2, limb);
        box(-4, 12, -2, 0, 24, 2, limb);
        box(0, 12, -2, 4, 24, 2, limb);
        // a nose mark so the front is obvious
        box(-1, -3, -4.4f, 1, -1, -4, 0xFF5E5785);
    }

    private void box(float x0, float y0, float z0, float x1, float y1, float z1, int argb) {
        float[][] c = {
                {x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0},
                {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
        int[][] faces = {{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}, {4, 5, 1, 0}, {3, 2, 6, 7}};
        float[][] n = {{0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}};
        float[] r = new float[3];
        for (int f = 0; f < 6; f++) {
            float[] v = new float[12];
            for (int k = 0; k < 4; k++) {
                v[k * 3] = c[faces[f][k]][0];
                v[k * 3 + 1] = c[faces[f][k]][1];
                v[k * 3 + 2] = c[faces[f][k]][2];
            }
            rot(n[f][0], n[f][1], n[f][2], r);
            quad(v, null, null, 0, 0, argb, shade(r));
        }
    }

    /**
     * Draws a cosmetic through the same chain the world renderer uses:
     * player attach + (-pos) + Rz*Ry*Rx * (scale * (v - model attach)).
     */
    public void addCosmetic(CosmeticModel m, CosmeticTransform t) {
        CosmeticCategory cat = m.category();
        PngCodec.Image img = m.previewPixels();
        int[] tex = img == null ? null : img.argb();
        int tw = img == null ? 1 : img.width(), th = img == null ? 1 : img.height();

        double rx = Math.toRadians(t.rotX), ry = Math.toRadians(t.rotY), rz = Math.toRadians(t.rotZ);
        double cx = Math.cos(rx), sx = Math.sin(rx), cyy = Math.cos(ry), syy = Math.sin(ry);
        double czz = Math.cos(rz), szz = Math.sin(rz);
        // R = Rz * Ry * Rx
        double[] a = {czz, -szz, 0, szz, czz, 0, 0, 0, 1};
        double[] b = {cyy, 0, syy, 0, 1, 0, -syy, 0, cyy};
        double[] c = {1, 0, 0, 0, cx, -sx, 0, sx, cx};
        double[] ab = mul3(a, b), R = mul3(ab, c);
        // Match the world renderer's upside-down wing attachment.
        if (cat == CosmeticCategory.SAYAP) {
            R = mul3(R, new double[] {-1, 0, 0, 0, -1, 0, 0, 0, 1});
        }

        float[] v = new float[12], uv = new float[8], r = new float[3];
        CosmeticMotion.update();
        CosmeticMotion.Mesh mesh = CosmeticMotion.animate(m);
        for (int q = 0; q < mesh.quads(); q++) {
            for (int k = 0; k < 4; k++) {
                double px = (mesh.pos()[q * 12 + k * 3] - cat.modelX) * t.scale;
                double py = (mesh.pos()[q * 12 + k * 3 + 1] - cat.modelY) * t.scale;
                double pz = (mesh.pos()[q * 12 + k * 3 + 2] - cat.modelZ) * t.scale;
                v[k * 3] = (float) (R[0] * px + R[1] * py + R[2] * pz - t.x * 16 + cat.playerX);
                v[k * 3 + 1] = (float) (R[3] * px + R[4] * py + R[5] * pz - t.y * 16 + cat.playerY);
                v[k * 3 + 2] = (float) (R[6] * px + R[7] * py + R[8] * pz - t.z * 16 + cat.playerZ);
                uv[k * 2] = mesh.uv()[q * 8 + k * 2];
                uv[k * 2 + 1] = mesh.uv()[q * 8 + k * 2 + 1];
            }
            double nx = mesh.nrm()[q * 3], ny = mesh.nrm()[q * 3 + 1], nz = mesh.nrm()[q * 3 + 2];
            rot((float) (R[0] * nx + R[1] * ny + R[2] * nz), (float) (R[3] * nx + R[4] * ny + R[5] * nz),
                    (float) (R[6] * nx + R[7] * ny + R[8] * nz), r);
            quad(v, uv, tex, tw, th, 0xFFC8C8C8, shade(r));
        }
    }

    private static double[] mul3(double[] a, double[] b) {
        double[] r = new double[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) r[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
        }
        return r;
    }

    /** Face brightness from the camera-space normal: faces towards the camera and light are brighter. */
    private static float shade(float[] n) {
        float l = (n[0] * 0.35f + n[1] * -0.55f + n[2] * -0.75f) / 1.0f;
        return 0.55f + 0.45f * Math.max(0f, l);
    }

    // ------------------------------------------------------------------ rasterisation

    private void quad(float[] v, float[] uv, int[] tex, int tw, int th, int flat, float shade) {
        float[] sx = new float[4], sy2 = new float[4], sz = new float[4], r = new float[3];
        for (int k = 0; k < 4; k++) {
            rot(v[k * 3] - targetX, v[k * 3 + 1] - targetY, v[k * 3 + 2] - targetZ, r);
            sx[k] = W / 2f + r[0] * pixelsPerModelPx();
            sy2[k] = H / 2f + r[1] * pixelsPerModelPx();
            sz[k] = r[2];
        }
        for (int[] t : new int[][] {{0, 1, 2}, {0, 2, 3}}) {
            tri(sx[t[0]], sy2[t[0]], sz[t[0]], sx[t[1]], sy2[t[1]], sz[t[1]], sx[t[2]], sy2[t[2]], sz[t[2]],
                    uv, t, tex, tw, th, flat, shade);
        }
    }

    private void tri(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy2, float cz,
                     float[] uv, int[] idx, int[] tex, int tw, int th, int flat, float shade) {
        float area = (bx - ax) * (cy2 - ay) - (by - ay) * (cx - ax);
        if (Math.abs(area) < 1e-5f) return;
        int x0 = Math.max(0, (int) Math.floor(Math.min(ax, Math.min(bx, cx))));
        int x1 = Math.min(W - 1, (int) Math.ceil(Math.max(ax, Math.max(bx, cx))));
        int y0 = Math.max(0, (int) Math.floor(Math.min(ay, Math.min(by, cy2))));
        int y1 = Math.min(H - 1, (int) Math.ceil(Math.max(ay, Math.max(by, cy2))));
        float inv = 1f / area;
        for (int y = y0; y <= y1; y++) {
            float py = y + 0.5f;
            for (int x = x0; x <= x1; x++) {
                float px = x + 0.5f;
                float w0 = ((bx - px) * (cy2 - py) - (by - py) * (cx - px)) * inv;
                float w1 = ((cx - px) * (ay - py) - (cy2 - py) * (ax - px)) * inv;
                float w2 = 1f - w0 - w1;
                if (w0 < -0.001f || w1 < -0.001f || w2 < -0.001f) continue;
                float z = w0 * az + w1 * bz + w2 * cz;
                int i = y * W + x;
                if (z >= depth[i]) continue;
                int argb = flat;
                if (tex != null && uv != null) {
                    float u = w0 * uv[idx[0] * 2] + w1 * uv[idx[1] * 2] + w2 * uv[idx[2] * 2];
                    float v = w0 * uv[idx[0] * 2 + 1] + w1 * uv[idx[1] * 2 + 1] + w2 * uv[idx[2] * 2 + 1];
                    int tx = Math.max(0, Math.min(tw - 1, (int) (u * tw)));
                    int ty = Math.max(0, Math.min(th - 1, (int) (v * th)));
                    argb = tex[ty * tw + tx];
                }
                int a = argb >>> 24;
                if (a < 8) continue; // transparent texel: cutout
                int rr = Math.min(255, (int) (((argb >> 16) & 0xFF) * shade));
                int gg = Math.min(255, (int) (((argb >> 8) & 0xFF) * shade));
                int bb = Math.min(255, (int) ((argb & 0xFF) * shade));
                if (a >= 250) {
                    color[i] = 0xFF000000 | (rr << 16) | (gg << 8) | bb;
                    depth[i] = z;
                } else {
                    int dst = color[i];
                    int da = dst >>> 24;
                    float f = a / 255f;
                    int orr = (int) (rr * f + ((dst >> 16) & 0xFF) * (1 - f));
                    int ogg = (int) (gg * f + ((dst >> 8) & 0xFF) * (1 - f));
                    int obb = (int) (bb * f + (dst & 0xFF) * (1 - f));
                    color[i] = (Math.max(a, da) << 24) | (orr << 16) | (ogg << 8) | obb;
                }
            }
        }
    }
}
