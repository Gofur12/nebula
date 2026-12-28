package dev.nebula.client.cosmetic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Parser + baker for Bedrock {@code minecraft:geometry} (format 1.12.0) models.
 *
 * <p>The bone tree, cube origins/sizes, {@code inflate}, bone/cube {@code pivot}, {@code rotation},
 * {@code mirror} and the UV mapping (box UV and per-face UV) are all kept. Everything is baked once
 * at load time into flat quad arrays in Java model-space pixels, so rendering a cosmetic is a plain
 * loop over precomputed vertices.
 *
 * <p>Coordinate conversion Bedrock to Java model space: {@code (x, y, z) -> (-x, -y, z)}. This is a
 * 180 degree rotation around Z (never a mirror), so the box-UV layout keeps matching the vanilla skin
 * layout (east face at {@code u}, north face = front at {@code u + depth}). Bone and cube rotation
 * angles keep their numeric value in Java space and use the same Z, Y, X application order as
 * Minecraft model parts (this matches the sitting pose of the Teddy models: legs rotated -87 degrees
 * about X point forward).
 */
public final class CosmeticGeometry {
    private static final int MAX_BONES = 512;
    private static final int MAX_CUBES = 4096;
    private static final int MAX_TEX = 4096;

    public final String identifier;
    public final int texW, texH;
    public final int boneCount, cubeCount, quadCount;
    /** 12 floats per quad (4 vertices xyz), model pixels, Java model space. */
    public final float[] pos;
    /** 8 floats per quad (4 vertices uv), normalised 0..1. */
    public final float[] uv;
    /** 3 floats per quad, unit normal. */
    public final float[] nrm;
    public final float[] min = new float[3];
    public final float[] max = new float[3];

    private CosmeticGeometry(String identifier, int texW, int texH, int bones, int cubes,
                             FloatBuf pos, FloatBuf uv, FloatBuf nrm) {
        this.identifier = identifier;
        this.texW = texW;
        this.texH = texH;
        this.boneCount = bones;
        this.cubeCount = cubes;
        this.pos = pos.toArray();
        this.uv = uv.toArray();
        this.nrm = nrm.toArray();
        this.quadCount = this.nrm.length / 3;
        float[] mn = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
        float[] mx = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        for (int i = 0; i < this.pos.length; i += 3) {
            for (int a = 0; a < 3; a++) {
                mn[a] = Math.min(mn[a], this.pos[i + a]);
                mx[a] = Math.max(mx[a], this.pos[i + a]);
            }
        }
        if (this.pos.length == 0) {
            mn = new float[3];
            mx = new float[3];
        }
        System.arraycopy(mn, 0, min, 0, 3);
        System.arraycopy(mx, 0, max, 0, 3);
    }

    // ------------------------------------------------------------------ parsing

    private static final class Bone {
        String name, parent;
        float[] pivot = new float[3];   // Java space
        float[] rot = new float[3];     // degrees
        boolean mirror;
        float inflate;
        JsonArray cubes;
        double[] world;
        boolean resolving;
    }

    private static final class FloatBuf {
        float[] a = new float[256];
        int n;

        void add(float v) {
            if (n == a.length) a = java.util.Arrays.copyOf(a, n * 2);
            a[n++] = v;
        }

        float[] toArray() {
            return java.util.Arrays.copyOf(a, n);
        }
    }

