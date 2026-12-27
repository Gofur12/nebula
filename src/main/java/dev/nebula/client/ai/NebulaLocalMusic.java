package dev.nebula.client.ai;

import java.nio.file.*;
import java.util.*;
import javax.sound.sampled.*;
import net.fabricmc.loader.api.FabricLoader;

/** Optional local WAV playback; no streaming service or external account required. */
public final class NebulaLocalMusic {
    private NebulaLocalMusic() {}
    private static Clip clip;
    private static final List<Path> queue = new ArrayList<>();
    private static int index = -1;
    private static boolean shuffle, repeat, paused;
    private static final Deque<Path> history = new ArrayDeque<>();
    private static long generation;
    private static Path folder() { return FabricLoader.getInstance().getConfigDir().resolve("nebula-music"); }
    private static List<Path> library() throws Exception {
        Files.createDirectories(folder());
        try (var files = Files.list(folder())) {
            return files.filter(Files::isRegularFile)
                .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".wav"))
                .sorted().toList();
        }
    }
    private static String name(Path p) { return p.getFileName().toString(); }
    private static void close() {
        generation++;
        Clip old = clip; clip = null; paused = false;
        if (old != null) { old.stop(); old.close(); }
    }
    private static void play(int n) throws Exception {
        close();
        if (queue.isEmpty()) return;
        index = Math.floorMod(n, queue.size());
        Clip next = AudioSystem.getClip();
        try (AudioInputStream in = AudioSystem.getAudioInputStream(queue.get(index).toFile())) { next.open(in); }
        catch (Exception e) { next.close(); throw e; }
        clip = next;
        long token = generation;
        next.addLineListener(event -> {
            if (event.getType() == LineEvent.Type.STOP) {
                synchronized (NebulaLocalMusic.class) {
                    if (clip != next || token != generation || paused || next.getFramePosition() < next.getFrameLength()) return;
                    if (repeat) { next.setFramePosition(0); next.start(); }
                    else if (shuffle && queue.size() > 1) {
                        try { play(Math.floorMod(index + 1 + java.util.concurrent.ThreadLocalRandom.current().nextInt(queue.size() - 1), queue.size())); }
                        catch (Exception ignored) { close(); }
                    } else if (index + 1 < queue.size()) {
                        try { play(index + 1); } catch (Exception ignored) { close(); }
                    } else close();
                }
            }
        });
        next.start();
    }
    private static Path playlistsFile() { return folder().resolve("playlists.properties"); }
    private static Properties playlists() throws Exception {
        Files.createDirectories(folder());
        Properties props = new Properties();
        if (Files.exists(playlistsFile())) {
            try (var in = Files.newInputStream(playlistsFile())) { props.load(in); }
        }
        return props;
    }
    private static void savePlaylists(Properties props) throws Exception {
        Path tmp = Files.createTempFile(folder(), "playlists-", ".tmp");
        try {
            try (var out = Files.newOutputStream(tmp)) { props.store(out, "Nebula local playlists"); }
            Files.move(tmp, playlistsFile(), StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(tmp); }
    }
    private static String playlistCommand(String q) throws Exception {
        if (!q.contains("playlist")) return null;
        Properties props = playlists();
        if (q.matches(".*(daftar|list|lihat|cek).*playlist\\s*$")) {
            return props.isEmpty() ? "Belum ada playlist." : "Playlist: " + String.join(", ", new TreeSet<>(props.stringPropertyNames()));
        }
        if (q.matches(".*(isi|detail|info).*playlist.*")) {
            String key = q.replaceFirst("^.*?playlist\\s*", "").trim();
            String encoded = props.getProperty(key);
            if (encoded == null) return "Playlist tidak ditemukan.";
            Properties tracks = new Properties();
            tracks.load(new java.io.ByteArrayInputStream(Base64.getDecoder().decode(encoded)));
            List<String> names = new ArrayList<>();
            for (int i = 0; i < tracks.size(); i++) {
                String track = tracks.getProperty(Integer.toString(i));
                if (track != null) names.add(track);
            }
            return "Isi playlist " + key + ": " + String.join(", ", names);
        }
        if (q.matches(".*(simpan|buat|save|hapus|delete|putar|play).*playlist.*")) {
            String key = q.replaceFirst("^.*?playlist\\s*", "").trim();
            if (key.isEmpty()) return "Sebutkan nama playlist.";
            if (q.matches(".*(hapus|delete).*")) {
                if (props.remove(key) == null) return "Playlist tidak ditemukan.";
                savePlaylists(props); return "Playlist dihapus: " + key;
            }
            if (q.matches(".*(simpan|buat|save).*")) {
                if (queue.isEmpty()) return "Antrean kosong; tambahkan lagu dulu.";
                Properties tracks = new Properties();
                for (int i = 0; i < queue.size(); i++) tracks.setProperty(Integer.toString(i), name(queue.get(i)));
                var bytes = new java.io.ByteArrayOutputStream();
                tracks.store(bytes, null);
                props.setProperty(key, Base64.getEncoder().encodeToString(bytes.toByteArray()));
                savePlaylists(props); return "Playlist disimpan: " + key;
            }
            String encoded = props.getProperty(key);
            if (encoded == null) return "Playlist tidak ditemukan.";
            Properties tracks = new Properties();
            tracks.load(new java.io.ByteArrayInputStream(Base64.getDecoder().decode(encoded)));
            List<Path> available = library();
            List<Path> loaded = new ArrayList<>();
            for (int i = 0; i < tracks.size(); i++) {
                String filename = tracks.getProperty(Integer.toString(i));
                available.stream().filter(p -> name(p).equals(filename)).findFirst().ifPresent(loaded::add);
            }
            if (loaded.isEmpty()) return "Lagu playlist tidak tersedia.";
            history.clear(); queue.clear(); queue.addAll(loaded);
            if (shuffle) Collections.shuffle(queue);
            play(0); return "Memutar playlist " + key + " (" + loaded.size() + " lagu).";
        }
        return null;
    }
    public static synchronized String handle(String input) {
        if (input == null) return null;
        String q = input.toLowerCase(Locale.ROOT).trim();
        boolean music = q.contains("playlist") || q.contains("musik") || q.contains("music") || q.contains("lagu");
        if (!music && !(clip != null && q.matches("^(pause|jeda|resume|lanjutkan|next|previous|stop|berhenti|shuffle|repeat)$"))) return null;
        try {
            String playlistResult = playlistCommand(q);
            if (playlistResult != null) return playlistResult;
            if (q.matches(".*(antrean|antrian|queue).*")) {
                if (q.matches(".*(hapus|kosongkan|clear).*")) {
                    close(); queue.clear(); history.clear(); index = -1;
                    return "Antrean dikosongkan.";
                }
                if (q.matches(".*(lihat|daftar|list|cek).*")) {
                    if (queue.isEmpty()) return "Antrean kosong.";
                    return "Antrean: " + String.join(", ", queue.stream().map(NebulaLocalMusic::name).toList());
                }
                if (q.matches(".*(tambah|add|masukkan).*")) {
                    String term = q.replaceFirst("^.*?(tambah|add|masukkan)\\s*", "")
                        .replaceFirst("^(ke\\s+)?(antrean|antrian|queue)\\s*", "")
                        .replaceFirst("^(musik|music|lagu)\\s*", "").trim();
                    if (term.isEmpty()) return "Sebutkan nama lagu lokal.";
                    List<Path> found = library().stream().filter(p -> name(p).toLowerCase(Locale.ROOT).contains(term)).toList();
                    if (found.isEmpty()) return "Lagu lokal tidak ditemukan.";
                    queue.addAll(found);
                    return "Ditambahkan ke antrean: " + String.join(", ", found.stream().map(NebulaLocalMusic::name).toList());
                }
            }
            if (q.matches(".*(daftar|list|lihat).*(musik|music|lagu).*")) {
                List<Path> files = library();
                return files.isEmpty() ? "Belum ada WAV di config/nebula-music." :
                    "Musik lokal: " + String.join(", ", files.stream().map(NebulaLocalMusic::name).toList());
            }
            if (q.matches(".*(status|sedang diputar|now playing|judul sekarang).*")) {
                if (clip == null || index < 0 || index >= queue.size()) return "Tidak ada musik diputar.";
                return (paused ? "Dijeda: " : "Sedang diputar: ") + name(queue.get(index))
                    + " | " + (clip.getMicrosecondPosition() / 1000000) + "/" + (clip.getMicrosecondLength() / 1000000) + " detik.";
            }
            if (q.matches(".*(shuffle|acak).*")) { shuffle = !shuffle; return "Shuffle " + (shuffle ? "aktif." : "nonaktif."); }
            if (q.matches(".*(repeat|ulang).*")) { repeat = !repeat; return "Repeat " + (repeat ? "aktif." : "nonaktif."); }
            if (q.matches(".*(stop|berhenti|matikan).*")) { close(); return "Musik berhenti."; }
            if (q.matches(".*(pause|jeda).*")) {
                if (clip == null) return "Tidak ada musik.";
                paused = true; clip.stop(); return "Musik dijeda.";
            }
            if (q.matches(".*(resume|lanjutkan|lanjut).*")) {
                if (clip == null) return "Tidak ada musik.";
                paused = false; clip.start(); return "Musik dilanjutkan.";
            }
            if (q.matches(".*(next|berikutnya|selanjutnya).*")) {
                if (queue.isEmpty()) return "Antrean kosong.";
                history.push(queue.get(index));
                if (history.size() > 100) history.removeLast();
                play(shuffle && queue.size() > 1 ? Math.floorMod(index + 1 + java.util.concurrent.ThreadLocalRandom.current().nextInt(queue.size() - 1), queue.size()) : index + 1); return "Memutar " + name(queue.get(index));
            }
            if (q.matches(".*(previous|sebelumnya).*")) {
                if (queue.isEmpty()) return "Antrean kosong.";
                if (!history.isEmpty()) {
                    int pos = queue.indexOf(history.pop());
                    play(pos >= 0 ? pos : index - 1);
                } else play(index - 1);
                return "Memutar " + name(queue.get(index));
            }
            if (q.matches(".*(putar|play|mainkan).*")) {
                List<Path> files = library();
                String term = q.replaceFirst("^.*?(putar|play|mainkan)\\s*", "").replaceFirst("^(musik|music|lagu)\\s*", "").trim();
                if (!term.isEmpty()) files = files.stream().filter(p -> name(p).toLowerCase(Locale.ROOT).contains(term)).toList();
                if (files.isEmpty()) return "Musik lokal tidak ditemukan. Format WAV di config/nebula-music.";
                history.clear(); queue.clear(); queue.addAll(files);
                if (shuffle) Collections.shuffle(queue);
                play(0); return "Memutar " + name(queue.get(index));
            }
        } catch (Exception e) { close(); return "Gagal memutar musik lokal: " + e.getClass().getSimpleName(); }
        return null;
    }
    public static synchronized void shutdown() { close(); }
}
