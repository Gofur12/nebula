package dev.nebula.client.cosmetic;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/**
 * Animation for every cosmetic: cloth-like capes, strings that trail behind the head and idle
 * motion for pets and ears. Driven by springs that follow the local player's movement; the same
 * deformation is used in the world and in the menu preview.
 */
final class CosmeticMotion {
    private static float capeAngle = 0.12f, capeVel, fwd, fwdVel, side, sideVel, lastYaw, lastHeadYaw;
    private static float speed, headPitch;
    private static long last;
    private static Object lastPlayer;

    private static final float CAPE_Z = 2f;      // cape hangs from the shoulder edge, model pixels
    private static final float CAPE_LEN = 16f;
    private static final int CAPE_STEPS = 16;
    private static final int CAPE_SPLIT = 6;     // strips per cape face so the cloth can curve

    private CosmeticMotion() {}

    private static float time() {
        return (System.nanoTime() / 1_000_000L % 1_000_000L) / 1000f;
    }

    static void update() {
        long now = System.nanoTime();
        float dt = (now - last) / 1_000_000_000f;
        var p = Minecraft.getInstance().player;
        if (p != lastPlayer) {
            lastPlayer = p;
            last = 0;
            capeAngle = 0.12f;
            capeVel = fwd = fwdVel = side = sideVel = speed = headPitch = flight = 0f;
            flightTick = Integer.MIN_VALUE;
            CLOTH.clear();
            CUSTOM.clear();
            dt = 0f;
        }
        if (last != 0 && dt < 0.004f) return;
        float ahead = 0f, right = 0f, turn = 0f, fall = 0f, run = 0f;
        boolean fresh = last == 0 || dt > 0.25f;
        last = now;
        if (p != null) {
            var v = p.getDeltaMovement();
            float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
            ahead = (float) (-v.x * Math.sin(yaw) + v.z * Math.cos(yaw));   // blocks per tick
            right = (float) (-v.x * Math.cos(yaw) - v.z * Math.sin(yaw));
            if (!fresh) {
                float bodyTurn = Mth.wrapDegrees(p.yBodyRot - lastYaw);
                float headTurn = Mth.wrapDegrees(p.getYHeadRot() - lastHeadYaw);
                turn = Mth.clamp((bodyTurn + headTurn) / Math.max(dt, 0.01f) / 360f, -1.5f, 1.5f);
            }
            lastYaw = p.yBodyRot;
            lastHeadYaw = p.getYHeadRot();
            fall = p.onGround() ? 0f : (float) -v.y;
            run = Math.min(1f, (float) Math.hypot(v.x, v.z) * 4f);
            headPitch = p.getXRot() * Mth.DEG_TO_RAD;
        }
        if (fresh) {
            capeVel = fwdVel = sideVel = 0f;
            return;
        }
        speed += (run - speed) * Math.min(1f, dt * 6f);

        float t = time();
        float breeze = Mth.sin(t * 1.9f) * 0.07f + Mth.sin(t * 0.7f) * 0.05f;
        float step = Mth.sin(t * 11f) * 0.12f * speed;
        float capeGoal = Mth.clamp(0.14f + Math.max(0f, ahead) * 3.6f + fall * 1.4f + breeze + step, 0.03f, 1.45f);
        float fwdGoal = Mth.clamp(ahead * 2.6f + fall * 0.5f + breeze + step, -1.1f, 1.1f);
        float sideGoal = Mth.clamp(right * 2.6f + turn * 0.7f + Mth.sin(t * 1.3f) * 0.07f, -1f, 1f);

        for (float left = dt; left > 0f; left -= 1f / 120f) {
            float h = Math.min(left, 1f / 120f);
            capeVel += ((capeGoal - capeAngle) * 60f - capeVel * 7f) * h;
            capeAngle += capeVel * h;
            fwdVel += ((fwdGoal - fwd) * 40f - fwdVel * 2.6f) * h;      // loose: keeps swinging
            fwd += fwdVel * h;
            sideVel += ((sideGoal - side) * 40f - sideVel * 2.6f) * h;
            side += sideVel * h;
        }
        capeAngle = Mth.clamp(capeAngle, 0.02f, 1.6f);
    }

    /** Vertex data ready to draw: 12 position, 8 uv and 3 normal floats per quad. */
    record Mesh(float[] pos, float[] uv, float[] nrm, int quads) {}

