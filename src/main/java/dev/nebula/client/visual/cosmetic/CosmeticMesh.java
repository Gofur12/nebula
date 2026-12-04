package dev.nebula.client.visual.cosmetic;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Immutable, render-ready mesh baked once from compiled Bedrock geometry.
 *
 * <h3>Coordinate conversion</h3>
 * A Bedrock point {@code (bx, by, bz)} (pixels, Y up, feet at the origin) is stored here as
 * {@code (bx, -by, bz)} in Minecraft model space (pixels, Y down). X and Z keep their sign:
 * Bedrock's {@code leftArm} (x = +5) and Minecraft's {@code leftArm} (x = +5) are the same
 * side, and both models face -Z. Because Y is the only flipped axis, rotation angles about
 * X and Z are negated (conjugation by the Y flip) and rotation about Y is unchanged. The
 * Euler composition order is Z * Y * X (X applied first), identical to Minecraft's
 * {@code ModelPart} rotation and Bedrock's bone rotation.
 *
 * <h3>Cube construction</h3>
 * Cubes are built exactly like {@code ModelPart.Cube}: the eight corners, the six polygons
 * with their vertex order, and the box-UV net ({@code west | north | east | south} on the
 * lower row, {@code top | bottom} above) match vanilla so the same skin-style atlas wraps
 * identically. Per-face UV rectangles use the same corner convention.
 *
 * <p>All positions are in model pixels; the renderer divides by 16. The class has no
 * Minecraft or JOML dependency so it can be verified outside the game.</p>
 */
public final class CosmeticMesh {
    public static final CosmeticMesh EMPTY =
            new CosmeticMesh(0, new float[0], new float[0], new float[0],
                    new float[]{0, 0, 0}, new float[]{0, 0, 0});

    /** Four vertices per quad, 3 floats each (model pixels). */
    public final float[] positions;
    /** Four vertices per quad, 2 floats each (normalised 0..1). */
    public final float[] uvs;
    /** One unit normal per quad, 3 floats each. */
    public final float[] normals;
    public final int quadCount;
    private final float[] boundsMin;
    private final float[] boundsMax;

    private CosmeticMesh(int quadCount, float[] positions, float[] uvs, float[] normals,
                         float[] boundsMin, float[] boundsMax) {
        this.quadCount = quadCount;
        this.positions = positions;
        this.uvs = uvs;
        this.normals = normals;
        this.boundsMin = boundsMin;
        this.boundsMax = boundsMax;
    }

    public boolean isEmpty() { return quadCount == 0; }
    public float[] boundsMin() { return boundsMin.clone(); }
    public float[] boundsMax() { return boundsMax.clone(); }

    /** Centre of the bounding box in model pixels; the pivot for user rotation and scale. */
    public float[] center() {
        return new float[]{(boundsMin[0] + boundsMax[0]) * 0.5f,
                (boundsMin[1] + boundsMax[1]) * 0.5f,
                (boundsMin[2] + boundsMax[2]) * 0.5f};
    }

    // ------------------------------------------------------------------ baking

    public static CosmeticMesh bake(List<CosmeticGeometryCompiler.Geometry> geometries) {
        Builder builder = new Builder();
        for (CosmeticGeometryCompiler.Geometry geometry : geometries) bakeGeometry(geometry, builder);
        return builder.build();
    }

    private static void bakeGeometry(CosmeticGeometryCompiler.Geometry geometry, Builder out) {
        Map<String, CosmeticGeometryCompiler.Bone> byName = new HashMap<>();
        for (CosmeticGeometryCompiler.Bone bone : geometry.bones()) byName.putIfAbsent(bone.name(), bone);
        Map<String, Affine> world = new HashMap<>();

        for (CosmeticGeometryCompiler.Bone bone : geometry.bones()) {
            if (bone.neverRender() || bone.cubes().isEmpty()) continue;
            Affine boneWorld = boneWorld(bone, byName, world, new HashSet<>());
            for (CosmeticGeometryCompiler.Cube cube : bone.cubes()) {
                CosmeticGeometryCompiler.Vec3 pivot = cube.pivot();
                CosmeticGeometryCompiler.Vec3 rotation = cube.rotation();
                Affine cubeLocal = Affine.aboutPivot(pivot.x(), -pivot.y(), pivot.z(),
                        rotation.x(), rotation.y(), rotation.z());
                bakeCube(boneWorld.then(cubeLocal), geometry, cube, out);
            }
        }
    }

    private static Affine boneWorld(CosmeticGeometryCompiler.Bone bone,
                                    Map<String, CosmeticGeometryCompiler.Bone> byName,
                                    Map<String, Affine> cache, Set<String> visiting) {
        Affine cached = cache.get(bone.name());
        if (cached != null) return cached;
        Affine parent = Affine.IDENTITY;
        if (!bone.parent().isBlank() && visiting.add(bone.name())) {
            CosmeticGeometryCompiler.Bone parentBone = byName.get(bone.parent());
            if (parentBone != null && parentBone != bone) {
                parent = boneWorld(parentBone, byName, cache, visiting);
            }
            visiting.remove(bone.name());
        }
        CosmeticGeometryCompiler.Vec3 pivot = bone.pivot();
        CosmeticGeometryCompiler.Vec3 rotation = bone.rotation();
        Affine result = parent.then(Affine.aboutPivot(pivot.x(), -pivot.y(), pivot.z(),
                rotation.x(), rotation.y(), rotation.z()));
        cache.put(bone.name(), result);
        return result;
    }

