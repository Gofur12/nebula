package dev.nebula.client.journey;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.menu.SelectMenu;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

/**
 * Urutan masuk dunia/server: TRAVEL (kaca pecah, tersedot lubang hitam, terbang antar galaksi
 * selama dunia belum siap), ARRIVE (menukik ke planet), LAND (mendarat di dunia asli).
 */
public final class Journey {
    public enum Phase { IDLE, TRAVEL, ARRIVE, LAND }

    static final float TRAVEL_END = 10.6f, ARRIVE_END = 2.9f, LAND_END = 5.0f;

    private static Phase phase = Phase.IDLE;
    private static float time, wall;
    private static long lastNanos;
    private static boolean armed = true;
    private static boolean impactEmitted;
    private static int cue; // suara yang sudah diputar pada fase TRAVEL
    private static CameraType cameraBefore;
    private static float[] startRect;
    private static float[] landCamera;

    private Journey() {}

    public static Phase phase() { return phase; }
    public static boolean running() { return phase != Phase.IDLE; }
    public static boolean landing() { return phase == Phase.LAND; }
    static float time() { return time; }
    static float wall() { return wall; }
    static float[] startRect() { return startRect; }
    static float[] landCamera() { return landCamera; }

    private static boolean enabled() {
        return dev.nebula.client.runtime.PremiumLicense.isActive() && NebulaConfig.get().animations && !JourneyShader.broken();
    }

    private static boolean isLoading(Screen s) {
        return s instanceof ConnectScreen || s instanceof LevelLoadingScreen
                || s instanceof GenericMessageScreen || s instanceof ProgressScreen;
    }

    /** Dipanggil di awal setScreen, saat layar lama masih ada di framebuffer. */
    public static void onLoadingScreen(Screen next) {
        Minecraft mc = Minecraft.getInstance();
        if (phase != Phase.IDLE || !armed || mc.level != null || !enabled()) return;
        Screen previous = mc.screen;
        boolean fromSelect = previous != null && SelectMenu.applies(previous) && isLoading(next);
        if (!fromSelect && !(next instanceof ConnectScreen) && !(next instanceof LevelLoadingScreen)) return;
        JourneyShader.dropShot();
        startRect = null;
        if (fromSelect) {
            int w = previous.width, h = previous.height;
            int[] box = SelectMenu.playerBox(w, h);
            startRect = JourneyShader.rect(box[0], box[1], box[2], box[3]);
            // karakter diam dihapus dari tangkapan supaya tidak tampak dobel di keping kaca
            SelectMenu.eraseCharacter(w);
            JourneyShader.capture();
        }
        start();
    }

    /** Dipanggil setiap tick client. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        Screen screen = mc.screen;
        if (mc.level == null && phase == Phase.IDLE) {
            if (screen == null || !isLoading(screen)) armed = true;
        }
        if (phase == Phase.IDLE) return;
        // gagal masuk, dibatalkan, atau keluar di tengah jalan
        if (screen instanceof DisconnectedScreen || (mc.level == null && screen != null && !isLoading(screen))
                || (phase != Phase.TRAVEL && mc.level == null) || JourneyShader.broken()) {
            stop();
        }
    }

    private static void start() {
        armed = false;
        phase = Phase.TRAVEL;
        time = 0f;
        wall = 0f;
        impactEmitted = false;
        cue = 0;
        lastNanos = System.nanoTime();
    }

    static boolean worldReady() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.player != null
                && !(mc.screen instanceof LevelLoadingScreen) && !(mc.screen instanceof ConnectScreen);
    }

    /** Majukan waktu; dipanggil sekali tiap frame yang digambar. */
    static void advance() {
        long now = System.nanoTime();
        // dibatasi supaya hentakan saat dunia dimuat tidak melompati adegan
        float dt = Math.min(0.1f, (now - lastNanos) / 1_000_000_000f);
        lastNanos = now;
        wall += dt;
        time += dt;
        Minecraft mc = Minecraft.getInstance();
        if (phase == Phase.TRAVEL) {
            if (cue == 0 && time >= 0.08f) { cue = 1; JourneyAudio.play("shatter"); }
            if (cue == 1 && time >= 0.55f) { cue = 2; JourneyAudio.play("suck"); }
            if (cue == 2 && time >= 5.2f) { cue = 3; JourneyAudio.play("warp"); }
            if (time >= 7.4f) JourneyAudio.flight();
            if (worldReady() && time >= TRAVEL_END) {
                phase = Phase.ARRIVE;
                time = 0f;
                JourneyAudio.stopAll();
                JourneyAudio.play("arrive");
            }
        } else if (phase == Phase.ARRIVE && time >= ARRIVE_END) {
            phase = Phase.LAND;
            time = 0f;
            JourneyAudio.play("land");
            landCamera = null;
            // orang pertama supaya model asli tidak ikut tergambar; kameranya diatur mixin
            cameraBefore = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        } else if (phase == Phase.LAND) {
            if (!impactEmitted && time >= 2.1f && worldReady()) {
                impactEmitted = true;
                landingDust(mc);
            }
            if (time >= LAND_END) stop();
        }
        // tombol lompat / jongkok melewati, begitu juga kalau pemain membuka layar lain
        if (worldReady() && running() && wall > 1.5f
                && (mc.screen != null || mc.options.keyJump.isDown() || mc.options.keyShift.isDown())) {
            stop();
        }
    }