    /** Rotation / bob of the whole cosmetic for pets and ears: {rotX, rotZ, liftPixels}. */
    static float[] idle(CosmeticCategory cat) {
        float t = time();
        return switch (cat) {
            case TEDDY -> new float[] {Mth.sin(t * 2.1f) * 0.05f + speed * Mth.sin(t * 11f) * 0.08f,
                    Mth.sin(t * 1.3f) * 0.07f + side * 0.12f, Math.abs(Mth.sin(t * 5.5f)) * speed * 0.8f};
            case ANAK_BEBEK -> new float[] {Mth.sin(t * 3.3f) * 0.09f, Mth.sin(t * 2.2f) * 0.08f + side * 0.1f,
                    Math.abs(Mth.sin(t * 6f)) * (0.25f + speed)};
            case HEWAN -> new float[] {Mth.sin(t * 2.4f) * 0.045f - fwd * 0.08f, Mth.sin(t * 1.7f) * 0.05f + side * 0.1f,
                    Math.max(0f, Mth.sin(t * 2.4f)) * 0.35f};
            case TELINGA -> {
                float c = t % 3.2f;   // a short twitch every few seconds
                yield new float[] {-fwd * 0.12f, c < 0.35f ? Mth.sin(c / 0.35f * Mth.TWO_PI) * 0.1f : side * 0.08f, 0f};
            }
            // Sayap dan ekor ikut tertarik saat lari, belok, dan lompat.
            case SAYAP -> new float[] {-fwd * 0.16f + Mth.sin(t * 11f) * 0.05f * speed, side * 0.10f, 0f};
            case EKOR -> new float[] {-fwd * 0.22f + Mth.sin(t * 2.4f) * 0.04f, side * 0.22f + Mth.sin(t * 7f) * 0.07f * speed, 0f};
            default -> null;
        };
    }

    private record CachedCloth(long time, Mesh mesh) {}
    private static final java.util.Map<CosmeticModel, CachedCloth> CLOTH = new java.util.WeakHashMap<>();

    private static float flight;
    private static int flightTick = Integer.MIN_VALUE;
    private static final java.util.Map<CosmeticModel, Cached> CUSTOM = new java.util.WeakHashMap<>();
    private record Cached(int tick, int speedBand, int flightBand, Mesh mesh) {}
    static Mesh animate(CosmeticModel m) {
        if (m.customAnimation() != null) {
            var p = Minecraft.getInstance().player;
            // Pakai partial tick supaya kepakan halus, bukan patah-patah 20 kali per detik.
            float tick = p == null ? 0f
                    : p.tickCount + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
            float target = p != null && (p.getAbilities().flying || p.isFallFlying()) ? 1f : 0f;
            int ti = (int) (tick * (lite() ? 1f : 3f));
            if (p != null && p.tickCount != flightTick) {
                flightTick = p.tickCount;
                flight += Math.max(-0.08f, Math.min(0.08f, target - flight));
            }
            // Quantize the cache inputs as well as time: speed changes every frame
            // while accelerating, so exact float equality defeats the cache.
            int speedBand = Math.round(speed * 16f);
            int flightBand = Math.round(flight * 32f);
            Cached cached = CUSTOM.get(m);
            if (cached != null && cached.tick == ti && cached.speedBand == speedBand
                    && cached.flightBand == flightBand) return cached.mesh;
            CosmeticGeometry g = m.customAnimation().bake(tick, speedBand / 16f, flightBand / 32f);
            Mesh mesh = new Mesh(g.pos, g.uv, g.nrm, g.quadCount);
            CUSTOM.put(m, new Cached(ti, speedBand, flightBand, mesh));
            return mesh;
        }
        CosmeticGeometry g = m.geometry();
        CosmeticCategory cat = m.category();
        if (cat.slot().equals("cape") || cat == CosmeticCategory.KASA || cat == CosmeticCategory.TOPI) {
            // World and preview can submit the same cosmetic more than once per frame.
            // Reuse the deformed mesh for a short interval instead of rebuilding all strips.
            long now = System.nanoTime();
            CachedCloth cached = CLOTH.get(m);
            if (cached != null && now - cached.time() < (lite() ? 50_000_000L : 16_000_000L)) return cached.mesh();
            Mesh mesh = cat.slot().equals("cape") ? cape(g) : strings(g, cat);
            CLOTH.put(m, new CachedCloth(now, mesh));
            return mesh;
        }
        return new Mesh(g.pos, g.uv, g.nrm, g.quadCount);
    }

    /** Everything below the ears trails behind the head and ripples like a cord. */
    private static Mesh strings(CosmeticGeometry g, CosmeticCategory cat) {
        float from = -6f - cat.playerY + cat.modelY;     // head space -6 expressed in model space
        float t = time();
        float swingZ = fwd - headPitch;                  // keep hanging down when looking up or down
        float[] pos = g.pos.clone();
        for (int i = 0; i < pos.length; i += 3) {
            float hang = pos[i + 1] - from;
            if (hang <= 0f) continue;
            float wave = Mth.sin(t * 7f - hang * 0.32f) * (0.04f + 0.10f * speed);
            float idle = Mth.sin(t * 2.2f - hang * 0.18f) * 0.07f;
            float ax = Mth.clamp(side + idle * 0.8f + wave * 0.5f, -1.2f, 1.2f);
            float az = Mth.clamp(swingZ + idle + wave, -1.3f, 1.3f);
            float bend = Math.min(1f, 0.35f + hang / 18f);   // tips move more than the roots
            ax *= bend;
            az *= bend;
            pos[i] += hang * Mth.sin(ax);
            pos[i + 2] += hang * Mth.sin(az);
            pos[i + 1] -= hang * (2f - Mth.cos(ax) - Mth.cos(az)) * 0.7f;
        }
        return new Mesh(pos, g.uv, g.nrm, g.quadCount);
    }

