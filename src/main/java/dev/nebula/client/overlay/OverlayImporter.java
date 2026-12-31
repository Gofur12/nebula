package dev.nebula.client.overlay;

import dev.nebula.client.NebulaClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/** Satu import pada satu waktu, di thread sendiri. File asal tidak diperlukan lagi sesudahnya. */
public final class OverlayImporter {
    private static final ExecutorService THREAD = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Nebula overlay import");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY + 1);
        return t;
    });

    private static volatile boolean running, cancel;
    private static volatile double progress;
    private static volatile String status = "";

    private OverlayImporter() {}

    public static boolean running() { return running; }
    public static double progress() { return progress; }
    public static String status() { return status; }
    public static void cancel() { cancel = true; }

    public static boolean supported(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        return n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".mp4");
    }

    static void start(Path source, OverlayStore store, Consumer<OverlayItem> done) {
        if (running) {
            status = "Masih mengimpor file lain";
            return;
        }
        running = true;
        cancel = false;
        progress = 0;
        status = "Mengimpor...";
        THREAD.execute(() -> {
            String media = UUID.randomUUID().toString();
            Path dir = store.mediaDir(media);
            try {
                OverlayItem item = build(source, dir);
                item.id = UUID.randomUUID().toString();
                item.media = media;
                status = "Selesai";
                done.accept(item);
            } catch (Throwable error) {
                // Termasuk OutOfMemoryError: import gagal, game tetap jalan.
                NebulaClient.LOGGER.warn("Import overlay gagal: {}", source.getFileName(), error);
                store.deleteMedia(media);
                String message = error instanceof OutOfMemoryError ? "Memori tidak cukup" : error.getMessage();
                status = "Gagal: " + (message == null ? error.getClass().getSimpleName() : message);
            } finally {
                running = false;
            }
        });
    }

    private static OverlayItem build(Path source, Path dir) throws Exception {
        if (!Files.isRegularFile(source)) throw new IOException("File tidak ditemukan");
        String name = source.getFileName().toString();
        if (!supported(name)) throw new IOException("Format harus PNG, JPG, atau MP4");
        Files.createDirectories(dir);
        OverlayItem item = new OverlayItem();
        int dot = name.lastIndexOf('.');
        item.name = dot > 0 ? name.substring(0, Math.min(dot, 40)) : name;
        item.video = name.toLowerCase(Locale.ROOT).endsWith(".mp4");
        StbImages.Image first;
        if (item.video) {
            if (Files.size(source) > 300L * 1024 * 1024) throw new IOException("Video maksimal 300 MB");
            status = "Menyiapkan video (sekali saja)...";
            Path frames = dir.resolve("frames.nov");
            VideoTranscoder.transcode(source, frames, 960, StbImages::jpeg, p -> progress = p, () -> cancel);
            try (FrameCache cache = FrameCache.open(frames)) {
                item.duration = cache.duration();
                first = StbImages.decode(cache.read(0), 1280);
            }
            status = "Menyiapkan audio...";
            try {
                item.hasAudio = AudioExtractor.extract(source, dir.resolve("audio.pcm"), () -> cancel);
            } catch (Exception error) {
                if (cancel) throw error;
                NebulaClient.LOGGER.warn("Audio video tidak bisa dibaca, diimpor tanpa suara", error);
                Files.deleteIfExists(dir.resolve("audio.pcm"));
            }
        } else {
            if (Files.size(source) > 40L * 1024 * 1024) throw new IOException("Gambar maksimal 40 MB");
            Path copy = dir.resolve("image.bin");
            Files.copy(source, copy);
            first = StbImages.decode(Files.readAllBytes(copy), 1280);
        }
        item.mediaWidth = first.width();
        item.mediaHeight = first.height();
        detectScreen(item, first);
        return item;
    }

    /** Empat sudut hijau atau biru pekat berarti latar layar hijau/biru: chroma key langsung aktif. */
    private static void detectScreen(OverlayItem item, StbImages.Image image) {
        int w = image.width(), h = image.height();
        int[] corners = {0, w - 1, (h - 1) * w, h * w - 1};
        int green = 0, blue = 0;
        for (int i : corners) {
            int p = image.argb()[i], a = p >>> 24, r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255;
            if (a < 250) continue;
            if (g > 150 && g > r * 2 && g > b * 2) green++;
            else if (b > 150 && b > r * 2 && b > g * 2) blue++;
        }
        if (green >= 3 || blue >= 3) {
            item.chroma = true;
            item.keyColor = image.argb()[0] & 0xFFFFFF;
        }
    }

    static void report(String message) { status = message; }
}
