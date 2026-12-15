package Dev.lyricszymu.media;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import dev.nebula.client.music.MusicStableId;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

/**
 * Local-file catalog migrated from LyricsZymu's NativeMusicHub.
 * The catalog is intentionally backed by the single NativeAudioPlayer queue.
 */
public final class LocalMusicLibrary {
    public enum Channel { LOCAL }

    private static final int MAX_TRACKS = 300;
    private static final ExecutorService SCAN_EXEC = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "LyricsZymu-LocalMusic");
        thread.setDaemon(true);
        return thread;
    });
    private static final AtomicLong GENERATION = new AtomicLong();
    private static volatile List<NativeAudioPlayer.NativeTrack> tracks = List.of();
    private static volatile boolean loading;
    private static volatile String status = "Local Music belum dipindai";

    private LocalMusicLibrary() {}

    public static synchronized void search(Channel channel, String query, Runnable callback) {
        if (channel != Channel.LOCAL) return;
        String normalized = query == null ? "" : query.trim();
        long request = GENERATION.incrementAndGet();
        loading = true;
        status = "Memindai musik lokal...";
        SCAN_EXEC.execute(() -> {
            List<NativeAudioPlayer.NativeTrack> result = scan(normalized, request);
            synchronized (LocalMusicLibrary.class) {
                if (request != GENERATION.get()) return;
                tracks = List.copyOf(result);
                loading = false;
                status = result.isEmpty()
                        ? "Tidak ada musik lokal. Letakkan file di config/lyricszymu/music."
                        : result.size() + " lagu lokal ditemukan";
            }
            if (callback != null) {
                Minecraft.getInstance().execute(() -> {
                    if (request == GENERATION.get()) callback.run();
                });
            }
        });
    }

    public static List<NativeAudioPlayer.NativeTrack> tracks(Channel channel) {
        return channel == Channel.LOCAL ? tracks : List.of();
    }

    public static boolean loading() { return loading; }
    public static boolean loadingMore(Channel channel) { return false; }
    public static boolean hasMore(Channel channel) { return false; }
    public static String status() { return status; }
    public static void loadMore(Channel channel, Runnable callback) {
        if (callback != null) callback.run();
    }

    public static boolean play(NativeAudioPlayer.NativeTrack track, Channel channel) {
        if (channel != Channel.LOCAL || track == null || track.localPath == null
                || !Files.isRegularFile(track.localPath)) return false;
        NativeAudioPlayer.get().playTrack(track, tracks);
        return true;
    }

    private static List<NativeAudioPlayer.NativeTrack> scan(String query, long request) {
        List<NativeAudioPlayer.NativeTrack> result = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        String filter = query.toLowerCase(Locale.ROOT);
        for (Path directory : musicDirectories()) {
            if (request != GENERATION.get() || result.size() >= MAX_TRACKS) break;
            if (!Files.isDirectory(directory)) continue;
            try (Stream<Path> files = Files.walk(directory, 3)) {
                // Stop traversing as soon as the bounded catalog is full. Without takeWhile,
                // broad Android Download roots could still be walked in their entirety.
                files.takeWhile(path -> request == GENERATION.get() && result.size() < MAX_TRACKS)
                        .filter(Files::isRegularFile)
                        .filter(LocalMusicLibrary::isSupportedAudio)
                        .forEach(path -> addTrack(result, seen, filter, path));
            } catch (Exception ignored) {
                // A missing or permission-denied Android directory must not stop other roots.
            }
        }
        return result;
    }

    private static Set<Path> musicDirectories() {
        Set<Path> roots = new LinkedHashSet<>();
        try {
            Path configMusic = FabricLoader.getInstance().getConfigDir()
                    .resolve("lyricszymu").resolve("music");
            Files.createDirectories(configMusic);
            roots.add(configMusic);
        } catch (Exception ignored) {}
        try {
            Path gameDownloads = FabricLoader.getInstance().getGameDir().resolve("lyricszymu-downloads");
            Files.createDirectories(gameDownloads);
            roots.add(gameDownloads);
        } catch (Exception ignored) {}
        roots.add(Path.of("/storage/emulated/0/Music"));
        roots.add(Path.of("/sdcard/Music"));
        roots.add(Path.of("/storage/emulated/0/Download/LyricsZymu"));
        roots.add(Path.of("/sdcard/Download/LyricsZymu"));
        roots.add(Path.of("/storage/emulated/0/Download"));
        roots.add(Path.of("/sdcard/Download"));
        roots.add(Path.of("/storage/emulated/0/LyricsZymu/Music"));
        roots.add(Path.of("/sdcard/LyricsZymu/Music"));
        return roots;
    }

    private static boolean isSupportedAudio(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        return !name.startsWith(".") && !name.contains(".trashed")
                && (name.endsWith(".mp3") || name.endsWith(".m4a")
                || name.endsWith(".mp4") || name.endsWith(".aac") || name.endsWith(".ogg") || name.endsWith(".wav"));
    }

    private static void addTrack(List<NativeAudioPlayer.NativeTrack> result, Set<String> seen,
                                 String query, Path path) {
        if (result.size() >= MAX_TRACKS) return;
        try {
            String absolute = path.toAbsolutePath().normalize().toString();
            if (!seen.add(absolute)) return;
            String fileName = path.getFileName().toString();
            String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
            String artist = "Lagu HP";
            String title = baseName;
            int separator = baseName.indexOf(" - ");
            if (separator > 0 && separator + 3 < baseName.length()) {
                artist = baseName.substring(0, separator).trim();
                title = baseName.substring(separator + 3).trim();
            }
            if (!query.isEmpty() && !title.toLowerCase(Locale.ROOT).contains(query)
                    && !artist.toLowerCase(Locale.ROOT).contains(query)) return;
            Path parent = path.getParent();
            String album = parent == null || parent.getFileName() == null
                    ? "Local" : parent.getFileName().toString();
            result.add(new NativeAudioPlayer.NativeTrack(
                    "loc-" + MusicStableId.sha256(absolute), "Musik HP",
                    title, artist, album, 0L, "", path, "", "", "", "", false));
        } catch (RuntimeException ignored) {}
    }
}
