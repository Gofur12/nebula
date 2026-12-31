package dev.nebula.client.overlay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/** Daftar overlay (urutan = lapisan, terakhir paling depan) dan folder medianya. */
public final class OverlayStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final class Data {
        int version = 1;
        List<OverlayItem> items = new ArrayList<>();
    }

    private final Path root;
    private final List<OverlayItem> items = new ArrayList<>();

    public OverlayStore(Path root) {
        this.root = root;
    }

    public List<OverlayItem> items() { return items; }

    public Path mediaDir(String media) { return root.resolve("media").resolve(media); }

    public void load() throws IOException {
        Path file = root.resolve("overlays.json");
        items.clear();
        if (!Files.isRegularFile(file)) return;
        try {
            Data data = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Data.class);
            if (data != null && data.items != null) {
                for (OverlayItem item : data.items) {
                    if (item == null) continue;
                    item.sanitize();
                    items.add(item);
                }
            }
        } catch (RuntimeException broken) {
            // File rusak disimpan sebagai cadangan supaya tidak tertimpa daftar kosong.
            Files.copy(file, root.resolve("overlays.broken.json"), StandardCopyOption.REPLACE_EXISTING);
            throw new IOException("overlays.json rusak, disalin ke overlays.broken.json", broken);
        }
    }

    public void save() throws IOException {
        Files.createDirectories(root);
        Data data = new Data();
        data.items = items;
        Path temp = root.resolve("overlays.json.tmp");
        Files.writeString(temp, GSON.toJson(data), StandardCharsets.UTF_8);
        try {
            Files.move(temp, root.resolve("overlays.json"), StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException unsupported) {
            Files.move(temp, root.resolve("overlays.json"), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public OverlayItem find(String id) {
        for (OverlayItem item : items) if (item.id.equals(id)) return item;
        return null;
    }

    public OverlayItem duplicate(OverlayItem source) {
        OverlayItem copy = source.copy();
        copy.id = UUID.randomUUID().toString();
        copy.name = source.name + " (salinan)";
        copy.x = Math.min(0.9f, source.x + 0.03f);
        copy.y = Math.min(0.9f, source.y + 0.03f);
        items.add(copy);
        return copy;
    }

    /** @return true jika media tidak dipakai overlay lain dan boleh dihapus. */
    public boolean remove(OverlayItem item) {
        items.remove(item);
        if (item.media.isEmpty()) return false;
        for (OverlayItem other : items) if (other.media.equals(item.media)) return false;
        return true;
    }

    public void toFront(OverlayItem item) {
        if (items.remove(item)) items.add(item);
    }

    public void toBack(OverlayItem item) {
        if (items.remove(item)) items.add(0, item);
    }

    public void deleteMedia(String media) {
        if (media.isEmpty()) return;
        try (Stream<Path> walk = Files.walk(mediaDir(media))) {
            for (Path p : walk.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(p);
        } catch (IOException ignored) {
            // Sisa file tidak berbahaya; dibiarkan.
        }
    }
}