    // Vertex indices follow ModelPart.Cube: v1..v8 -> 0..7.
    private static final int[][] FACE_VERTICES = {
            {5, 4, 0, 1},   // model -Y  (Bedrock "up")
            {2, 3, 7, 6},   // model +Y  (Bedrock "down")
            {0, 4, 7, 3},   // -X
            {1, 0, 3, 2},   // -Z (front)
            {5, 1, 2, 6},   // +X
            {4, 5, 6, 7}    // +Z (back)
    };
    private static final float[][] FACE_NORMALS = {
            {0, -1, 0}, {0, 1, 0}, {-1, 0, 0}, {0, 0, -1}, {1, 0, 0}, {0, 0, 1}
    };
    private static final String[] FACE_NAMES = {"up", "down", "west", "north", "east", "south"};

    private static void bakeCube(Affine transform, CosmeticGeometryCompiler.Geometry geometry,
                                 CosmeticGeometryCompiler.Cube cube, Builder out) {
        CosmeticGeometryCompiler.Vec3 origin = cube.origin();
        CosmeticGeometryCompiler.Vec3 size = cube.size();
        float inflate = cube.inflate();

        float x0 = origin.x() - inflate;
        float x1 = origin.x() + size.x() + inflate;
        float yMin = -(origin.y() + size.y()) - inflate;
        float yMax = -origin.y() + inflate;
        float z0 = origin.z() - inflate;
        float z1 = origin.z() + size.z() + inflate;
        if (cube.mirror()) { float swap = x0; x0 = x1; x1 = swap; }

        float[][] corners = {
                {x0, yMin, z0}, {x1, yMin, z0}, {x1, yMax, z0}, {x0, yMax, z0},
                {x0, yMin, z1}, {x1, yMin, z1}, {x1, yMax, z1}, {x0, yMax, z1}
        };

        float texW = geometry.textureWidth();
        float texH = geometry.textureHeight();

        for (int face = 0; face < 6; face++) {
            float[] rect = faceRect(face, cube, size);
            if (rect == null) continue;
            float u0 = rect[0], v0 = rect[1], u1 = rect[2], v1 = rect[3];

            // ModelPart.Polygon: vertex[0] <- (u1,v0), [1] <- (u0,v0), [2] <- (u0,v1), [3] <- (u1,v1)
            float[][] uv = {{u1, v0}, {u0, v0}, {u0, v1}, {u1, v1}};
            int[] indices = FACE_VERTICES[face];
            float[][] quad = new float[4][];
            for (int i = 0; i < 4; i++) quad[i] = corners[indices[i]];

            float[] normal = FACE_NORMALS[face].clone();
            if (cube.mirror()) {
                // Polygon(mirror): reverse the vertex order and flip the normal's X.
                float[][] reversedQuad = {quad[3], quad[2], quad[1], quad[0]};
                float[][] reversedUv = {uv[3], uv[2], uv[1], uv[0]};
                quad = reversedQuad;
                uv = reversedUv;
                normal[0] = -normal[0];
            }
            out.addQuad(transform, quad, uv, normal, texW, texH);
        }
    }

    /** Returns {u0, v0, u1, v1} in pixels for a face, or null when the face has no UV. */
    private static float[] faceRect(int face, CosmeticGeometryCompiler.Cube cube,
                                    CosmeticGeometryCompiler.Vec3 size) {
        CosmeticGeometryCompiler.FaceUv perFace = cube.faceUvs().get(FACE_NAMES[face]);
        if (perFace != null) {
            return new float[]{perFace.u(), perFace.v(),
                    perFace.u() + perFace.width(), perFace.v() + perFace.height()};
        }
        CosmeticGeometryCompiler.Uv base = cube.uv();
        if (base == null) return null;
        float w = size.x(), h = size.y(), d = size.z();
        float u = base.u(), v = base.v();
        float uD = u + d, uDW = u + d + w, uDWW = u + d + w + w;
        float uDWD = u + d + w + d, uAll = u + d + w + d + w;
        float vD = v + d, vDH = v + d + h;
        return switch (face) {
            case 0 -> new float[]{uD, v, uDW, vD};         // top of the net
            case 1 -> new float[]{uDW, vD, uDWW, v};       // bottom of the net (flipped like vanilla)
            case 2 -> new float[]{u, vD, uD, vDH};         // -X
            case 3 -> new float[]{uD, vD, uDW, vDH};       // front
            case 4 -> new float[]{uDW, vD, uDWD, vDH};     // +X
            case 5 -> new float[]{uDWD, vD, uAll, vDH};    // back
            default -> null;
        };
    }

