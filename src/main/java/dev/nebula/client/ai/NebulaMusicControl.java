package dev.nebula.client.ai;

import dev.nebulamusicmusic.media.MediaManager;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.NativeMusicHub;
import net.minecraft.client.Minecraft;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Semua kendali musik asisten, dipakai perintah langsung maupun tool AI. */
final class NebulaMusicControl {
    private NebulaMusicControl() {}

    private static volatile long watchUntil;
    private static volatile String watchTitle = "";

    /** Mencari lalu memutar. Memblokir sampai hasil pencarian datang: jangan panggil dari thread render. */
    static String play(String query) {
        String wanted = query == null ? "" : query.trim();
        if (wanted.isEmpty()) return resume();
        var channel = NativeMusicHub.Channel.YTMUSIC;
        CompletableFuture<NativeAudioPlayer.NativeTrack> found = new CompletableFuture<>();
        NativeMusicHub.search(channel, wanted, () -> {
            if (NativeMusicHub.status().startsWith("Gagal memuat")) {
                found.completeExceptionally(new IllegalStateException(NativeMusicHub.status()));
                return;
            }
            found.complete(NativeMusicHub.tracks(channel).stream()
                .filter(t -> !NativeMusicHub.isPlaylist(t)).findFirst().orElse(null));
        });
        try {
            var track = found.get(20, TimeUnit.SECONDS);
            if (track == null) return "Lagu \"" + wanted + "\" tidak ketemu.";
            // Pantau baru setelah play(), yang menghapus pesan gagal lagu sebelumnya.
            Minecraft.getInstance().execute(() -> {
                NativeMusicHub.play(track, channel);
                watchTitle = track.title;
                watchUntil = System.currentTimeMillis() + 30000L;
            });
            return "Memutar " + track.title + (track.artist == null || track.artist.isBlank() ? "." : " dari " + track.artist + ".");
        } catch (TimeoutException e) {
            return "Pencarian lagu kelamaan, cek internet lalu coba lagi.";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Pencarian lagu dibatalkan.";
        } catch (Exception e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            return "Gagal mencari lagu: " + cause.getMessage();
        }
    }

    /** Melaporkan kalau stream lagu yang diminta ternyata gagal diputar. */
    static void tick() {
        if (watchUntil == 0) return;
        String failure = NativeMusicHub.lastFailure();
        if (!failure.isEmpty()) {
            watchUntil = 0;
            NebulaAiBridge.say(watchTitle + " tidak bisa diputar. " + failure, false);
        } else if (System.currentTimeMillis() > watchUntil || NativeAudioPlayer.get().isAudioStarted()
                && !NativeAudioPlayer.get().isBuffering() && System.currentTimeMillis() > watchUntil - 25000L) {
            watchUntil = 0;
        }
    }

    static String resume() {
        var player = NativeAudioPlayer.get();
        if (!player.isActive()) return "Belum ada lagu. Sebutkan judulnya.";
        var media = MediaManager.get();
        if (!media.isPlaying()) media.playPause();
        return "Musik dilanjutkan.";
    }

    /** Harus dipanggil di thread render. */
    static String control(String action, int value) {
        var player = NativeAudioPlayer.get();
        var media = MediaManager.get();
        switch (action) {
            case "volume" -> {
                int v = Math.max(0, Math.min(100, value));
                player.setVolume(v / 100f);
                return "Volume musik " + v + " persen.";
            }
            case "volume_up", "volume_down" -> {
                int now = Math.round(player.volume() * 100);
                return control("volume", now + (action.equals("volume_up") ? 15 : -15));
            }
            case "resume" -> { return resume(); }
            default -> { }
        }
        if (!player.isActive()) return "Tidak ada musik yang aktif.";
        switch (action) {
            case "pause" -> {
                if (media.isPlaying()) media.playPause();
                return "Musik dijeda.";
            }
            case "stop" -> {
                watchUntil = 0;
                player.stop();
                media.resync();
                return "Musik dihentikan.";
            }
            case "next" -> { media.next(); return "Lagu berikutnya."; }
            case "previous" -> { media.previous(); return "Lagu sebelumnya."; }
            case "shuffle" -> {
                player.toggleShuffle();
                return "Acak " + (player.shuffle() ? "aktif." : "nonaktif.");
            }
            case "repeat" -> {
                player.cycleRepeatMode();
                return player.repeatMode() == 0 ? "Ulang nonaktif." : player.repeatMode() == 1 ? "Ulang satu lagu." : "Ulang semua lagu.";
            }
            case "now_playing" -> {
                var track = player.activeTrack();
                return track == null ? "Tidak ada lagu aktif." : "Sekarang: " + track.title + " dari " + track.artist + ".";
            }
            case "queue" -> {
                var names = player.queue().stream().limit(6).map(t -> t.title).toList();
                return names.isEmpty() ? "Antrean kosong." : "Antrean: " + String.join(", ", names) + ".";
            }
            default -> { return "Aksi musik tidak dikenal."; }
        }
    }
}
