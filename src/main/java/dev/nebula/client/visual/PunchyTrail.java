package dev.nebula.client.visual;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.Deque;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Jejak yang mengikuti pedang Punchy. API diakses lewat reflection, jadi build tidak butuh jar Punchy. */
final class PunchyTrail {
    /** Titik disimpan di ruang kamera, jadi putaran mouse tidak ikut dianggap tebasan. */
    record Sample(Vector3f base, Vector3f tip, long time, boolean moving) {}

    static final long LIFE = 180_000_000L; // 0,18 detik
    // Posisi pangkal dan ujung bilah terhadap item. Setel di sini kalau jejaknya meleset.
    private static final float[] BASE = {0f, 0.15f, 0f};
    private static final float[] TIP = {0f, 0.75f, -0.1f};
    private static final float MIN_SPEED = 1.5f; // blok per detik

    static final Deque<Sample> samples = new ArrayDeque<>();

    private static Method handOwner, state, clipOf, leftHanded, reason, handPoint;

    /** false kalau versi Punchy tidak punya API ini; efek lalu memakai busur vanilla. */
    static boolean register() {
        try {
            Class<?> api = Class.forName("punchy.api.PunchyApi");
            Class<?> stateType = Class.forName("punchy.api.PunchyApi$State");
            Class<?> listener = Class.forName("punchy.api.PunchyApi$FrameListener");
            handOwner = api.getMethod("handOwner", boolean.class);
            state = api.getMethod("state");
            handPoint = api.getMethod("handPointInWorld", boolean.class, boolean.class,
                    float.class, float.class, float.class, double[].class);
            clipOf = stateType.getMethod("clip", String.class);
            leftHanded = stateType.getMethod("leftHanded");
            reason = Class.forName("punchy.api.PunchyApi$Clip").getMethod("reason");
            Object proxy = Proxy.newProxyInstance(listener.getClassLoader(), new Class<?>[] {listener},
                    (self, method, args) -> switch (method.getName()) {
                        case "equals" -> self == args[0];
                        case "hashCode" -> System.identityHashCode(self);
                        case "toString" -> "NebulaPunchyTrail";
                        default -> {
                            sample();
                            yield null;
                        }
                    });
            api.getMethod("onFrame", String.class, String.class, listener).invoke(null, "nebulaclient", "end", proxy);
            return true;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    static boolean drawsHand() {
        try {
            return "punchy".equals(handOwner.invoke(null, true));
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private static void sample() {
        long now = System.nanoTime();
        while (!samples.isEmpty() && now - samples.peekFirst().time > LIFE) samples.pollFirst();

        try {
            Object current = state.invoke(null);
            Object clip = clipOf.invoke(current, "action");
            if (clip == null || !"attack".equals(reason.invoke(clip))) return;

            boolean left = (boolean) leftHanded.invoke(current);
            Vector3f base = point(left, BASE);
            Vector3f tip = point(left, TIP);
            if (base == null || tip == null) return;

            Sample last = samples.peekLast();
            boolean moving = last != null && now > last.time
                    && tip.distance(last.tip) / ((now - last.time) / 1e9f) > MIN_SPEED;
            samples.addLast(new Sample(base, tip, now, moving));
        } catch (ReflectiveOperationException e) {
            samples.clear();
        }
    }

    private static Vector3f point(boolean leftArm, float[] p) throws ReflectiveOperationException {
        double[] out = new double[3];
        if (!(boolean) handPoint.invoke(null, leftArm, true, p[0], p[1], p[2], out)) return null;
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 c = camera.position();
        Vector3f local = new Vector3f((float) (out[0] - c.x), (float) (out[1] - c.y), (float) (out[2] - c.z));
        return new Quaternionf(camera.rotation()).conjugate().transform(local);
    }

    static Vec3 toWorld(Vector3f local, Vec3 cam) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vector3f v = camera.rotation().transform(new Vector3f(local));
        return cam.add(v.x, v.y, v.z);
    }
}
