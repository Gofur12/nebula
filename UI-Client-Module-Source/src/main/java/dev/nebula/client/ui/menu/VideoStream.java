package dev.nebula.client.ui.menu;

import com.mojang.blaze3d.platform.NativeImage;
import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Memutar frame video secara bertahap: hanya dua tekstur di memori grafis dan beberapa
 * frame yang sudah didekode di depan. Dekode PNG berjalan di thread terpisah.
 */
final class VideoStream {
    private static final int AHEAD = 6;
    private static final Identifier[] SLOT = {
        Identifier.fromNamespaceAndPath("nebula", "dynamic/video_a"),
        Identifier.fromNamespaceAndPath("nebula", "dynamic/video_b")
    };
    private static final DynamicTexture[] textures = new DynamicTexture[2];
    private static final int[] uploaded = { 0, 0 };
    private static final Map<Integer, NativeImage> ready = new ConcurrentHashMap<>();
    private static final Set<Integer> pending = ConcurrentHashMap.newKeySet();
    private static final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "Nebula video decoder");
        thread.setDaemon(true);
        thread.setPriority(Thread.NORM_PRIORITY - 1);
        return thread;
    });

    /** Dua tekstur yang harus dibaurkan beserta bobotnya. */
    record Sample(Identifier current, Identifier next, float blend) {}

    private static Sample last;

    private VideoStream() {}

    private static int number(long sequence) {
        return (int) Math.floorMod(sequence, (long) MenuBackgroundClock.FRAMES) + 1;
    }

    static Sample sample(long millis) {
        if (textures[0] == null) {
            for (int i = 0; i < 2; i++) {
                textures[i] = new DynamicTexture("nebula video " + i, 640, 288, true);
                Minecraft.getInstance().getTextureManager().register(SLOT[i], textures[i]);
            }
        }
        long sequence = millis * MenuBackgroundClock.FPS / 1000L;
        for (int i = 0; i < AHEAD; i++) request(number(sequence + i));
        evict(sequence);

        // frame genap dan ganjil bergantian slot, jadi tiap frame diunggah sekali saja
        int slot = (int) (sequence & 1L);
        boolean current = upload(slot, number(sequence));
        boolean next = upload(1 - slot, number(sequence + 1));
        if (current) {
            last = new Sample(SLOT[slot], next ? SLOT[1 - slot] : SLOT[slot],
                    next ? MenuBackgroundClock.blend(millis) : 0f);
        } else if (last == null) {
            last = new Sample(SLOT[slot], SLOT[slot], 0f);
        }
        return last;
    }

    private static boolean upload(int slot, int frame) {
        if (uploaded[slot] == frame) return true;
        NativeImage image = ready.get(frame);
        if (image == null) return false;
        textures[slot].getPixels().copyFrom(image);
        textures[slot].upload();
        uploaded[slot] = frame;
        return true;
    }

    private static void request(int frame) {
        if (ready.containsKey(frame) || !pending.add(frame)) return;
        Identifier id = Identifier.fromNamespaceAndPath("nebula", MenuBackgroundClock.pathOf(frame));
        var resources = Minecraft.getInstance().getResourceManager();
        worker.execute(() -> {
            try (InputStream in = resources.getResourceOrThrow(id).open()) {
                NativeImage old = ready.put(frame, NativeImage.read(in));
                if (old != null) old.close();
            } catch (Exception e) {
                NebulaClient.LOGGER.warn("Frame video gagal dimuat: {}", id, e);
            } finally {
                pending.remove(frame);
            }
        });
    }

    /** Membuang frame yang sudah lewat. */
    private static void evict(long sequence) {
        ready.entrySet().removeIf(entry -> {
            int ahead = Math.floorMod(entry.getKey() - number(sequence), MenuBackgroundClock.FRAMES);
            if (ahead < AHEAD) return false;
            entry.getValue().close();
            return true;
        });
    }
}