    /** @param model the object holding {@code format_version} and {@code minecraft:geometry}. */
    public static CosmeticGeometry parse(JsonObject model) {
        String format = str(model, "format_version", "");
        if (!format.startsWith("1.")) {
            throw new IllegalArgumentException("Unsupported format_version \"" + format + "\" (expected 1.12.0)");
        }
        JsonElement ge = model.get("minecraft:geometry");
        if (ge == null || !ge.isJsonArray() || ge.getAsJsonArray().size() == 0
                || !ge.getAsJsonArray().get(0).isJsonObject()) {
            throw new IllegalArgumentException("Missing minecraft:geometry array");
        }
        JsonObject geo = ge.getAsJsonArray().get(0).getAsJsonObject();
        JsonObject desc = geo.has("description") && geo.get("description").isJsonObject()
                ? geo.getAsJsonObject("description") : new JsonObject();
        String identifier = str(desc, "identifier", "geometry.unknown");
        int texW = (int) num(desc, "texture_width", 64);
        int texH = (int) num(desc, "texture_height", 64);
        if (texW < 1 || texH < 1 || texW > MAX_TEX || texH > MAX_TEX) {
            throw new IllegalArgumentException("Invalid texture size " + texW + "x" + texH);
        }
        if (!geo.has("bones") || !geo.get("bones").isJsonArray()) {
            throw new IllegalArgumentException("Geometry has no bones array");
        }
        JsonArray boneArray = geo.getAsJsonArray("bones");
        if (boneArray.size() == 0 || boneArray.size() > MAX_BONES) {
            throw new IllegalArgumentException("Bone count out of range: " + boneArray.size());
        }

        Map<String, Bone> bones = new HashMap<>();
        List<Bone> order = new ArrayList<>();
        int totalCubes = 0;
        for (JsonElement be : boneArray) {
            if (!be.isJsonObject()) throw new IllegalArgumentException("Bone entry is not an object");
            JsonObject bo = be.getAsJsonObject();
            Bone b = new Bone();
            b.name = str(bo, "name", "");
            if (b.name.isEmpty()) throw new IllegalArgumentException("Bone without a name");
            if (bones.containsKey(b.name)) throw new IllegalArgumentException("Duplicate bone " + b.name);
            b.parent = bo.has("parent") ? str(bo, "parent", null) : null;
            float[] p = vec3(bo, "pivot");
            b.pivot = new float[] {-p[0], -p[1], p[2]};
            b.rot = vec3(bo, "rotation");
            b.mirror = bool(bo, "mirror", false);
            b.inflate = (float) num(bo, "inflate", 0);
            b.cubes = bo.has("cubes") && bo.get("cubes").isJsonArray() ? bo.getAsJsonArray("cubes") : new JsonArray();
            totalCubes += b.cubes.size();
            if (totalCubes > MAX_CUBES) throw new IllegalArgumentException("Too many cubes (limit " + MAX_CUBES + ")");
            bones.put(b.name, b);
            order.add(b);
        }

        FloatBuf pos = new FloatBuf(), uv = new FloatBuf(), nrm = new FloatBuf();
        for (Bone b : order) {
            double[] world = world(b, bones, 0);
            for (JsonElement ce : b.cubes) {
                if (!ce.isJsonObject()) throw new IllegalArgumentException("Cube in bone " + b.name + " is not an object");
                bakeCube(ce.getAsJsonObject(), b, world, texW, texH, pos, uv, nrm);
            }
        }
        return new CosmeticGeometry(identifier, texW, texH, order.size(), totalCubes, pos, uv, nrm);
    }

    /** Pre-baked quads: pos in blocks (model space), uv 0..1, one normal per vertex. */
    public static CosmeticGeometry fromQuads(JsonObject model, int texW, int texH) {
        JsonArray quads = model.getAsJsonArray("quads");
        if (quads.size() == 0 || quads.size() > MAX_CUBES * 6) {
            throw new IllegalArgumentException("Quad count out of range: " + quads.size());
        }
        FloatBuf pos = new FloatBuf(), uv = new FloatBuf(), nrm = new FloatBuf();
        for (JsonElement qe : quads) {
            JsonArray q = qe.getAsJsonArray();
            if (q.size() != 4) throw new IllegalArgumentException("Quad needs 4 vertices");
            for (JsonElement ve : q) {
                JsonObject v = ve.getAsJsonObject();
                JsonArray p = v.getAsJsonArray("pos"), t = v.getAsJsonArray("uv");
                for (int a = 0; a < 3; a++) pos.add(p.get(a).getAsFloat() * 16f);
                for (int a = 0; a < 2; a++) uv.add(t.get(a).getAsFloat());
            }
            JsonArray n = q.get(0).getAsJsonObject().getAsJsonArray("normal");
            for (int a = 0; a < 3; a++) nrm.add(n.get(a).getAsFloat());
        }
        return new CosmeticGeometry("geometry.quads", texW, texH, 0, 0, pos, uv, nrm);
    }