    /**
     * Kamera pendaratan {x, y, z, yaw, pitch}; sekaligus menyimpan data kamera untuk shader.
     * Di akhir adegan kamera menyatu mulus dengan mata pemain.
     */
    public static double[] landingCamera(float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (phase != Phase.LAND || mc.player == null || mc.level == null) return null;
        float t = time;
        Vec3 feet = mc.player.getPosition(partial);
        Vec3 eye = mc.player.getEyePosition(partial);
        float yaw = mc.player.getViewYRot(partial), pitch = mc.player.getViewXRot(partial);
        double height = landHeight(t) * 0.05625;
        double angle = Math.toRadians(yaw + 22 + 42 * SelectMenu.ease((t - 1.6f) / 2.6f));
        double dist = 4.6 - 1.7 * SelectMenu.ease((t - 0.6f) / 1.5f) + 0.9 * SelectMenu.ease((t - 2.7f) / 1.2f);
        // kamera rendah supaya jatuhnya terasa tinggi dan hantamannya terasa berat
        Vec3 wanted = feet.add(-Math.sin(angle) * dist, 0.7 + height * 0.3, Math.cos(angle) * dist);
        Vec3 from = feet.add(0, 1.2, 0);
        Vec3 pos = mc.level.clip(new ClipContext(from, wanted, ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE, mc.player)).getLocation();
        pos = from.add(pos.subtract(from).scale(0.92));
        Vec3 look = feet.add(0, 0.85 + height * 0.92, 0).subtract(pos);
        double camYaw = Math.toDegrees(Math.atan2(-look.x, look.z));
        double camPitch = -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance()));
        // getaran: kecil saat mesin mengerem, keras saat menghantam tanah
        double shake = t < 2.1f ? 0.7 * SelectMenu.ease((t - 1.1f) / 0.5f) : 4.5 * Math.exp(-(t - 2.1f) * 5.5);
        camYaw += Math.sin(t * 71.0) * shake * 0.6;
        camPitch += Math.cos(t * 57.0) * shake;
        double k = SelectMenu.ease((t - 4.25f) / 0.75f);
        pos = pos.lerp(eye, k);
        camYaw += ((yaw - camYaw) % 360 + 540) % 360 * k - 180 * k;
        camPitch += (pitch - camPitch) * k;
        landCamera = cameraData(pos, camYaw, camPitch, feet, yaw);
        return new double[] { pos.x, pos.y, pos.z, camYaw, camPitch };
    }

    /** Data kamera untuk shader: kanan, atas, depan, dan kaki pemain relatif kamera. */
    static float[] cameraData(Vec3 pos, double camYaw, double camPitch, Vec3 feet, float playerYaw) {
        Minecraft mc = Minecraft.getInstance();
        double a = Math.toRadians(camYaw), b = Math.toRadians(camPitch);
        double fx = -Math.sin(a) * Math.cos(b), fy = -Math.sin(b), fz = Math.cos(a) * Math.cos(b);
        double rx = -Math.cos(a), rz = -Math.sin(a);
        double ux = -rz * fy, uy = rz * fx - rx * fz, uz = rx * fy;
        float ty = (float) Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);
        float tx = ty * mc.getWindow().getWidth() / (float) Math.max(1, mc.getWindow().getHeight());
        return new float[] {
                (float) rx, 0f, (float) rz, tx,
                (float) ux, (float) uy, (float) uz, ty,
                (float) fx, (float) fy, (float) fz, 0f,
                (float) (feet.x - pos.x), (float) (feet.y - pos.y), (float) (feet.z - pos.z),
                (float) -Math.toRadians(playerYaw) };
    }

    /** Tinggi jatuh dalam piksel model; harus sama dengan landHeight di core/astro.fsh. */
    private static double landHeight(float t) {
        if (t < 1.3f) return 260 - 205 * Math.pow(t / 1.3, 1.6);
        return 55 * Math.pow(Math.max(0, 1 - (t - 1.3) / 0.8), 1.8);
    }

    /** Kepulan debu kecil di kaki pemain saat menyentuh tanah. */
    private static void landingDust(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        double x = mc.player.getX(), y = mc.player.getY() + 0.08, z = mc.player.getZ();
        for (int i = 0; i < 24; i++) {
            double angle = Math.PI * 2.0 * i / 24.0;
            double dx = Math.cos(angle), dz = Math.sin(angle);
            double speed = 0.08 + (i % 4) * 0.025;
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.POOF,
                    x + dx * 0.35, y, z + dz * 0.35, dx * speed, 0.035, dz * speed);
        }
    }

    public static void stop() {
        if (cameraBefore != null) {
            Minecraft.getInstance().options.setCameraType(cameraBefore);
            cameraBefore = null;
        }
        phase = Phase.IDLE;
        JourneyAudio.stopAll();
        JourneyShader.dropShot();
    }
}
