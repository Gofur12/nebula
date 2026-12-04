package dev.nebula.client.visual.cosmetic;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.List;

/**
 * Offline checks for the Bedrock -> Minecraft conversion. No Minecraft classes are needed.
 * Run with scripts/verify/run_cosmetic_checks.sh (needs a gson jar on GSON_JAR).
 *
 * The expected values are taken from the vanilla player model: PlayerModel part pivots,
 * ModelPart.Cube vertex layout and the skin atlas (right | front | left | back net).
 */
public final class CosmeticMeshCheck {
    private static int failures;
    private static int checks;

    public static void main(String[] args) {
        headMatchesVanillaBox();
        headUvFollowsSkinAtlas();
        armsAndLegsMatchVanillaBoxes();
        rotationOrderIsZYX();
        normalsPointOutward();
        compilerParsesMirrorAndFaceUv();
        transformClamps();
        System.out.println(checks + " checks, " + failures + " failure(s)");
        if (failures > 0) System.exit(1);
    }

    // ---------------------------------------------------------------- helpers

    private static CosmeticGeometryCompiler.Geometry geometry(int tex, CosmeticGeometryCompiler.Bone... bones) {
        return new CosmeticGeometryCompiler.Geometry("geometry.test", tex, tex, List.of(bones));
    }

    private static CosmeticGeometryCompiler.Vec3 v(float x, float y, float z) {
        return new CosmeticGeometryCompiler.Vec3(x, y, z);
    }

    private static CosmeticGeometryCompiler.Cube cube(float[] origin, float[] size, float u, float v, boolean mirror) {
        return new CosmeticGeometryCompiler.Cube(v(origin[0], origin[1], origin[2]), v(size[0], size[1], size[2]),
                v(0, 0, 0), v(0, 0, 0), new CosmeticGeometryCompiler.Uv(u, v), java.util.Map.of(), 0, mirror);
    }

    private static CosmeticGeometryCompiler.Bone bone(String name, float[] pivot, CosmeticGeometryCompiler.Cube... cubes) {
        return new CosmeticGeometryCompiler.Bone(name, "", v(pivot[0], pivot[1], pivot[2]), v(0, 0, 0),
                List.of(cubes), false, false);
    }

    private static void near(String label, float actual, float expected) {
        checks++;
        if (Math.abs(actual - expected) > 1.0e-3f) {
            failures++;
            System.out.println("FAIL " + label + ": expected " + expected + " got " + actual);
        }
    }

    private static void ok(String label, boolean condition) {
        checks++;
        if (!condition) { failures++; System.out.println("FAIL " + label); }
    }

    /** Bounds relative to a vanilla part pivot after applying the attachment offset. */
    private static float[][] boundsAtSlot(CosmeticMesh mesh, CosmeticLoadoutManager.Slot slot) {
        float[] offset = CosmeticAttachment.originOffset(slot);
        float[] min = mesh.boundsMin(), max = mesh.boundsMax();
        for (int i = 0; i < 3; i++) { min[i] += offset[i]; max[i] += offset[i]; }
        return new float[][]{min, max};
    }

    private static int quadWithNormal(CosmeticMesh mesh, float nx, float ny, float nz) {
        for (int q = 0; q < mesh.quadCount; q++) {
            if (Math.abs(mesh.normals[q * 3] - nx) < 1e-4 && Math.abs(mesh.normals[q * 3 + 1] - ny) < 1e-4
                    && Math.abs(mesh.normals[q * 3 + 2] - nz) < 1e-4) return q;
        }
        return -1;
    }

    private static float[] vertex(CosmeticMesh mesh, int quad, int i) {
        int b = quad * 12 + i * 3;
        return new float[]{mesh.positions[b], mesh.positions[b + 1], mesh.positions[b + 2]};
    }

    private static float[] uv(CosmeticMesh mesh, int quad, int i, int tex) {
        return new float[]{mesh.uvs[quad * 8 + i * 2] * tex, mesh.uvs[quad * 8 + i * 2 + 1] * tex};
    }