    private static double[] world(Bone b, Map<String, Bone> bones, int depth) {
        if (b.world != null) return b.world;
        if (b.resolving || depth > 64) throw new IllegalArgumentException("Bone parent cycle at " + b.name);
        b.resolving = true;
        double[] local = hasRotation(b.rot) ? rotAbout(b.rot, b.pivot) : identity();
        if (b.parent == null || b.parent.isEmpty()) {
            b.world = local;
        } else {
            Bone p = bones.get(b.parent);
            if (p == null) throw new IllegalArgumentException("Bone " + b.name + " has unknown parent " + b.parent);
            b.world = mul(world(p, bones, depth + 1), local);
        }
        b.resolving = false;
        return b.world;
    }

    private static void bakeCube(JsonObject c, Bone bone, double[] boneWorld, int texW, int texH,
                                 FloatBuf pos, FloatBuf uv, FloatBuf nrm) {
        float[] o = vec3Required(c, "origin");
        float[] s = vec3Required(c, "size");
        float inflate = c.has("inflate") ? (float) num(c, "inflate", 0) : bone.inflate;
        boolean mirror = c.has("mirror") ? bool(c, "mirror", false) : bone.mirror;
        double[] m = boneWorld;
        float[] rot = vec3(c, "rotation");
        if (hasRotation(rot)) {
            float[] pv = vec3(c, "pivot");
            m = mul(boneWorld, rotAbout(rot, new float[] {-pv[0], -pv[1], pv[2]}));
        }

        // Bedrock (y up, x as authored) -> Java model space box.
        float x0 = -(o[0] + s[0]) - inflate, x1 = -o[0] + inflate;
        float y0 = -(o[1] + s[1]) - inflate, y1 = -o[1] + inflate;
        float z0 = o[2] - inflate, z1 = o[2] + s[2] + inflate;
        float w = x1 - x0, h = y1 - y0, d = z1 - z0;

        // UV rectangles (u0, v0, u1, v1) in texels per face. Indices follow Bedrock face names.
        float[][] rect = new float[6][];
        JsonElement ue = c.get("uv");
        if (ue != null && ue.isJsonObject()) {
            JsonObject faces = ue.getAsJsonObject();
            String[] names = {"north", "south", "east", "west", "up", "down"};
            for (int i = 0; i < 6; i++) {
                if (!faces.has(names[i]) || !faces.get(names[i]).isJsonObject()) continue;
                JsonObject f = faces.getAsJsonObject(names[i]);
                float[] uv2 = vec2(f, "uv");
                float[] sz = f.has("uv_size") ? vec2(f, "uv_size") : new float[] {0, 0};
                rect[i] = new float[] {uv2[0], uv2[1], uv2[0] + sz[0], uv2[1] + sz[1]};
            }
        } else if (ue != null && ue.isJsonArray() && ue.getAsJsonArray().size() >= 2) {
            float u = ue.getAsJsonArray().get(0).getAsFloat(), v = ue.getAsJsonArray().get(1).getAsFloat();
            float sx = s[0], sy = s[1], sz = s[2];
            rect[0] = new float[] {u + sz, v + sz, u + sz + sx, v + sz + sy};                 // north
            rect[1] = new float[] {u + 2 * sz + sx, v + sz, u + 2 * sz + 2 * sx, v + sz + sy}; // south
            rect[2] = new float[] {u, v + sz, u + sz, v + sz + sy};                            // east
            rect[3] = new float[] {u + sz + sx, v + sz, u + 2 * sz + sx, v + sz + sy};         // west
            rect[4] = new float[] {u + sz, v, u + sz + sx, v + sz};                            // up
            rect[5] = new float[] {u + sz + sx, v, u + sz + 2 * sx, v + sz};                   // down
        } else {
            throw new IllegalArgumentException("Cube has no usable uv");
        }
        if (mirror) {
            for (float[] r : rect) {
                if (r == null) continue;
                float t = r[0];
                r[0] = r[2];
                r[2] = t;
            }
            float[] t = rect[2];
            rect[2] = rect[3];
            rect[3] = t;
        }

        // face: origin, u-direction vector, v-direction vector, outward normal (Java space)
        // north (z0, front)
        face(m, rect[0], new float[] {x0, y0, z0}, new float[] {w, 0, 0}, new float[] {0, h, 0}, 0, 0, -1,
                w, h, texW, texH, pos, uv, nrm);
        // south (z1, back)
        face(m, rect[1], new float[] {x1, y0, z1}, new float[] {-w, 0, 0}, new float[] {0, h, 0}, 0, 0, 1,
                w, h, texW, texH, pos, uv, nrm);
        // east (x min in Java space = Bedrock +x)
        face(m, rect[2], new float[] {x0, y0, z1}, new float[] {0, 0, -d}, new float[] {0, h, 0}, -1, 0, 0,
                d, h, texW, texH, pos, uv, nrm);
        // west (x max in Java space)
        face(m, rect[3], new float[] {x1, y0, z0}, new float[] {0, 0, d}, new float[] {0, h, 0}, 1, 0, 0,
                d, h, texW, texH, pos, uv, nrm);
        // up (y min in Java space)
        face(m, rect[4], new float[] {x0, y0, z1}, new float[] {w, 0, 0}, new float[] {0, 0, -d}, 0, -1, 0,
                w, d, texW, texH, pos, uv, nrm);
        // down (y max in Java space)
        face(m, rect[5], new float[] {x0, y1, z0}, new float[] {w, 0, 0}, new float[] {0, 0, d}, 0, 1, 0,
                w, d, texW, texH, pos, uv, nrm);
    }

