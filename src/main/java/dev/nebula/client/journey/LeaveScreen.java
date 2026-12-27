package dev.nebula.client.journey;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Meninggalkan dunia: layar robek, karakter terseret ke celah kosmik, lalu benar-benar keluar. */
public final class LeaveScreen extends Screen {
    private static boolean leaving;

    private final Runnable action;
    private float time;
    private long lastNanos;
    private boolean captured, done;

    private LeaveScreen(Runnable action) {
        super(Component.empty());
        this.action = action;
    }

    /** true kalau tombol keluar ditahan dulu untuk memutar cinematic. */
    public static boolean intercept(net.minecraft.client.Minecraft mc, Runnable action) {
        if (leaving || mc.level == null || !JourneyView.replacesLoading()) return false;
        Journey.stop();
        mc.setScreen(new LeaveScreen(action));
        return true;
    }

    @Override public boolean shouldCloseOnEsc() { return false; }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        if (!captured) {
            // GUI frame ini belum dirasterisasi, jadi yang tersalin hanya dunia
            JourneyShader.capture();
            captured = true;
            JourneyAudio.stopAll();
            JourneyAudio.play("rift");
            lastNanos = now;
        }
        time += Math.min(0.1f, (now - lastNanos) / 1_000_000_000f);
        lastNanos = now;
        JourneyShader.draw(JourneyShader.RIFT, time, JourneyShader.clock(), 0f, null, null);
    }

    @Override
    public void tick() {
        if (done || (time < 3.3f && !JourneyShader.broken())) return;
        done = true;
        leaving = true;
        try {
            action.run();
        } finally {
            leaving = false;
            JourneyShader.dropShot();
        }
    }
}