    // ------------------------------------------------------------------ builder

    private static final class Builder {
        private float[] positions = new float[12 * 64];
        private float[] uvs = new float[8 * 64];
        private float[] normals = new float[3 * 64];
        private int quads;
        private final float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
        private final float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

        void addQuad(Affine transform, float[][] quad, float[][] uv, float[] normal,
                     float texW, float texH) {
            if (quads * 12 + 12 > positions.length) {
                positions = java.util.Arrays.copyOf(positions, positions.length * 2);
                uvs = java.util.Arrays.copyOf(uvs, uvs.length * 2);
                normals = java.util.Arrays.copyOf(normals, normals.length * 2);
            }
            float[] p = new float[3];
            for (int i = 0; i < 4; i++) {
                transform.point(quad[i], p);
                int base = quads * 12 + i * 3;
                positions[base] = p[0];
                positions[base + 1] = p[1];
                positions[base + 2] = p[2];
                for (int axis = 0; axis < 3; axis++) {
                    min[axis] = Math.min(min[axis], p[axis]);
                    max[axis] = Math.max(max[axis], p[axis]);
                }
                int uvBase = quads * 8 + i * 2;
                uvs[uvBase] = uv[i][0] / texW;
                uvs[uvBase + 1] = uv[i][1] / texH;
            }
            float[] n = new float[3];
            transform.direction(normal, n);
            float length = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
            if (length > 1.0e-6f) { n[0] /= length; n[1] /= length; n[2] /= length; }
            System.arraycopy(n, 0, normals, quads * 3, 3);
            quads++;
        }

        CosmeticMesh build() {
            if (quads == 0) return EMPTY;
            return new CosmeticMesh(quads,
                    java.util.Arrays.copyOf(positions, quads * 12),
                    java.util.Arrays.copyOf(uvs, quads * 8),
                    java.util.Arrays.copyOf(normals, quads * 3),
                    min.clone(), max.clone());
        }
    }

    // ------------------------------------------------------------------ math

    /** Row-major 3x3 linear part plus translation. */
    static final class Affine {
        static final Affine IDENTITY = new Affine(new float[]{1, 0, 0, 0, 1, 0, 0, 0, 1}, new float[3]);
        final float[] m;
        final float[] t;

        Affine(float[] m, float[] t) { this.m = m; this.t = t; }

        /** Rotation about a pivot, angles given in Bedrock degrees (Y-up convention). */
        static Affine aboutPivot(float px, float py, float pz, float rxDeg, float ryDeg, float rzDeg) {
            // Conjugating by the Y flip negates the X and Z angles.
            float[] r = rotationZYX((float) Math.toRadians(-rxDeg),
                    (float) Math.toRadians(ryDeg), (float) Math.toRadians(-rzDeg));
            float[] pivot = {px, py, pz};
            float[] rotatedPivot = mulVec(r, pivot);
            return new Affine(r, new float[]{px - rotatedPivot[0], py - rotatedPivot[1], pz - rotatedPivot[2]});
        }

        /** this applied after {@code inner}: result(p) = this(inner(p)). */
        Affine then(Affine inner) {
            float[] rm = mulMat(m, inner.m);
            float[] moved = mulVec(m, inner.t);
            return new Affine(rm, new float[]{moved[0] + t[0], moved[1] + t[1], moved[2] + t[2]});
        }

        void point(float[] in, float[] out) {
            float[] r = mulVec(m, in);
            out[0] = r[0] + t[0];
            out[1] = r[1] + t[1];
            out[2] = r[2] + t[2];
        }

        void direction(float[] in, float[] out) {
            float[] r = mulVec(m, in);
            out[0] = r[0];
            out[1] = r[1];
            out[2] = r[2];
        }
    }

    /** Rz * Ry * Rx: X is applied first, then Y, then Z. */
    static float[] rotationZYX(float x, float y, float z) {
        float cx = (float) Math.cos(x), sx = (float) Math.sin(x);
        float cy = (float) Math.cos(y), sy = (float) Math.sin(y);
        float cz = (float) Math.cos(z), sz = (float) Math.sin(z);
        float[] rx = {1, 0, 0, 0, cx, -sx, 0, sx, cx};
        float[] ry = {cy, 0, sy, 0, 1, 0, -sy, 0, cy};
        float[] rz = {cz, -sz, 0, sz, cz, 0, 0, 0, 1};
        return mulMat(rz, mulMat(ry, rx));
    }

    static float[] mulMat(float[] a, float[] b) {
        float[] r = new float[9];
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                r[row * 3 + col] = a[row * 3] * b[col] + a[row * 3 + 1] * b[3 + col] + a[row * 3 + 2] * b[6 + col];
            }
        }
        return r;
    }

    static float[] mulVec(float[] a, float[] v) {
        return new float[]{
                a[0] * v[0] + a[1] * v[1] + a[2] * v[2],
                a[3] * v[0] + a[4] * v[1] + a[5] * v[2],
                a[6] * v[0] + a[7] * v[1] + a[8] * v[2]};
    }
}