    /** UV (in pixels) of the vertex of a quad closest to a model-space corner. */
    private static float[] uvAt(CosmeticMesh mesh, int quad, float x, float y, float z, int tex) {
        int best = 0; float bestDistance = Float.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            float[] p = vertex(mesh, quad, i);
            float d = (p[0] - x) * (p[0] - x) + (p[1] - y) * (p[1] - y) + (p[2] - z) * (p[2] - z);
            if (d < bestDistance) { bestDistance = d; best = i; }
        }
        return uv(mesh, quad, best, tex);
    }

    // ---------------------------------------------------------------- checks

    /** Bedrock head: pivot [0,24,0], origin [-4,24,-4], size 8 == vanilla addBox(-4,-8,-4,8,8,8). */
    private static void headMatchesVanillaBox() {
        CosmeticMesh mesh = CosmeticMesh.bake(List.of(geometry(64,
                bone("head", new float[]{0, 24, 0}, cube(new float[]{-4, 24, -4}, new float[]{8, 8, 8}, 0, 0, false)))));
        float[][] b = boundsAtSlot(mesh, CosmeticLoadoutManager.Slot.HEAD);
        near("head min x", b[0][0], -4); near("head max x", b[1][0], 4);
        near("head min y", b[0][1], -8); near("head max y", b[1][1], 0);
        near("head min z", b[0][2], -4); near("head max z", b[1][2], 4);
        ok("head has six faces", mesh.quadCount == 6);
    }

    /** Skin atlas: right side x0-8, front 8-16, left 16-24, back 24-32; top 8-16 in the first row. */
    private static void headUvFollowsSkinAtlas() {
        CosmeticMesh mesh = CosmeticMesh.bake(List.of(geometry(64,
                bone("head", new float[]{0, 24, 0}, cube(new float[]{-4, 24, -4}, new float[]{8, 8, 8}, 0, 0, false)))));
        // Model space (before offset): x -4..4, y -32..-24 (top is -32), z -4..4 (front is -4).
        int front = quadWithNormal(mesh, 0, 0, -1);
        float[] topLeft = uvAt(mesh, front, -4, -32, -4, 64);
        float[] bottomRight = uvAt(mesh, front, 4, -24, -4, 64);
        near("front top-left u", topLeft[0], 8); near("front top-left v", topLeft[1], 8);
        near("front bottom-right u", bottomRight[0], 16); near("front bottom-right v", bottomRight[1], 16);

        int right = quadWithNormal(mesh, -1, 0, 0); // character's right = model -X
        float[] rightFront = uvAt(mesh, right, -4, -32, -4, 64);
        float[] rightBack = uvAt(mesh, right, -4, -32, 4, 64);
        near("right side front edge u", rightFront[0], 8);
        near("right side back edge u", rightBack[0], 0);
        near("right side top v", rightFront[1], 8);

        int left = quadWithNormal(mesh, 1, 0, 0);
        float[] leftFront = uvAt(mesh, left, 4, -32, -4, 64);
        float[] leftBack = uvAt(mesh, left, 4, -32, 4, 64);
        near("left side front edge u", leftFront[0], 16);
        near("left side back edge u", leftBack[0], 24);

        int back = quadWithNormal(mesh, 0, 0, 1);
        float[] backLeft = uvAt(mesh, back, 4, -32, 4, 64);   // character's left seen from behind
        float[] backRight = uvAt(mesh, back, -4, -32, 4, 64);
        near("back left edge u", backLeft[0], 24);
        near("back right edge u", backRight[0], 32);

        int top = quadWithNormal(mesh, 0, -1, 0);             // model -Y is world up
        float[] topFront = uvAt(mesh, top, -4, -32, -4, 64);
        float[] topBack = uvAt(mesh, top, -4, -32, 4, 64);
        near("top front edge v", topFront[1], 8);
        near("top back edge v", topBack[1], 0);
        near("top left-edge u", topFront[0], 8);

        int bottom = quadWithNormal(mesh, 0, 1, 0);
        float[] bottomFront = uvAt(mesh, bottom, -4, -24, -4, 64);
        float[] bottomBack = uvAt(mesh, bottom, -4, -24, 4, 64);
        near("bottom front edge v", bottomFront[1], 8);
        near("bottom back edge v", bottomBack[1], 0);
        near("bottom u start", bottomFront[0], 16);
    }

    private static void armsAndLegsMatchVanillaBoxes() {
        // Left arm: Bedrock origin [4,12,-2] size [4,12,4] pivot [5,22,0] == addBox(-1,-2,-2,4,12,4) at (5,2,0).
        CosmeticMesh arm = CosmeticMesh.bake(List.of(geometry(64,
                bone("leftArm", new float[]{5, 22, 0}, cube(new float[]{4, 12, -2}, new float[]{4, 12, 4}, 32, 48, false)))));
        float[][] a = boundsAtSlot(arm, CosmeticLoadoutManager.Slot.LEFT_HAND);
        near("arm min x", a[0][0], -1); near("arm max x", a[1][0], 3);
        near("arm min y", a[0][1], -2); near("arm max y", a[1][1], 10);
        near("arm min z", a[0][2], -2); near("arm max z", a[1][2], 2);

        // Right arm mirrors it.
        CosmeticMesh rightArm = CosmeticMesh.bake(List.of(geometry(64,
                bone("rightArm", new float[]{-5, 22, 0}, cube(new float[]{-8, 12, -2}, new float[]{4, 12, 4}, 40, 16, false)))));
        float[][] ra = boundsAtSlot(rightArm, CosmeticLoadoutManager.Slot.RIGHT_HAND);
        near("right arm min x", ra[0][0], -3); near("right arm max x", ra[1][0], 1);

        // Left leg: Bedrock origin [-0.1,0,-2] size [4,12,4] pivot [1.9,12,0] == addBox(-2,0,-2,4,12,4) at (1.9,12,0).
        CosmeticMesh leg = CosmeticMesh.bake(List.of(geometry(64,
                bone("leftLeg", new float[]{1.9f, 12, 0}, cube(new float[]{-0.1f, 0, -2}, new float[]{4, 12, 4}, 16, 48, false)))));
        float[][] l = boundsAtSlot(leg, CosmeticLoadoutManager.Slot.LEFT_LEG);
        near("leg min x", l[0][0], -2); near("leg max x", l[1][0], 2);
        near("leg min y", l[0][1], 0); near("leg max y", l[1][1], 12);

        // Body: origin [-4,12,-2] size [8,12,4] == addBox(-4,0,-2,8,12,4).
        CosmeticMesh body = CosmeticMesh.bake(List.of(geometry(64,
                bone("body", new float[]{0, 24, 0}, cube(new float[]{-4, 12, -2}, new float[]{8, 12, 4}, 16, 16, false)))));
        float[][] bd = boundsAtSlot(body, CosmeticLoadoutManager.Slot.BODY);
        near("body min y", bd[0][1], 0); near("body max y", bd[1][1], 12);
    }

    /** Rz * Ry * Rx: with Bedrock rotation [90, 0, 90], model-space (0,1,0) must end at (0,0,-1). */
    private static void rotationOrderIsZYX() {
        CosmeticMesh.Affine affine = CosmeticMesh.Affine.aboutPivot(0, 0, 0, 90, 0, 90);
        float[] out = new float[3];
        affine.point(new float[]{0, 1, 0}, out);
        near("zyx x", out[0], 0); near("zyx y", out[1], 0); near("zyx z", out[2], -1);
        // Pivot stays fixed.
        CosmeticMesh.Affine about = CosmeticMesh.Affine.aboutPivot(3, -5, 2, 40, 70, 20);
        about.point(new float[]{3, -5, 2}, out);
        near("pivot x", out[0], 3); near("pivot y", out[1], -5); near("pivot z", out[2], 2);
    }

    private static void normalsPointOutward() {
        for (boolean mirror : new boolean[]{false, true}) {
            CosmeticMesh mesh = CosmeticMesh.bake(List.of(geometry(64,
                    bone("b", new float[]{0, 0, 0}, cube(new float[]{-2, 3, -1}, new float[]{4, 6, 2}, 10, 10, mirror)))));
            float[] c = mesh.center();
            boolean allOutward = true;
            for (int q = 0; q < mesh.quadCount; q++) {
                float cx = 0, cy = 0, cz = 0;
                for (int i = 0; i < 4; i++) { float[] p = vertex(mesh, q, i); cx += p[0] / 4; cy += p[1] / 4; cz += p[2] / 4; }
                float dot = mesh.normals[q * 3] * (cx - c[0]) + mesh.normals[q * 3 + 1] * (cy - c[1])
                        + mesh.normals[q * 3 + 2] * (cz - c[2]);
                if (dot <= 0) allOutward = false;
            }
            ok("normals outward (mirror=" + mirror + ")", allOutward);
        }
    }

    private static void compilerParsesMirrorAndFaceUv() {
        String json = "{\"model\":{\"minecraft:geometry\":[{\"description\":{\"identifier\":\"geometry.t\","
                + "\"texture_width\":32,\"texture_height\":32},\"bones\":[{\"name\":\"a\",\"pivot\":[0,0,0],"
                + "\"mirror\":true,\"cubes\":[{\"origin\":[0,0,0],\"size\":[2,2,2],\"uv\":{\"north\":{\"uv\":[4,4],"
                + "\"uv_size\":[2,2]}}}]}]}]}}";
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        List<CosmeticGeometryCompiler.Geometry> compiled = CosmeticGeometryCompiler.compile(root);
        ok("compiler found one geometry", compiled.size() == 1);
        CosmeticGeometryCompiler.Cube parsed = compiled.get(0).bones().get(0).cubes().get(0);
        ok("bone mirror inherited by cube", parsed.mirror());
        ok("per-face uv parsed", parsed.faceUvs().containsKey("north"));
        CosmeticMesh mesh = CosmeticMesh.bake(compiled);
        ok("only faces with uv are baked", mesh.quadCount == 1);
    }

    private static void transformClamps() {
        CosmeticTransform wild = new CosmeticTransform(999, -999, 0, 725, -190, 0,
                0.0f, 100.0f, Float.NaN, 1);
        near("pos clamped", wild.posX(), CosmeticTransform.MAX_POSITION);
        near("pos clamped negative", wild.posY(), -CosmeticTransform.MAX_POSITION);
        near("rot wrapped", wild.rotX(), 5);
        near("rot wrapped negative", wild.rotY(), 170);
        near("scale min", wild.scaleX(), CosmeticTransform.MIN_SCALE);
        near("scale max", wild.scaleY(), CosmeticTransform.MAX_SCALE);
        ok("nan scale stays finite", Float.isFinite(wild.scaleZ()));
        CosmeticTransform t = CosmeticTransform.IDENTITY.withAxisScale(2, 1, 0.5f).withUniform(1.5f);
        near("effective x", t.effectiveScaleX(), 3.0f);
        near("effective z", t.effectiveScaleZ(), 0.75f);
        ok("identity default", CosmeticTransform.fromDefinition(new JsonObject()).isIdentity());
        JsonObject json = t.toJson();
        ok("json round trip", CosmeticTransform.fromJson(json).equals(t));
    }
}
