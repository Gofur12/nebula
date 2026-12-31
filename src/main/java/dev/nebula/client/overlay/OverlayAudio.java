package dev.nebula.client.overlay;

import dev.nebula.client.NebulaClient;
import dev.nebulamusicmusic.media.android.AudioOut;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Memutar PCM overlay lewat OpenAL di thread sendiri, mengikuti jam video. */
final class OverlayAudio {
    /** position = posisi jam video dalam detik saat diminta. */
    record Request(String id, Path pcm, double position, float speed, float volume) {}

    private static final class Voice {
        RandomAccessFile file;
        AudioOut out;
        int rate;
        long frames;
        double cursor;      // frame sumber berikutnya
        double start;       // posisi detik saat dibuka
        float speed;
        byte[] pending;
    }

    private static volatile List<Request> wanted = List.of();
    private static final Map<String, Voice> voices = new HashMap<>();
    private static ScheduledExecutorService thread;

    private OverlayAudio() {}

    static synchronized void publish(List<Request> requests) {
        wanted = requests;
        if (thread == null && !requests.isEmpty()) {
            thread = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "Nebula overlay audio");
                t.setDaemon(true);
                return t;
            });
            thread.scheduleWithFixedDelay(OverlayAudio::pump, 0, 20, TimeUnit.MILLISECONDS);
        }
    }

    private static void pump() {
        try {
            List<Request> requests = wanted;
            voices.entrySet().removeIf(e -> {
                if (requests.stream().anyMatch(r -> r.id.equals(e.getKey()))) return false;
                close(e.getValue());
                return true;
            });
            for (Request request : requests) {
                Voice voice = voices.get(request.id);
                if (voice != null && drifted(voice, request)) {
                    close(voice);
                    voices.remove(request.id);
                    voice = null;
                }
                if (voice == null) {
                    voice = open(request);
                    if (voice == null) continue;
                    voices.put(request.id, voice);
                }
                feed(voice, request.volume);
            }
        } catch (Throwable error) {
            NebulaClient.LOGGER.warn("Audio overlay dimatikan sementara", error);
            voices.values().forEach(OverlayAudio::close);
            voices.clear();
            wanted = List.of();
        }
    }

    private static boolean drifted(Voice v, Request r) {
        if (v.speed != r.speed) return true;
        double heard = v.start + v.out.positionFrames() / (double) v.rate * v.speed;
        double length = v.frames / (double) v.rate;
        double diff = heard - r.position;
        if (length > 0) diff -= Math.rint(diff / length) * length;
        return Math.abs(diff) > 0.4;
    }

    private static Voice open(Request r) throws Exception {
        Voice v = new Voice();
        try {
            v.file = new RandomAccessFile(r.pcm.toFile(), "r");
            v.rate = v.file.readInt();
            v.frames = (v.file.length() - 4) / 4;
            if (v.rate < 8000 || v.rate > 96000 || v.frames < 1) throw new IOException("audio rusak");
        } catch (IOException missing) {
            close(v);
            return null;
        }
        v.speed = r.speed;
        v.start = r.position;
        v.cursor = Math.min(v.frames - 1, r.position * v.rate);
        v.out = AudioOut.open(true, v.rate);
        return v;
    }

    private static void feed(Voice v, float volume) throws IOException {
        while (true) {
            if (v.pending == null) v.pending = chunk(v, volume);
            if (v.out.write(v.pending, 0, v.pending.length) == 0) return;
            v.pending = null;
        }
    }

    /** 1/30 detik keluaran; kecepatan diubah dengan resampling (nada ikut berubah). */
    private static byte[] chunk(Voice v, float volume) throws IOException {
        int outFrames = v.rate / 30;
        int need = (int) Math.ceil(outFrames * v.speed) + 2;
        byte[] source = new byte[need * 4];
        long at = (long) v.cursor;
        int filled = 0;
        while (filled < need) {
            long pos = (at + filled) % v.frames;
            int count = (int) Math.min(need - filled, v.frames - pos);
            v.file.seek(4 + pos * 4);
            v.file.readFully(source, filled * 4, count * 4);
            filled += count;
        }
        byte[] out = new byte[outFrames * 4];
        double frac = v.cursor - at;
        for (int i = 0; i < outFrames; i++) {
            int s = (int) (frac + i * (double) v.speed) * 4;
            for (int c = 0; c < 4; c += 2) {
                int sample = (short) ((source[s + c] & 255) | source[s + c + 1] << 8);
                int scaled = (int) (sample * volume);
                out[i * 4 + c] = (byte) scaled;
                out[i * 4 + c + 1] = (byte) (scaled >> 8);
            }
        }
        v.cursor = (v.cursor + outFrames * (double) v.speed) % v.frames;
        return out;
    }

    private static void close(Voice v) {
        try {
            if (v.out != null) {
                v.out.abort();
                v.out.close();
            }
            if (v.file != null) v.file.close();
        } catch (Exception ignored) {
        }
    }
}
