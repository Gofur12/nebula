package dev.nebula.client.overlay;

import com.mojang.blaze3d.platform.NativeImage;
import dev.nebula.client.NebulaClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Pusat overlay. Semua method publik dipanggil dari thread render/client; dekode JPEG dan
 * chroma key berjalan di satu thread pekerja. Posisi putar disimpan terpisah dari tekstur,
 * sehingga membuka inventory atau menu tidak mengulang video.
 */
public final class OverlayManager {
    public static final int STOPPED = 0, PLAYING = 1, PAUSED = 2;

    private static final class Playback {
        int state;
        double position;
    }

    /** Sumber daya satu overlay yang sedang tampil. */
    private static final class Gpu {
        String media;
        int width, height;
        Identifier id;
        DynamicTexture texture;
        final AtomicReference<NativeImage> spare = new AtomicReference<>();
        final AtomicReference<NativeImage> ready = new AtomicReference<>();
        volatile boolean busy, hasImage, shown;
        volatile String error;
        long lastUsed;
        int requestedFrame = -1;
        long requestedStamp;
        // hanya disentuh thread pekerja
        FrameCache cache;
        final ChromaKey key = new ChromaKey();
        int[] source, keyed;
        int sourceFrame = -1;
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Nebula overlay frames");
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY - 1);
        return t;
    });

    private static final Map<String, Playback> playback = new HashMap<>();
    private static final Map<String, Gpu> gpus = new HashMap<>();
    private static OverlayStore store;
    private static long lastNanos, dirtyAt;
    private static int textureCounter;
    private static Runnable pending;

    private OverlayManager() {}

    public static void initialize() {
        store = new OverlayStore(FabricLoader.getInstance().getConfigDir().resolve("nebula").resolve("overlays"));
        try {
            store.load();
        } catch (IOException error) {
            NebulaClient.LOGGER.warn("Daftar overlay tidak bisa dimuat", error);
        }
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "custom_overlay"),
                (g, delta) -> renderHud(g));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(OverlayManager::onJoin));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(OverlayManager::onLeave));
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> onLeave());
        OverlayEditor.register();
    }

    public static OverlayStore store() { return store; }

    public static void changed() { dirtyAt = System.currentTimeMillis(); }

    /** Dijalankan pada tick berikutnya, di luar proses menggambar layar. */
    public static void later(Runnable task) { pending = task; }

    public static void importFile(Path source) {
        OverlayImporter.start(source, store, item -> Minecraft.getInstance().execute(() -> {
            reset(item);
            store.items().add(item);
            playback(item).state = item.video ? PLAYING : STOPPED;
            changed();
        }));
    }

    public static void delete(OverlayItem item) {
        boolean unused = store.remove(item);
        playback.remove(item.id);
        release(item.id);
        // lewat thread pekerja supaya file cache sudah ditutup lebih dulu
        if (unused) WORKER.execute(() -> store.deleteMedia(item.media));
        changed();
    }

    // ------------------------------------------------------------------ geometri

    /** Kotak overlay dalam koordinat GUI: x, y, lebar, tinggi. */
    public static float[] rect(OverlayItem item, int screenW, int screenH) {
        float w = item.width * screenW;
        float h = item.keepAspect ? w * item.mediaHeight / item.mediaWidth : item.height * screenH;
        return new float[] {item.x * screenW, item.y * screenH, w, h};
    }

    /** Ukuran dan posisi bawaan: kiri bawah. */
    public static void reset(OverlayItem item) {
        Minecraft mc = Minecraft.getInstance();
        int sw = mc.getWindow().getGuiScaledWidth(), sh = mc.getWindow().getGuiScaledHeight();
        float aspect = item.mediaHeight / (float) item.mediaWidth;
        float width = item.video ? 0.6f : 0.3f;
        width = Math.min(width, 0.9f * sh / Math.max(1f, sw * aspect));
        item.width = Math.max(0.05f, width);
        item.height = item.width * sw * aspect / Math.max(1, sh);
        item.keepAspect = true;
        item.x = 0f;
        item.y = Math.max(0f, 1f - item.height);
    }

    // ------------------------------------------------------------------ pemutaran

    private static Playback playback(OverlayItem item) {
        return playback.computeIfAbsent(item.id, k -> {
            Playback p = new Playback();
            p.state = item.autoPlay ? PLAYING : STOPPED;
            return p;
        });
    }

    public static int state(OverlayItem item) { return playback(item).state; }
    public static double position(OverlayItem item) { return playback(item).position; }

    public static void play(OverlayItem item) {
        Playback p = playback(item);
        if (!item.loop && p.position >= item.duration - 0.05) p.position = 0;
        p.state = PLAYING;
    }

    public static void pause(OverlayItem item) { playback(item).state = PAUSED; }

    public static void stop(OverlayItem item) {
        Playback p = playback(item);
        p.state = STOPPED;
        p.position = 0;
    }

    public static void restart(OverlayItem item) {
        Playback p = playback(item);
        p.position = 0;
        p.state = PLAYING;
    }

    private static void advance() {
        long now = System.nanoTime();
        double dt = lastNanos == 0 ? 0 : Math.min(0.25, (now - lastNanos) / 1e9);
        lastNanos = now;
        for (OverlayItem item : store.items()) {
            if (!item.video || !item.enabled) continue;
            Playback p = playback(item);
            if (p.state != PLAYING || item.duration <= 0) continue;
            p.position += dt * item.speed;
            if (p.position >= item.duration) {
                if (item.loop) {
                    p.position %= item.duration;
                } else {
                    p.position = item.duration;
                    p.state = PAUSED;
                }
            }
        }
    }

    private static void onJoin() {
        playback.clear();
        for (OverlayItem item : store.items()) playback(item);
    }

    private static void onLeave() {
        OverlayAudio.publish(List.of());
        for (String id : new ArrayList<>(gpus.keySet())) release(id);
        playback.clear();
        save();
    }

    private static void save() {
        if (dirtyAt == 0) return;
        dirtyAt = 0;
        try {
            store.save();
        } catch (IOException error) {
            NebulaClient.LOGGER.warn("Overlay tidak bisa disimpan", error);
        }
    }

    private static void tick() {
        Runnable task = pending;
        pending = null;
        if (task != null) task.run();
        migrateOldOverlay();
        advance();
        long now = System.currentTimeMillis();
        // tekstur yang tidak digambar beberapa detik dilepas
        for (String id : new ArrayList<>(gpus.keySet())) {
            if (now - gpus.get(id).lastUsed > 4000) release(id);
        }
        if (dirtyAt != 0 && now - dirtyAt > 800) save();

        List<OverlayAudio.Request> audio = new ArrayList<>();
        if (Minecraft.getInstance().level != null) {
            for (OverlayItem item : store.items()) {
                if (!item.enabled || !item.video || !item.hasAudio || item.muted || item.volume <= 0) continue;
                Playback p = playback(item);
                if (p.state != PLAYING) continue;
                audio.add(new OverlayAudio.Request(item.id, store.mediaDir(item.media).resolve("audio.pcm"),
                        p.position, item.speed, item.volume));
            }
        }
        OverlayAudio.publish(audio);
    }

    private static boolean migrated;

    /** Gambar overlay versi lama (satu file, di config Stream Bridge) dipindah sekali ke daftar ini. */
    private static void migrateOldOverlay() {
        var old = dev.nebulamusicmusic.config.ConfigManager.get();
        if (migrated || old == null || OverlayImporter.running()) return;
        migrated = true;
        String path = old.streamCustomOverlayPath == null ? "" : old.streamCustomOverlayPath.trim();
        if (path.isEmpty()) return;
        Path source = Path.of(path);
        if (!Files.isRegularFile(source)) return;
        OverlayImporter.start(source, store, item -> Minecraft.getInstance().execute(() -> {
            item.enabled = old.streamCustomOverlayEnabled;
            item.x = old.streamCustomOverlayX;
            item.y = old.streamCustomOverlayY;
            item.width = old.streamCustomOverlayWidth;
            item.opacity = old.streamCustomOverlayOpacity;
            item.chroma = old.streamCustomOverlayChroma;
            item.keyColor = old.streamCustomOverlayKey;
            item.similarity = old.streamCustomOverlayTolerance;
            item.sanitize();
            store.items().add(item);
            old.streamCustomOverlayPath = "";
            dev.nebulamusicmusic.config.ConfigManager.save();
            changed();
        }));
    }

    // ------------------------------------------------------------------ gambar

    private static void renderHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (System.currentTimeMillis() - OverlayEditor.lastRender < 100) return; // editor menggambar sendiri
        advance();
        int sw = mc.getWindow().getGuiScaledWidth(), sh = mc.getWindow().getGuiScaledHeight();
        for (OverlayItem item : store.items()) {
            if (!item.enabled) continue;
            float[] r = rect(item, sw, sh);
            draw(g, item, Math.round(r[0]), Math.round(r[1]), Math.round(r[2]), Math.round(r[3]));
        }
    }

    /** Menggambar frame terbaru ke kotak yang diberikan dan meminta frame berikutnya. */
    public static void draw(GuiGraphics g, OverlayItem item, int x, int y, int w, int h) {
        if (w < 1 || h < 1 || item.media.isEmpty()) return;
        advance();
        Gpu gpu = gpus.get(item.id);
        if (gpu != null && !gpu.media.equals(item.media)) {
            release(item.id);
            gpu = null;
        }
        if (gpu == null) gpu = create(item);
        gpu.lastUsed = System.currentTimeMillis();

        NativeImage done = gpu.ready.getAndSet(null);
        if (done != null) {
            gpu.texture.getPixels().copyFrom(done);
            gpu.texture.upload();
            gpu.spare.set(done);
            gpu.shown = true;
        }
        request(gpu, item);
        if (!gpu.shown) return;
        int tint = Math.round(item.opacity * 255) << 24 | 0xFFFFFF;
        g.blit(RenderPipelines.GUI_TEXTURED, gpu.id, x, y, 0f, 0f, w, h, w, h, tint);
    }

    private static Gpu create(OverlayItem item) {
        Gpu gpu = new Gpu();
        gpu.media = item.media;
        gpu.width = item.mediaWidth;
        gpu.height = item.mediaHeight;
        gpu.id = Identifier.fromNamespaceAndPath("nebula", "dynamic/overlay_" + textureCounter++);
        gpu.texture = new DynamicTexture("nebula overlay", gpu.width, gpu.height, true);
        Minecraft.getInstance().getTextureManager().register(gpu.id, gpu.texture);
        gpu.spare.set(new NativeImage(gpu.width, gpu.height, false));
        gpus.put(item.id, gpu);
        return gpu;
    }

    private static void request(Gpu gpu, OverlayItem item) {
        if (gpu.busy) return;
        int frame = item.video ? (int) (position(item) * 1000) : 0;
        long stamp = item.chroma ? ((long) item.keyColor << 32)
                ^ Float.floatToIntBits(item.similarity) * 31L
                ^ Float.floatToIntBits(item.smoothness) * 131L
                ^ Float.floatToIntBits(item.spill) * 8191L
                ^ (item.feather + 1L) : 0;
        if (frame == gpu.requestedFrame && stamp == gpu.requestedStamp) return;
        NativeImage target = gpu.spare.getAndSet(null);
        if (target == null) return;
        gpu.requestedFrame = frame;
        gpu.requestedStamp = stamp;
        gpu.busy = true;
        OverlayItem settings = item.copy();
        double seconds = item.video ? position(item) : 0;
        Path dir = store.mediaDir(item.media);
        WORKER.execute(() -> {
            boolean published = false;
            try {
                int index = 0;
                if (settings.video) {
                    if (gpu.cache == null) gpu.cache = FrameCache.open(dir.resolve("frames.nov"));
                    index = Math.min(gpu.cache.frames() - 1, (int) (seconds * gpu.cache.fps));
                }
                if (gpu.source == null || index != gpu.sourceFrame) {
                    byte[] file = settings.video ? gpu.cache.read(index) : Files.readAllBytes(dir.resolve("image.bin"));
                    StbImages.Image image = StbImages.decode(file, 1280);
                    if (image.width() != gpu.width || image.height() != gpu.height)
                        throw new IOException("Ukuran media berubah");
                    gpu.source = image.argb();
                    gpu.sourceFrame = index;
                }
                if (gpu.keyed == null) gpu.keyed = new int[gpu.width * gpu.height];
                gpu.key.apply(gpu.source, gpu.keyed, gpu.width, gpu.height, settings);
                for (int y = 0, i = 0; y < gpu.height; y++)
                    for (int x = 0; x < gpu.width; x++, i++) target.setPixel(x, y, gpu.keyed[i]);
                gpu.ready.set(target);
                published = true;
                gpu.hasImage = true;
                gpu.error = null;
            } catch (Throwable error) {
                if (gpu.error == null) NebulaClient.LOGGER.warn("Overlay '{}' gagal dibaca", settings.name, error);
                gpu.error = "Media hilang atau rusak";
            } finally {
                if (!published) gpu.spare.set(target);
                gpu.busy = false;
            }
        });
    }

    private static void release(String id) {
        Gpu gpu = gpus.remove(id);
        if (gpu == null) return;
        Minecraft.getInstance().getTextureManager().release(gpu.id);
        WORKER.execute(() -> {
            NativeImage a = gpu.spare.getAndSet(null), b = gpu.ready.getAndSet(null);
            if (a != null) a.close();
            if (b != null) b.close();
            if (gpu.cache != null) {
                try {
                    gpu.cache.close();
                } catch (IOException ignored) {
                }
            }
            gpu.source = null;
            gpu.keyed = null;
        });
    }

    public static String error(OverlayItem item) {
        if (item.media.isEmpty() || !Files.isDirectory(store.mediaDir(item.media))) return "File media hilang";
        Gpu gpu = gpus.get(item.id);
        return gpu == null ? null : gpu.error;
    }

    /** Warna asli (sebelum chroma key) pada posisi relatif 0..1, atau -1. Untuk pipet. */
    public static int sourceColor(OverlayItem item, double u, double v) {
        int p = pixel(item, u, v, false);
        return p == -1 ? -1 : p & 0xFFFFFF;
    }

    /** Apakah titik relatif 0..1 mengenai bagian yang terlihat. */
    public static boolean opaqueAt(OverlayItem item, double u, double v) {
        Gpu gpu = gpus.get(item.id);
        if (gpu == null || !gpu.hasImage) return true;
        return (pixel(item, u, v, true) >>> 24) > 20;
    }

    private static int pixel(OverlayItem item, double u, double v, boolean keyed) {
        Gpu gpu = gpus.get(item.id);
        if (gpu == null || u < 0 || v < 0 || u >= 1 || v >= 1) return keyed ? 0 : -1;
        int[] data = keyed ? gpu.keyed : gpu.source;
        if (data == null) return keyed ? 0 : -1;
        int argb = data[(int) (v * gpu.height) * gpu.width + (int) (u * gpu.width)];
        return keyed ? argb : argb & 0xFFFFFF;
    }
}