    /** Cuts every face into strips and bends them along a curve with a travelling ripple. */
    private static Mesh cape(CosmeticGeometry g) {
        float t = time();
        float[] cy = new float[CAPE_STEPS + 1], cz = new float[CAPE_STEPS + 1], th = new float[CAPE_STEPS + 1];
        float ds = CAPE_LEN / CAPE_STEPS;
        for (int i = 0; i <= CAPE_STEPS; i++) {
            float s = i / (float) CAPE_STEPS;
            float ripple = Mth.sin(t * (4f + speed * 6f) - s * 4.2f) * (0.05f + 0.20f * speed) * s;
            th[i] = Math.max(0f, capeAngle * (0.6f + 0.55f * s) + ripple);
            if (i > 0) {
                float mid = (th[i] + th[i - 1]) / 2f;
                cy[i] = cy[i - 1] + Mth.cos(mid) * ds;
                cz[i] = cz[i - 1] + Mth.sin(mid) * ds;
            }
        }
        int max = g.quadCount * CAPE_SPLIT;
        float[] pos = new float[max * 12], uv = new float[max * 8], nrm = new float[max * 3];
        int n = 0;
        for (int q = 0; q < g.quadCount; q++) {
            int p = q * 12;
            // split across the edge pair that runs down the cape
            float along01 = Math.abs(g.pos[p + 4] - g.pos[p + 1]), along12 = Math.abs(g.pos[p + 7] - g.pos[p + 4]);
            boolean first = along01 > along12;
            int splits = Math.max(along01, along12) < 2f ? 1 : CAPE_SPLIT;
            for (int k = 0; k < splits; k++) {
                float a = k / (float) splits, b = (k + 1) / (float) splits;
                int[] from = first ? new int[] {0, 0, 3, 3} : new int[] {0, 1, 1, 0};
                int[] to = first ? new int[] {1, 1, 2, 2} : new int[] {3, 2, 2, 3};
                float[] f = first ? new float[] {a, b, b, a} : new float[] {a, a, b, b};
                for (int c = 0; c < 4; c++) {
                    float x = mix(g.pos[p + from[c] * 3], g.pos[p + to[c] * 3], f[c]);
                    float y = mix(g.pos[p + from[c] * 3 + 1], g.pos[p + to[c] * 3 + 1], f[c]);
                    float z = mix(g.pos[p + from[c] * 3 + 2], g.pos[p + to[c] * 3 + 2], f[c]);
                    float s = Mth.clamp(y / CAPE_LEN, 0f, 1f) * CAPE_STEPS;
                    int i = Math.min(CAPE_STEPS - 1, (int) s);
                    float r = s - i, angle = mix(th[i], th[i + 1], r), depth = z - CAPE_Z;
                    float over = Math.min(0f, y) + Math.max(0f, y - CAPE_LEN);
                    pos[n * 12 + c * 3] = x;
                    pos[n * 12 + c * 3 + 1] = mix(cy[i], cy[i + 1], r) + over - depth * Mth.sin(angle);
                    pos[n * 12 + c * 3 + 2] = CAPE_Z + mix(cz[i], cz[i + 1], r) + depth * Mth.cos(angle);
                    uv[n * 8 + c * 2] = mix(g.uv[q * 8 + from[c] * 2], g.uv[q * 8 + to[c] * 2], f[c]);
                    uv[n * 8 + c * 2 + 1] = mix(g.uv[q * 8 + from[c] * 2 + 1], g.uv[q * 8 + to[c] * 2 + 1], f[c]);
                }
                // Sample the actual height of this face, including unsplit top/bottom faces.
                float midY = 0f;
                for (int c = 0; c < 4; c++) {
                    midY += mix(g.pos[p + from[c] * 3 + 1], g.pos[p + to[c] * 3 + 1], f[c]) * 0.25f;
                }
                float sample = Mth.clamp(midY / CAPE_LEN, 0f, 1f) * CAPE_STEPS;
                int idx = Math.min(CAPE_STEPS - 1, (int) sample);
                float angle = mix(th[idx], th[idx + 1], sample - idx);
                float ny = g.nrm[q * 3 + 1], nz = g.nrm[q * 3 + 2];
                nrm[n * 3] = g.nrm[q * 3];
                nrm[n * 3 + 1] = ny * Mth.cos(angle) - nz * Mth.sin(angle);
                nrm[n * 3 + 2] = ny * Mth.sin(angle) + nz * Mth.cos(angle);
                n++;
            }
        }
        return new Mesh(pos, uv, nrm, n);
    }

    private static boolean lite() {
        return dev.nebula.client.config.NebulaConfig.get().perfCosmeticLite;
    }

    private static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
