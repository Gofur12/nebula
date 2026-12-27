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
                    else if (index + 1 < queue.size()) {
                        try { play(index + 1); } catch (Exception ignored) { close(); }
                    } else close();
                }
            }
        });
        next.start();
    }
    public static synchronized String handle(String input) {
        if (input == null) return null;
        String q = input.toLowerCase(Locale.ROOT).trim();
        boolean music = q.contains("musik") || q.contains("music") || q.contains("lagu");
        if (!music && !(clip != null && q.matches("^(pause|jeda|resume|lanjutkan|next|previous|stop|berhenti|shuffle|repeat)$"))) return null;
        try {
            if (q.matches(".*(antrean|antrian|queue).*")) {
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