    private static void face(double[] m, float[] r, float[] o, float[] u, float[] v,
                             float nx, float ny, float nz, float extentA, float extentB,
                             int texW, int texH, FloatBuf pos, FloatBuf uv, FloatBuf nrm) {
        if (r == null || Math.abs(extentA) < 1e-6f || Math.abs(extentB) < 1e-6f) return; // degenerate face
        float[][] p = new float[4][3];
        for (int a = 0; a < 3; a++) {
            p[0][a] = o[a];
            p[1][a] = o[a] + u[a];
            p[2][a] = o[a] + u[a] + v[a];
            p[3][a] = o[a] + v[a];
        }
        float[][] t = {{r[0], r[1]}, {r[2], r[1]}, {r[2], r[3]}, {r[0], r[3]}};
        // make the winding counter-clockwise when seen from outside
        float cx = u[1] * v[2] - u[2] * v[1];
        float cy = u[2] * v[0] - u[0] * v[2];
        float cz = u[0] * v[1] - u[1] * v[0];
        int[] idx = cx * nx + cy * ny + cz * nz >= 0 ? new int[] {0, 1, 2, 3} : new int[] {0, 3, 2, 1};
        for (int k : idx) {
            double[] q = apply(m, p[k][0], p[k][1], p[k][2]);
            pos.add((float) q[0]);
            pos.add((float) q[1]);
            pos.add((float) q[2]);
            uv.add(t[k][0] / texW);
            uv.add(t[k][1] / texH);
        }
        double ox = m[0] * nx + m[1] * ny + m[2] * nz;
        double oy = m[4] * nx + m[5] * ny + m[6] * nz;
        double oz = m[8] * nx + m[9] * ny + m[10] * nz;
        double len = Math.sqrt(ox * ox + oy * oy + oz * oz);
        if (len < 1e-9) len = 1;
        nrm.add((float) (ox / len));
        nrm.add((float) (oy / len));
        nrm.add((float) (oz / len));
    }

    // ------------------------------------------------------------------ affine math (row-major 3x4)

