package dev.nebula.client.journey;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.NebulaTitleScreen;
import dev.nebula.client.ui.menu.SelectMenu;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

/**
 * Urutan masuk dunia/server: TRAVEL (perjalanan antar planet, menahan di depan Bumi selama
 * dunia belum siap), ASSEMBLE (blok nebula merakit skin), FLYBY (kamera cinematic), selesai.
 */
public final class Journey {
    public enum Phase { IDLE, TRAVEL, ASSEMBLE, FLYBY }

    public static final float INTRO = 0.9f;
    static final float TRAVEL_END = 13.5f, HOLD = 9.45f, ASSEMBLE_END = 3.6f, FLYBY_END = 4.5f;

    private static Phase phase = Phase.IDLE;
    private static float time, wall;
    private static long lastNanos;
    private static boolean armed = true;
    private static CameraType cameraBefore;
    private static boolean impactEmitted;

    private Journey() {}

    public static Phase phase() { return phase; }
    public static boolean running() { return phase != Phase.IDLE; }
    static float time() { return time; }
    static float wall() { return wall; }

    /** Dipanggil setiap tick client. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        Screen screen = mc.screen;
        if (mc.level == null && phase == Phase.IDLE) {
            if (screen == null || isMenu(screen)) armed = true;
        }
        if (phase == Phase.IDLE) {
            boolean loading = screen instanceof ConnectScreen || screen instanceof LevelLoadingScreen;
            if (armed && loading && NebulaConfig.get().animations && !JourneyShader.broken()) start();
            return;
        }
        // gagal masuk atau keluar di tengah jalan
        if (screen instanceof DisconnectedScreen || (mc.level == null && screen != null && isMenu(screen))
                || (phase != Phase.TRAVEL && mc.level == null) || JourneyShader.broken()) {
            stop();
        }
    }

    private static boolean isMenu(Screen s) {
        return s instanceof TitleScreen || s instanceof NebulaTitleScreen || SelectMenu.applies(s)
                || s instanceof DisconnectedScreen;
    }

    public static void onLoadingScreen(Screen screen) {
        if (phase == Phase.IDLE && armed && (screen instanceof ConnectScreen || screen instanceof LevelLoadingScreen)
                && NebulaConfig.get().animations && !JourneyShader.broken()) start();
    }

    private static void start() {
        armed = false;
        phase = Phase.TRAVEL;
        time = 0f;
        wall = 0f;
        impactEmitted = false;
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
        if (wall < INTRO) return;
        time += Math.min(dt, wall - INTRO);
        Minecraft mc = Minecraft.getInstance();
        if (phase == Phase.TRAVEL) {
            if (!worldReady() && time > HOLD) time = HOLD;
            if (worldReady() && time >= TRAVEL_END) {
                phase = Phase.ASSEMBLE;
                time = 0f;
                cameraBefore = mc.options.getCameraType();
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
        } else if (phase == Phase.ASSEMBLE && time >= ASSEMBLE_END) {
            phase = Phase.FLYBY;
            time = 0f;
            // Camera already active during assembly.
        } else if (phase == Phase.FLYBY) {
            if (!impactEmitted && time >= FLYBY_END * 0.72f && worldReady()) {
                impactEmitted = true;
                landingDust(mc);
            }
            if (time >= FLYBY_END) stop();
        }
        // tombol lompat / jongkok melewati, begitu juga kalau pemain membuka layar lain
        if (worldReady() && running() && wall > 1.5f
                && (mc.screen != null || mc.options.keyJump.isDown() || mc.options.keyShift.isDown())) {
            stop();
        }
    }

    /** Small, one-shot cosmetic dust ring at the local player's feet. */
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
    }

    /** 0..1 kemajuan kamera cinematic, atau negatif kalau tidak sedang berjalan. */
    public static float flyby() {
        return phase == Phase.ASSEMBLE ? Math.min(0.55f, time / ASSEMBLE_END * 0.55f)
                : phase == Phase.FLYBY ? 0.55f + 0.45f * Math.min(1f, time / FLYBY_END) : -1f;
    }
}
