package dev.nebula.client.journey;

import dev.nebula.client.ui.menu.SelectMenu;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

/**
 * Meninggalkan dunia: langit robek di depan pemain, karakternya tersedot dari tempat berdirinya,
 * lalu close-up saat sudah dekat sobekan, baru benar-benar keluar.
 */
public final class LeaveScreen extends Screen {
    private static final float CLOSE_AT = 3.6f, END = 6.1f;
    private static LeaveScreen current;
    private static boolean leaving;

    private final Runnable action;
    private float time;
    private long lastNanos;
    private boolean done;
    private int cue;
    private Vec3 feet, eye;
    private float yaw, pitch;
    private float[] data;
    private CameraType cameraBefore;

    private LeaveScreen(Runnable action) {
        super(Component.empty());
        this.action = action;
    }

    /** true kalau tombol keluar ditahan dulu untuk memutar cinematic. */
    public static boolean intercept(Minecraft mc, Runnable action) {
        if (leaving || mc.level == null || mc.player == null || !JourneyView.replacesLoading()) return false;
        Journey.stop();
        LeaveScreen screen = new LeaveScreen(action);
        screen.feet = mc.player.position();
        screen.eye = mc.player.getEyePosition();
        screen.yaw = mc.player.getYRot();
        screen.pitch = mc.player.getXRot();
        // orang pertama supaya model asli tidak ikut tergambar; kameranya diatur mixin
        screen.cameraBefore = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.setScreen(screen);
        return true;
    }

    /** true selama adegan sobekan: HUD dan tangan disembunyikan, kamera diambil alih. */
    public static boolean active() {
        return current != null && Minecraft.getInstance().screen == current;
    }

    @Override protected void init() { current = this; }

    @Override public boolean shouldCloseOnEsc() { return false; }

    @Override
    public void removed() {
        if (cameraBefore != null) Minecraft.getInstance().options.setCameraType(cameraBefore);
        cameraBefore = null;
        if (current == this) current = null;
    }

    private static Vec3 forward(double degrees) {
        double a = Math.toRadians(degrees);
        return new Vec3(-Math.sin(a), 0, Math.cos(a));
    }

    /** Posisi kaki karakter; harus sama dengan liftAmount dan base di core/astro.fsh. */
    private Vec3 body(Vec3 rift, float t) {
        double lift = 0.8 * Math.pow(Math.max(0, Math.min(1, (t - 1.6f) / 2.0f)), 2.2);
        return feet.lerp(rift.add(0, -1, 0), lift).add(0, SelectMenu.ease((t - 1.3f) / 0.5f) * 1.2, 0);
    }

    /** {x, y, z, yaw, pitch} kamera cinematic, atau null. */
    public static double[] camera() {
        LeaveScreen s = current;
        Minecraft mc = Minecraft.getInstance();
        if (!active() || mc.level == null || mc.player == null) return null;
        float t = s.time;
        Vec3 rift = s.feet.add(forward(s.yaw).scale(14)).add(0, 12, 0);
        Vec3 body = s.body(rift, t);
        Vec3 side = forward(s.yaw + 38);
        Vec3 wanted = s.feet.add(side.scale(-7.0)).add(0, 1.1, 0);
        // makin tinggi karakternya, kamera ikut mendekat
        wanted = wanted.lerp(body.add(side.scale(-3.0)).add(0, -0.7, 0), SelectMenu.ease((t - 1.7f) / 1.1f));
        Vec3 from = s.feet.add(0, 1.2, 0);
        Vec3 hit = mc.level.clip(new ClipContext(from, wanted, ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE, mc.player)).getLocation();
        Vec3 pos = from.add(hit.subtract(from).scale(0.92));
        pos = s.eye.lerp(pos, SelectMenu.ease(t / 1.0f));
        Vec3 look = body.add(0, 1, 0).lerp(rift, 0.36 - 0.18 * SelectMenu.ease((t - 2.2f) / 1.2f)).subtract(pos);
        double k = SelectMenu.ease(t / 1.1f);
        double camYaw = s.yaw + (((Math.toDegrees(Math.atan2(-look.x, look.z)) - s.yaw) % 360 + 540) % 360 - 180) * k;
        double camPitch = s.pitch + (-Math.toDegrees(Math.atan2(look.y, look.horizontalDistance())) - s.pitch) * k;
        double shake = 1.6 * SelectMenu.ease((t - 1.0f) / 2.0f);
        camYaw += Math.sin(t * 67.0) * shake * 0.6;
        camPitch += Math.cos(t * 53.0) * shake;
        s.data = Journey.cameraData(pos, camYaw, camPitch, s.feet, s.yaw);
        return new double[] { pos.x, pos.y, pos.z, camYaw, camPitch };
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        if (lastNanos != 0L) time += Math.min(0.1f, (now - lastNanos) / 1_000_000_000f);
        lastNanos = now;
        if (cue == 0) { cue = 1; JourneyAudio.stopAll(); JourneyAudio.play("rift"); }
        if (cue == 1 && time >= CLOSE_AT) { cue = 2; JourneyAudio.play("suck"); }
        if (cue == 2 && time >= CLOSE_AT + 1.7f) { cue = 3; JourneyAudio.play("warp"); }
        if (data != null) JourneyShader.draw(JourneyShader.RIFT, time, JourneyShader.clock(), 0f, null, data);
    }

    @Override
    public void tick() {
        if (done || (time < END && !JourneyShader.broken())) return;
        done = true;
        leaving = true;
        try {
            action.run();
        } finally {
            leaving = false;
        }
    }
}