    private static double[] identity() {
        return new double[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
    }

    private static boolean hasRotation(float[] r) {
        return r[0] != 0f || r[1] != 0f || r[2] != 0f;
    }

    /** Rotation M = Rz * Ry * Rx around a pivot: x' = M (x - p) + p. */
    private static double[] rotAbout(float[] deg, float[] p) {
        double ax = Math.toRadians(deg[0]), ay = Math.toRadians(deg[1]), az = Math.toRadians(deg[2]);
        double cx = Math.cos(ax), sx = Math.sin(ax), cy = Math.cos(ay), sy = Math.sin(ay);
        double cz = Math.cos(az), sz = Math.sin(az);
        double[] rx = {1, 0, 0, 0, cx, -sx, 0, sx, cx};
        double[] ry = {cy, 0, sy, 0, 1, 0, -sy, 0, cy};
        double[] rz = {cz, -sz, 0, sz, cz, 0, 0, 0, 1};
        double[] a = mul3(rz, ry), r = mul3(a, rx);
        double[] out = new double[12];
        for (int i = 0; i < 3; i++) {
            out[i * 4] = r[i * 3];
            out[i * 4 + 1] = r[i * 3 + 1];
            out[i * 4 + 2] = r[i * 3 + 2];
            out[i * 4 + 3] = p[i] - (r[i * 3] * p[0] + r[i * 3 + 1] * p[1] + r[i * 3 + 2] * p[2]);
        }
        return out;
    }

    private static double[] mul3(double[] a, double[] b) {
        double[] r = new double[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                r[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
            }
        }
        return r;
    }

    /** a o b: apply b first, then a. */
    private static double[] mul(double[] a, double[] b) {
        double[] r = new double[12];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                r[i * 4 + j] = a[i * 4] * b[j] + a[i * 4 + 1] * b[4 + j] + a[i * 4 + 2] * b[8 + j];
            }
            r[i * 4 + 3] = a[i * 4] * b[3] + a[i * 4 + 1] * b[7] + a[i * 4 + 2] * b[11] + a[i * 4 + 3];
        }
        return r;
    }

    private static double[] apply(double[] m, double x, double y, double z) {
        return new double[] {
                m[0] * x + m[1] * y + m[2] * z + m[3],
                m[4] * x + m[5] * y + m[6] * z + m[7],
                m[8] * x + m[9] * y + m[10] * z + m[11]};
    }

    // ------------------------------------------------------------------ json helpers

    private static String str(JsonObject o, String k, String d) {
        JsonElement e = o.get(k);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : d;
    }

    private static double num(JsonObject o, String k, double d) {
        JsonElement e = o.get(k);
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) return d;
        double v = e.getAsDouble();
        if (Double.isNaN(v) || Double.isInfinite(v)) throw new IllegalArgumentException("Non-finite number in \"" + k + "\"");
        return v;
    }

    private static boolean bool(JsonObject o, String k, boolean d) {
        JsonElement e = o.get(k);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean() ? e.getAsBoolean() : d;
    }

    private static float[] vecN(JsonObject o, String k, int n, boolean required) {
        JsonElement e = o.get(k);
        if (e == null) {
            if (required) throw new IllegalArgumentException("Missing \"" + k + "\"");
            return new float[n];
        }
        if (!e.isJsonArray() || e.getAsJsonArray().size() < n) {
            throw new IllegalArgumentException("\"" + k + "\" must be an array of " + n + " numbers");
        }
        float[] r = new float[n];
        for (int i = 0; i < n; i++) {
            JsonElement x = e.getAsJsonArray().get(i);
            if (!x.isJsonPrimitive() || !x.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException("\"" + k + "\" contains a non-number");
            }
            r[i] = x.getAsFloat();
            if (Float.isNaN(r[i]) || Float.isInfinite(r[i])) throw new IllegalArgumentException("Non-finite value in \"" + k + "\"");
        }
        return r;
    }

    private static float[] vec3(JsonObject o, String k) {
        return vecN(o, k, 3, false);
    }

    private static float[] vec3Required(JsonObject o, String k) {
        return vecN(o, k, 3, true);
    }

    private static float[] vec2(JsonObject o, String k) {
        return vecN(o, k, 2, true);
    }
}
